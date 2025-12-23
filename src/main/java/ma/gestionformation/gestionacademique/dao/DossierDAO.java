package ma.gestionformation.gestionacademique.dao;

import ma.gestionformation.gestionacademique.model.DossierAdministratif;
import ma.gestionformation.gestionacademique.util.DBConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DossierDAO {

    public DossierAdministratif findByEleveId(int eleveId) throws SQLException {
        String sql = "SELECT * FROM dossier_administratif WHERE eleve_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, eleveId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new DossierAdministratif(
                            rs.getInt("id"),
                            rs.getString("numero_inscription"),
                            rs.getDate("date_creation").toLocalDate(),
                            rs.getInt("eleve_id")
                    );
                }
                return null;
            }
        }
    }

    public boolean create(DossierAdministratif d) throws SQLException {
        if (!eleveExists(d.getEleve_id())) {
            throw new SQLException("L'élève n'existe pas");
        }

        String sql = """
            INSERT INTO dossier_administratif 
            (numero_inscription, date_creation, eleve_id) 
            VALUES (?, ?, ?)
        """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, d.getNumero_inscription());
            ps.setDate(2, Date.valueOf(d.getCreation_date()));
            ps.setInt(3, d.getEleve_id());

            ps.executeUpdate();

            // Récupérer l'ID généré
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    d.setId(rs.getInt(1));
                }
            }

            return true;
        } catch (SQLException e) {
            // On peut catcher ici l'erreur d'unicité si on veut un message plus clair
            if (e.getSQLState().equals("23000")) { // violation contrainte (ex: unique)
                throw new SQLException("Numéro d'inscription déjà utilisé", e);
            }
            throw e;
        }
    }

    public boolean update(DossierAdministratif d) throws SQLException {
        String sql = """
            UPDATE dossier_administratif 
            SET numero_inscription = ?, date_creation = ?, eleve_id = ? 
            WHERE id = ?
        """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, d.getNumero_inscription());
            ps.setDate(2, Date.valueOf(d.getCreation_date()));
            ps.setInt(3, d.getEleve_id());
            ps.setInt(4, d.getId());

            int affected = ps.executeUpdate();
            return affected > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM dossier_administratif WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private boolean eleveExists(int eleveId) throws SQLException {
        String sql = "SELECT 1 FROM eleve WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, eleveId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // Optionnel : liste complète (si besoin)
    public List<DossierAdministratif> getAll() throws SQLException {
        List<DossierAdministratif> dossiers = new ArrayList<>();
        String sql = "SELECT * FROM dossier_administratif";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                dossiers.add(new DossierAdministratif(
                        rs.getInt("id"),
                        rs.getString("numero_inscription"),
                        rs.getDate("date_creation").toLocalDate(),
                        rs.getInt("eleve_id")
                ));
            }
        }
        return dossiers;
    }
}