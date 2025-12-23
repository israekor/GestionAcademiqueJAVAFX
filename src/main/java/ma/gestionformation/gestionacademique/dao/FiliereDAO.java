package ma.gestionformation.gestionacademique.dao;

import ma.gestionformation.gestionacademique.model.Cours;
import ma.gestionformation.gestionacademique.model.Filiere;
import ma.gestionformation.gestionacademique.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FiliereDAO {
    public void create(Filiere filiere) throws SQLException {
        String sql = "INSERT INTO filiere(code, nom, description) VALUES (?, ?, ?)";

        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, filiere.getCode());
            //L’unicité du code est gérée par la base (UNIQUE)
            ps.setString(2, filiere.getNom());
            ps.setString(3, filiere.getDescription());
            ps.executeUpdate();
        }
    }

    public void update(Filiere filiere) throws SQLException {
        String sql = "UPDATE filiere SET code=?, nom=?, description=? WHERE id=?";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, filiere.getCode());
            ps.setString(2, filiere.getNom());
            ps.setString(3, filiere.getDescription());
            ps.setInt(4, filiere.getId());
            ps.executeUpdate();
        }
    }

    public List<Filiere> findAll() throws SQLException {
        List<Filiere> list = new ArrayList<>();
        String sql = "SELECT * FROM filiere";

        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new Filiere(
                        rs.getInt("id"),
                        rs.getString("code"),
                        rs.getString("nom"),
                        rs.getString("description")
                ));
            }
        }
        return list;
    }

    public int countEleves(int filiereId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM eleve WHERE filiere_id=?";

        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, filiereId);
            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getInt(1);
        }
    }

    public void delete(int filiereId) throws SQLException {
        if (countEleves(filiereId) > 0) {
            throw new SQLException(
                    "Suppression interdite : cette filière contient des élèves."
            );
        }

        String sql = "DELETE FROM filiere WHERE id = ?";

        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, filiereId);
            ps.executeUpdate();
        }
    }

    // Association cours filiere
    public void associateCours(int filiereId, int coursId) throws SQLException {
        String sql = "INSERT INTO filiere_cours (filiere_id, cours_id) VALUES (?, ?)";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, filiereId);
            ps.setInt(2, coursId);
            ps.executeUpdate();
        }
    }

    // afficher fcours par filiere
    public List<Cours> getCoursForFiliere(int filiereId) throws SQLException {
        List<Cours> list = new ArrayList<>();
        String sql = "SELECT c.* FROM cours c JOIN filiere_cours fc ON c.id = fc.cours_id WHERE fc.filiere_id = ?";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, filiereId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Cours(rs.getInt("id"), rs.getString("code"), rs.getString("intitule")));
                }
            }
        }
        return list;
    }

    //Supprime l'association entre une filière et un cours
    public void dissociateCours(int filiereId, int coursId) throws SQLException {
        String sql = "DELETE FROM filiere_cours WHERE filiere_id = ? AND cours_id = ?";

        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, filiereId);
            ps.setInt(2, coursId);
            ps.executeUpdate();
        }
    }

    // Recherche d'une filière par son ID (utile pour les controllers)
    public Filiere findById(int id) throws SQLException {
        String sql = "SELECT * FROM filiere WHERE id = ?";

        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Filiere(
                            rs.getInt("id"),
                            rs.getString("code"),
                            rs.getString("nom"),
                            rs.getString("description")
                    );
                }
                return null;
            }
        }
    }
}
