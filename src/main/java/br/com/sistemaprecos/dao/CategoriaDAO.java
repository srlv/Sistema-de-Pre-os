package br.com.sistemaprecos.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import br.com.sistemaprecos.database.Database;
import br.com.sistemaprecos.model.Categoria;

public class CategoriaDAO {

    public void adicionar(Categoria categoria) {

        String sql = "INSERT INTO categoria (nome) VALUES (?)";

        try (Connection connection = Database.conectar();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, categoria.getNome());

            statement.executeUpdate();

            System.out.println("Categoria adicionada!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void editar(Categoria categoria) {

    String sql =
            "UPDATE categoria SET nome = ? WHERE id = ?";

    try (Connection connection = Database.conectar();
         PreparedStatement statement =
                 connection.prepareStatement(sql)) {

        statement.setString(1, categoria.getNome());
        statement.setInt(2, categoria.getId());

        statement.executeUpdate();

        System.out.println("Categoria atualizada!");

    } catch (Exception e) {
        e.printStackTrace();
    }
}

public void excluir(int id) {

    String sql =
            "DELETE FROM categoria WHERE id = ?";

    try (Connection connection = Database.conectar();
         PreparedStatement statement =
                 connection.prepareStatement(sql)) {

        statement.setInt(1, id);

        statement.executeUpdate();

        System.out.println("Categoria excluída!");

    } catch (Exception e) {
        e.printStackTrace();
    }
}

    public List<Categoria> listar() {

        List<Categoria> categorias = new ArrayList<>();

        String sql = "SELECT * FROM categoria ORDER BY nome";

        try (Connection connection = Database.conectar();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {

                Categoria categoria = new Categoria(
                        result.getInt("id"),
                        result.getString("nome")
                );

                categorias.add(categoria);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return categorias;
    }
}