package br.com.sistemaprecos.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Database {

    private static final String URL = "jdbc:sqlite:precos.db";

    public static Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL);
    }
}