#!/usr/bin/env python3
"""Export the legacy SQLite catalog to CSV without opening it for writes."""

import argparse
import csv
import sqlite3
import sys
from pathlib import Path


TABLE_COLUMNS = {
    "categoria": ("id", "nome"),
    "produto": ("id", "nome", "preco", "unidade", "categoria_id", "ativo"),
}
SEEDED_CATEGORIES = ("Bebidas", "Cereais", "Frios", "Outros")


def export_table(connection: sqlite3.Connection, table: str, output: Path) -> int:
    columns = TABLE_COLUMNS[table]
    available = {
        row[1] for row in connection.execute(f"PRAGMA table_info({table})").fetchall()
    }
    missing = set(columns) - available
    if missing:
        raise ValueError(f"A tabela {table} não contém as colunas esperadas: {', '.join(sorted(missing))}")

    query = f"SELECT {', '.join(columns)} FROM {table} ORDER BY id"
    count = 0
    with output.open("x", encoding="utf-8", newline="") as file:
        writer = csv.writer(file)
        writer.writerow(columns)
        for row in connection.execute(query):
            writer.writerow(row)
            count += 1
    return count


def write_import_script(output: Path) -> None:
    category_csv = (output / "categorias.csv").resolve().as_posix().replace("'", "''")
    product_csv = (output / "produtos.csv").resolve().as_posix().replace("'", "''")
    seeded = ", ".join("'" + name.replace("'", "''") + "'" for name in SEEDED_CATEGORIES)

    script = f"""\\set ON_ERROR_STOP on
BEGIN;
DO $guard$
BEGIN
    IF EXISTS (SELECT 1 FROM produto) THEN
        RAISE EXCEPTION 'A tabela produto não está vazia; escolha um PostgreSQL novo antes de importar.';
    END IF;
    IF EXISTS (SELECT 1 FROM categoria WHERE nome NOT IN ({seeded})) THEN
        RAISE EXCEPTION 'A tabela categoria contém categorias próprias; a importação foi cancelada.';
    END IF;
END
$guard$;
DELETE FROM categoria;
\\copy categoria (id, nome) FROM '{category_csv}' WITH (FORMAT csv, HEADER true, NULL '')
\\copy produto (id, nome, preco, unidade, categoria_id, ativo) FROM '{product_csv}' WITH (FORMAT csv, HEADER true, NULL '')
SELECT setval(pg_get_serial_sequence('categoria', 'id'), COALESCE(MAX(id), 1), COUNT(*) > 0) FROM categoria;
SELECT setval(pg_get_serial_sequence('produto', 'id'), COALESCE(MAX(id), 1), COUNT(*) > 0) FROM produto;
COMMIT;
"""
    script_path = output / "import.psql"
    with script_path.open("x", encoding="utf-8", newline="\n") as file:
        file.write(script)


def main() -> int:
    parser = argparse.ArgumentParser(
        description="Exporta, sem modificar, as tabelas categoria e produto do SQLite legado."
    )
    parser.add_argument(
        "--database",
        type=Path,
        default=Path("precos.db"),
        help="Caminho do banco SQLite de origem (padrão: precos.db no diretório atual).",
    )
    parser.add_argument(
        "--output",
        type=Path,
        required=True,
        help="Diretório novo para os CSVs e o roteiro psql.",
    )
    args = parser.parse_args()

    database = args.database.expanduser().resolve()
    output = args.output.expanduser().resolve()
    if not database.is_file():
        parser.error(f"Banco SQLite não encontrado: {database}")
    if output.exists() and any(output.iterdir()):
        parser.error(f"O diretório de saída precisa estar vazio: {output}")

    output.mkdir(parents=True, exist_ok=True)
    if any((output / name).exists() for name in ("categorias.csv", "produtos.csv", "import.psql")):
        parser.error("A saída já contém arquivos da exportação; escolha um diretório novo.")

    connection = sqlite3.connect(database.as_uri() + "?mode=ro", uri=True)
    try:
        connection.execute("PRAGMA query_only = ON")
        connection.execute("BEGIN")
        tables = {
            row[0]
            for row in connection.execute(
                "SELECT name FROM sqlite_master WHERE type = 'table'"
            )
        }
        missing_tables = set(TABLE_COLUMNS) - tables
        if missing_tables:
            raise ValueError(f"Tabelas ausentes no SQLite: {', '.join(sorted(missing_tables))}")
        orphan_count = connection.execute(
            """SELECT COUNT(*)
               FROM produto p
               LEFT JOIN categoria c ON c.id = p.categoria_id
               WHERE p.categoria_id IS NOT NULL AND c.id IS NULL"""
        ).fetchone()[0]
        if orphan_count:
            raise ValueError(
                f"{orphan_count} produto(s) referenciam categorias inexistentes. "
                "A exportação foi interrompida para que esses vínculos sejam revisados."
            )

        category_count = export_table(connection, "categoria", output / "categorias.csv")
        product_count = export_table(connection, "produto", output / "produtos.csv")
        write_import_script(output)
    except (OSError, sqlite3.Error, ValueError) as error:
        print(f"Falha ao exportar o banco: {error}", file=sys.stderr)
        return 1
    finally:
        connection.close()

    print(f"Exportação somente leitura concluída em: {output}")
    print(f"Categorias: {category_count}; produtos: {product_count}")
    print("O SQLite original não foi alterado. O arquivo import.psql exige um PostgreSQL novo.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
