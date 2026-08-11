package br.com.sistemaprecos.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import br.com.sistemaprecos.database.Database;
import br.com.sistemaprecos.model.Produto;

public class ProdutoDAO {

    public List<Produto> filtrar(
        String texto,
        int categoriaId) {

    List<Produto> produtos = new ArrayList<>();

    StringBuilder sql = new StringBuilder(
            "SELECT * FROM produto WHERE 1=1"
    );

    List<Object> parametros = new ArrayList<>();

    if (texto != null && !texto.isBlank()) {

        sql.append(
                " AND LOWER(nome) LIKE LOWER(?)"
        );

        parametros.add("%" + texto + "%");
    }

    if (categoriaId > 0) {

        sql.append(
                " AND categoria_id = ?"
        );

        parametros.add(categoriaId);
    }

    sql.append(" ORDER BY nome");

    try (Connection connection = Database.conectar();
         PreparedStatement statement =
                 connection.prepareStatement(sql.toString())) {

        for (int i = 0; i < parametros.size(); i++) {

            statement.setObject(
                    i + 1,
                    parametros.get(i)
            );
        }

        try (ResultSet result =
                     statement.executeQuery()) {

            while (result.next()) {

                Produto produto = new Produto(
                        result.getInt("id"),
                        result.getString("nome"),
                        result.getDouble("preco"),
                        result.getString("unidade"),
                        result.getInt("categoria_id"),
                        result.getBoolean("ativo")
                );

                produtos.add(produto);
            }
        }

    } catch (Exception e) {
        e.printStackTrace();
    }

    return produtos;
}

    public List<Produto> pesquisarPorCategoria(int categoriaId) {

    List<Produto> produtos = new ArrayList<>();

    String sql = """
            SELECT * FROM produto
            WHERE categoria_id = ?
            ORDER BY nome
            """;

    try (Connection connection = Database.conectar();
         PreparedStatement statement = connection.prepareStatement(sql)) {

        statement.setInt(1, categoriaId);

        try (ResultSet result = statement.executeQuery()) {

            while (result.next()) {

                Produto produto = new Produto(
                        result.getInt("id"),
                        result.getString("nome"),
                        result.getDouble("preco"),
                        result.getString("unidade"),
                        result.getInt("categoria_id"),
                        result.getBoolean("ativo")
                );

                produtos.add(produto);
            }
        }

    } catch (Exception e) {
        e.printStackTrace();
    }

    return produtos;
}

    public String buscarNomeCategoria(int categoriaId) {

    String sql = "SELECT nome FROM categoria WHERE id = ?";

    try (Connection connection = Database.conectar();
         PreparedStatement statement = connection.prepareStatement(sql)) {

        statement.setInt(1, categoriaId);

        try (ResultSet result = statement.executeQuery()) {

            if (result.next()) {
                return result.getString("nome");
            }
        }

    } catch (Exception e) {
        e.printStackTrace();
    }

    return "Sem categoria";
}

    public void adicionar(Produto produto) {

        String sql = """
                INSERT INTO produto
                (nome, preco, unidade, categoria_id, ativo)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connection = Database.conectar();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, produto.getNome());
            statement.setDouble(2, produto.getPreco());
            statement.setString(3, produto.getUnidade());
            statement.setInt(4, produto.getCategoriaId());
            statement.setBoolean(5, produto.isAtivo());

            statement.executeUpdate();

            System.out.println("Produto adicionado!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<Produto> listar() {

        List<Produto> produtos = new ArrayList<>();

        String sql = "SELECT * FROM produto";

        try (Connection connection = Database.conectar();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {

                Produto produto = new Produto(
                        result.getInt("id"),
                        result.getString("nome"),
                        result.getDouble("preco"),
                        result.getString("unidade"),
                        result.getInt("categoria_id"),
                        result.getBoolean("ativo")
                );

                produtos.add(produto);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return produtos;
    }
    public List<Produto> pesquisar(String texto) {

    List<Produto> produtos = new ArrayList<>();

    String sql = """
            SELECT * FROM produto
            WHERE LOWER(nome) LIKE LOWER(?)
            ORDER BY nome
            """;

    try (Connection connection = Database.conectar();
         PreparedStatement statement = connection.prepareStatement(sql)) {

        statement.setString(1, "%" + texto + "%");

        try (ResultSet result = statement.executeQuery()) {

            while (result.next()) {

                Produto produto = new Produto(
                        result.getInt("id"),
                        result.getString("nome"),
                        result.getDouble("preco"),
                        result.getString("unidade"),
                        result.getInt("categoria_id"),
                        result.getBoolean("ativo")
                );

                produtos.add(produto);
            }
        }

    } catch (Exception e) {
        e.printStackTrace();
    }

    return produtos;
}
    public void editar(Produto produto) {

    String sql = """
            UPDATE produto
            SET nome = ?,
                preco = ?,
                unidade = ?,
                categoria_id = ?
            WHERE id = ?
            """;

    try (Connection connection = Database.conectar();
         PreparedStatement statement = connection.prepareStatement(sql)) {

        statement.setString(1, produto.getNome());
        statement.setDouble(2, produto.getPreco());
        statement.setString(3, produto.getUnidade());
        statement.setInt(4, produto.getCategoriaId());
        statement.setInt(5, produto.getId());

        statement.executeUpdate();

        System.out.println("Produto atualizado!");

    } catch (Exception e) {
        e.printStackTrace();
    }
}
public void excluir(int id) {

    String sql = "DELETE FROM produto WHERE id = ?";

    try (Connection connection = Database.conectar();
         PreparedStatement statement = connection.prepareStatement(sql)) {

        statement.setInt(1, id);

        statement.executeUpdate();

        System.out.println("Produto excluído!");

    } catch (Exception e) {
        e.printStackTrace();
    }
}
}