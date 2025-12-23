package ma.gestionformation.gestionacademique.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    //instance unique
    private static final String URL = "jdbc:mysql://localhost:3306/gestion_academique";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    // Constructeur privé pour empecher l'instanciation
    private DBConnection() {
        // constructeur privé
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
