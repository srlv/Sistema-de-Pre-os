package br.com.sistemaprecos.database;

import java.sql.Connection;
import java.sql.Statement;

public class DatabaseInitializer {

    public static void inicializar() {

        String categoriaSQL = """
                CREATE TABLE IF NOT EXISTS categoria (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    nome TEXT NOT NULL UNIQUE
                );
                """;

        String produtoSQL = """
                CREATE TABLE IF NOT EXISTS produto (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    nome TEXT NOT NULL,
                    preco REAL NOT NULL,
                    unidade TEXT NOT NULL,
                    categoria_id INTEGER,
                    ativo INTEGER NOT NULL DEFAULT 1,
                    FOREIGN KEY (categoria_id)
                        REFERENCES categoria(id)
                );
                """;

        try (Connection connection = Database.conectar();
             Statement statement = connection.createStatement()) {

            statement.execute(categoriaSQL);
            statement.execute(produtoSQL);
            statement.execute("""
        INSERT OR IGNORE INTO categoria (nome)
        VALUES ('Bebidas');
        """);

statement.execute("""
        INSERT OR IGNORE INTO categoria (nome)
        VALUES ('Cereais');
        """);

statement.execute("""
        INSERT OR IGNORE INTO categoria (nome)
        VALUES ('Frios');
        """);

statement.execute("""
        INSERT OR IGNORE INTO categoria (nome)
        VALUES ('Outros');
        """);

            System.out.println("Banco de dados inicializado!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}