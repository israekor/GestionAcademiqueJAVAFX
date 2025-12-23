package ma.gestionformation.gestionacademique.dao;

import ma.gestionformation.gestionacademique.model.Cours;
import ma.gestionformation.gestionacademique.model.Eleve;
import ma.gestionformation.gestionacademique.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EleveDAO {

    public void create(Eleve e) throws SQLException {
        String sql = """
            INSERT INTO eleve(matricule, nom, prenom, email, statut, filiere_id)
            VALUES (?, ?, ?, ?, ?, ?)
        """;

        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, e.getMatricule());
            ps.setString(2, e.getNom());
            ps.setString(3, e.getPrenom());
            ps.setString(4, e.getEmail());
            ps.setString(5, e.getStatut());
            ps.setInt(6, e.getFiliereId());

            ps.executeUpdate();

            // Récupérer l'ID généré (très utile)
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    e.setId(rs.getInt(1));
                }
            }
        }
    }

    public void update(Eleve e) throws SQLException {
        String sql = """
            UPDATE eleve SET matricule=?, nom=?, prenom=?, email=?, statut=?, filiere_id=?
            WHERE id=?
        """;

        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, e.getMatricule());
            ps.setString(2, e.getNom());
            ps.setString(3, e.getPrenom());
            ps.setString(4, e.getEmail());
            ps.setString(5, e.getStatut());
            ps.setInt(6, e.getFiliereId());
            ps.setInt(7, e.getId());
            ps.executeUpdate();
        }
    }

    public List<Eleve> getAll() throws SQLException {
        List<Eleve> list = new ArrayList<>();
        String sql = "SELECT * FROM eleve";  // JOIN inutile ici

        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new Eleve(
                        rs.getInt("id"),
                        rs.getString("matricule"),
                        rs.getString("nom"),
                        rs.getString("prenom"),
                        rs.getString("email"),
                        rs.getString("statut"),
                        rs.getInt("filiere_id")
                ));
            }
        }
        return list;
    }

    public void delete(int eleveId) throws SQLException {
        // Optionnel : on peut ajouter une vérification si l'élève a un dossier
        // ou des inscriptions avant suppression (règle métier stricte)
        String sql = "DELETE FROM eleve WHERE id = ?";

        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, eleveId);
            ps.executeUpdate();
        }
    }

    // ─── Méthodes d'inscription ───────────────────────────────────────
    public void enrollInCours(int eleveId, int coursId) throws SQLException {
        try (Connection cn = DBConnection.getConnection()) {
            cn.setAutoCommit(false);

            try {
                // Vérifier statut ACTIF
                if (!isEleveActif(cn, eleveId)) {
                    throw new SQLException("L'élève est suspendu et ne peut pas s'inscrire.");
                }

                // Vérifier que le cours appartient à la filière
                if (!coursAppartientALaFiliere(cn, eleveId, coursId)) {
                    throw new SQLException("Ce cours n'est pas proposé dans la filière de l'élève.");
                }

                // Inscription
                String sql = "INSERT INTO eleve_cours (eleve_id, cours_id) VALUES (?, ?)";
                try (PreparedStatement ps = cn.prepareStatement(sql)) {
                    ps.setInt(1, eleveId);
                    ps.setInt(2, coursId);
                    ps.executeUpdate();
                }

                cn.commit();
            } catch (SQLException e) {
                cn.rollback();
                throw e;
            }
        }
    }

    public void unenrollFromCours(int eleveId, int coursId) throws SQLException {
        String sql = "DELETE FROM eleve_cours WHERE eleve_id = ? AND cours_id = ?";

        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, eleveId);
            ps.setInt(2, coursId);
            ps.executeUpdate();
        }
    }

    public List<Cours> getCoursInscrits(int eleveId) throws SQLException {
        System.out.println("Chargement cours pour élève ID: " + eleveId);
        List<Cours> list = new ArrayList<>();
        String sql = """
            SELECT c.*
            FROM cours c
            JOIN eleve_cours ec ON c.id = ec.cours_id
            WHERE ec.eleve_id = ?
        """;

        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, eleveId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Cours(
                            rs.getInt("id"),
                            rs.getString("code"),
                            rs.getString("intitule")
                    ));
                }
            }
        }
        return list;
    }

    // Méthodes utilitaires privées
    private boolean isEleveActif(Connection cn, int eleveId) throws SQLException {
        String sql = "SELECT statut FROM eleve WHERE id = ?";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, eleveId);
            ResultSet rs = ps.executeQuery();
            return rs.next() && "ACTIF".equals(rs.getString("statut"));
        }
    }

    private boolean coursAppartientALaFiliere(Connection cn, int eleveId, int coursId) throws SQLException {
        String sql = """
            SELECT COUNT(*)
            FROM filiere_cours fc
            JOIN eleve e ON fc.filiere_id = e.filiere_id
            WHERE e.id = ? AND fc.cours_id = ?
        """;
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, eleveId);
            ps.setInt(2, coursId);
            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getInt(1) > 0;
        }
    }

    public Eleve findById(int id) throws SQLException {
        String sql = "SELECT * FROM eleve WHERE id = ?";

        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Eleve(
                            rs.getInt("id"),
                            rs.getString("matricule"),
                            rs.getString("nom"),
                            rs.getString("prenom"),
                            rs.getString("email"),
                            rs.getString("statut"),
                            rs.getInt("filiere_id")
                    );
                }
                return null;
            }
        }
    }
}