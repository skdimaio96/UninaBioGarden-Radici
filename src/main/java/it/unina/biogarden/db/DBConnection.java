package it.unina.biogarden.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private static DBConnection instance;
    private Connection connection;

    // CONFIGURAZIONE DATABASE
    // Se hai XAMPP o MySQL standard la porta è 3306.
    private String url = "jdbc:mysql://localhost:3306/UninaBioGarden?serverTimezone=UTC";

    // ATTENZIONE: Se hai una password per root, scrivila tra le virgolette qui sotto!
    private String username = "root";
    private String password = "Ale04";

    private DBConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            this.connection = DriverManager.getConnection(url, username, password);
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver MySQL non trovato! Hai aggiornato il pom.xml?", e);
        }
    }

    public static DBConnection getInstance() throws SQLException {
        if (instance == null || instance.connection.isClosed()) {
            instance = new DBConnection();
        }
        return instance;
    }

    public Connection getConnection() {
        return connection;
    }
}
