package dao;

import model.Lieu;
import util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LieuDAO {

    private Connection getConnection() throws SQLException {
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) {
            throw new SQLException("Échec de la connexion à la base de données : connexion null.");
        }
        try (Statement st = conn.createStatement()) {
            st.executeQuery("SELECT 1");
        } catch (SQLException e) {
            throw new SQLException("Échec du test de connexion : " + e.getMessage(), e);
        }
        return conn;
    }

    public void create(Lieu lieu) throws SQLException {
        String sql = "INSERT INTO LIEU (idLieu, design, province) VALUES (?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, lieu.getIdLieu());
            stmt.setString(2, lieu.getDesign());
            stmt.setString(3, lieu.getProvince());
            stmt.executeUpdate();
        }
    }

    public List<Lieu> findAll() throws SQLException {
        List<Lieu> lieux = new ArrayList<>();
        String sql = "SELECT * FROM LIEU";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                lieux.add(new Lieu(
                    rs.getString("idLieu"),
                    rs.getString("design"),
                    rs.getString("province")
                ));
            }
        }
        return lieux;
    }

    public Lieu findById(String idLieu) throws SQLException {
        if (idLieu == null || idLieu.trim().isEmpty()) {
            return null;
        }
        String sql = "SELECT * FROM LIEU WHERE idLieu = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, idLieu);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Lieu(
                        rs.getString("idLieu"),
                        rs.getString("design"),
                        rs.getString("province")
                    );
                }
                return null;
            }
        }
    }

    public void update(Lieu lieu) throws SQLException {
        String sql = "UPDATE LIEU SET design = ?, province = ? WHERE idLieu = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, lieu.getDesign());
            stmt.setString(2, lieu.getProvince());
            stmt.setString(3, lieu.getIdLieu());
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Aucun lieu trouvé avec l'ID : " + lieu.getIdLieu());
            }
        }
    }

    public void delete(String idLieu) throws SQLException {
        if (idLieu == null || idLieu.trim().isEmpty()) {
            throw new IllegalArgumentException("L'ID du lieu ne peut pas être null ou vide.");
        }

        // Check for dependent records in Affectation
        String checkSql = "SELECT COUNT(*) FROM affecter WHERE ancienLieu = ? OR nouveauLieu = ?";
        try (Connection conn = getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
            checkStmt.setString(1, idLieu);
            checkStmt.setString(2, idLieu);
            try (ResultSet rs = checkStmt.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    throw new SQLException("Impossible de supprimer le lieu avec l'ID " + idLieu + 
                        " car il est référencé dans la table AFFECTATION.");
                }
            }
        }

        // Proceed with deletion
        String sql = "DELETE FROM LIEU WHERE idLieu = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, idLieu);
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Aucun lieu trouvé avec l'ID : " + idLieu);
            }
        }
    }
}