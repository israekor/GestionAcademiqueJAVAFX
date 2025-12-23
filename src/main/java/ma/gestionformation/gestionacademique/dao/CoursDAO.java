package ma.gestionformation.gestionacademique.dao;

import ma.gestionformation.gestionacademique.model.Cours;
import ma.gestionformation.gestionacademique.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CoursDAO {
    public void create(Cours cours) throws SQLException {
        String sql = "INSERT INTO cours (code, intitule) VALUES (?, ?)";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, cours.getCode());
            ps.setString(2, cours.getIntitule());
            ps.executeUpdate();
        }
    }

    public void update(Cours cours) throws SQLException {
        String sql = "UPDATE cours SET code = ?, intitule = ? WHERE id = ?";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, cours.getCode());
            ps.setString(2, cours.getIntitule());
            ps.setInt(3, cours.getId());
            ps.executeUpdate();
        }
    }

    public List<Cours> getAll() throws SQLException {
        List<Cours> list = new ArrayList<>();
        String sql = "SELECT * FROM cours";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Cours(rs.getInt("id"), rs.getString("code"), rs.getString("intitule")));
            }
        }
        return list;
    }

    public void delete(int coursId) throws SQLException {
        String sql = "DELETE FROM cours WHERE id = ?";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, coursId);
            ps.executeUpdate();
        }
    }

    public Cours findById(int id) throws SQLException {
        String sql = "SELECT * FROM cours WHERE id = ?";

        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Cours(
                            rs.getInt("id"),
                            rs.getString("code"),
                            rs.getString("intitule")
                    );
                }
                return null;
            }
        }
    }
}
