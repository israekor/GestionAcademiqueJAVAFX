package ma.gestionformation.gestionacademique.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class TestConnection {
    public static void main(String[] args) {

        String url = "jdbc:mysql://localhost:3306/gestion_academique";
        String user = "root";
        String password = ""; // ton mot de passe MySQL si tu en as un

        try {
            // Charger le driver (optionnel mais utile pour tester)
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Établir la connexion
            Connection connection = DriverManager.getConnection(url, user, password);

            System.out.println("Connexion réussie à la base de données !");
            connection.close();

        } catch (ClassNotFoundException e) {
            System.out.println("Driver JDBC introuvable !");
            e.printStackTrace();

        } catch (SQLException e) {
            System.out.println("Erreur lors de la connexion !");
            e.printStackTrace();
        }
    }
}