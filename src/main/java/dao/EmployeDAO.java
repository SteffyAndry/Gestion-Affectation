package dao;

import model.Employe;
import util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la table EMPLOYE.
 */
public class EmployeDAO {

    /*------------------------------------------------------------------*
     *                      MÉTHODES UTILITAIRES                         *
     *------------------------------------------------------------------*/

    /** Retourne une connexion à la base. */
    private Connection getConnection() throws SQLException {
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) {
            throw new SQLException("Échec de la connexion à la base de données : connexion null.");
        }
        // Test de la connexion
        try (Statement st = conn.createStatement()) {
            st.executeQuery("SELECT 1");
        } catch (SQLException e) {
            throw new SQLException("Échec du test de connexion : " + e.getMessage() + " (SQLState: " + e.getSQLState() + ")", e);
        }
        return conn;
    }

    /** Teste l'existence d'un employé. */
    private boolean exists(String numEmp) throws SQLException {
        String sql = "SELECT 1 FROM EMPLOYE WHERE numEmp = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, numEmp);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** Teste l'existence d'un lieu. */
    private boolean lieuExists(String idLieu) throws SQLException {
        String sql = "SELECT 1 FROM LIEU WHERE idLieu = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idLieu);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** Teste si l'employé a des affectations. */
    private boolean hasAffectations(String numEmp) throws SQLException {
        String sql = "SELECT 1 FROM AFFECTER WHERE numEmp = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, numEmp);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /*------------------------------------------------------------------*
     *                           CRUD                                    *
     *------------------------------------------------------------------*/

    /** Insère un employé ou le met à jour s'il existe déjà. */
    public void create(Employe emp) throws SQLException {
        if (emp == null || emp.getNumEmp() == null || emp.getIdLieu() == null || emp.getNom() == null || emp.getPrenom() == null) {
            throw new SQLException("Données de l'employé incomplètes : numEmp, idLieu, nom ou prenom manquant.");
        }
        if (emp.getNumEmp().trim().isEmpty() || emp.getIdLieu().trim().isEmpty() || emp.getNom().trim().isEmpty() || emp.getPrenom().trim().isEmpty()) {
            throw new SQLException("L'ID de l'employé, l'ID du lieu, le nom ou le prénom ne peut pas être vide.");
        }

        // Vérifie si le lieu existe
        if (!lieuExists(emp.getIdLieu())) {
            throw new SQLException("Le lieu avec l'ID " + emp.getIdLieu() + " n'existe pas.");
        }

        if (exists(emp.getNumEmp())) {
            update(emp); // Mise à jour si l'employé existe
            System.out.println("Employé mis à jour : " + emp.getNumEmp());
        } else {
            String sql = "INSERT INTO EMPLOYE (numEmp, civilite, nom, prenom, mail, poste, idLieu) VALUES (?, ?, ?, ?, ?, ?, ?)";
            try (Connection conn = getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, emp.getNumEmp());
                ps.setString(2, emp.getCivilite() != null ? emp.getCivilite() : "");
                ps.setString(3, emp.getNom());
                ps.setString(4, emp.getPrenom());
                ps.setString(5, emp.getMail() != null ? emp.getMail() : "");
                ps.setString(6, emp.getPoste() != null ? emp.getPoste() : "");
                ps.setString(7, emp.getIdLieu());
                int rowsAffected = ps.executeUpdate();
                if (rowsAffected > 0) {
                    System.out.println("Employé inséré : " + emp.getNumEmp());
                } else {
                    throw new SQLException("Échec de l'insertion de l'employé : " + emp.getNumEmp());
                }
            } catch (SQLException e) {
                String msg = "Erreur lors de l'insertion de l'employé : " + e.getMessage() + " (SQLState: " + e.getSQLState() + ")";
                if (e.getSQLState() != null && e.getSQLState().equals("23505")) {
                    msg = "Erreur d'intégrité : l'ID " + emp.getNumEmp() + " ou l'email " + emp.getMail() + " existe déjà.";
                } else if (e.getSQLState() != null && e.getSQLState().equals("23502")) {
                    msg = "Erreur : un champ requis (nom, prénom) est vide ou null.";
                }
                throw new SQLException(msg, e);
            }
        }
    }

    /** Met à jour un employé. */
    public void update(Employe emp) throws SQLException {
        if (emp == null || emp.getNumEmp() == null || emp.getIdLieu() == null || emp.getNom() == null || emp.getPrenom() == null) {
            throw new SQLException("Données de l'employé incomplètes : numEmp, idLieu, nom ou prenom manquant.");
        }
        if (emp.getNumEmp().trim().isEmpty() || emp.getIdLieu().trim().isEmpty() || emp.getNom().trim().isEmpty() || emp.getPrenom().trim().isEmpty()) {
            throw new SQLException("L'ID de l'employé, l'ID du lieu, le nom ou le prénom ne peut pas être vide.");
        }

        // Vérifie si le lieu existe
        if (!lieuExists(emp.getIdLieu())) {
            throw new SQLException("Le lieu avec l'ID " + emp.getIdLieu() + " n'existe pas.");
        }

        String sql = "UPDATE EMPLOYE SET civilite = ?, nom = ?, prenom = ?, mail = ?, poste = ?, idLieu = ? WHERE numEmp = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, emp.getCivilite() != null ? emp.getCivilite() : "");
            ps.setString(2, emp.getNom());
            ps.setString(3, emp.getPrenom());
            ps.setString(4, emp.getMail() != null ? emp.getMail() : "");
            ps.setString(5, emp.getPoste() != null ? emp.getPoste() : "");
            ps.setString(6, emp.getIdLieu());
            ps.setString(7, emp.getNumEmp());
            int rowsAffected = ps.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Aucun employé trouvé avec l'ID : " + emp.getNumEmp());
            }
        } catch (SQLException e) {
            String msg = "Erreur lors de la mise à jour de l'employé : " + e.getMessage() + " (SQLState: " + e.getSQLState() + ")";
            if (e.getSQLState() != null && e.getSQLState().equals("23505")) {
                msg = "Erreur d'intégrité : l'email " + emp.getMail() + " existe déjà.";
            } else if (e.getSQLState() != null && e.getSQLState().equals("23502")) {
                msg = "Erreur : un champ requis (nom, prénom) est vide ou null.";
            }
            throw new SQLException(msg, e);
        }
    }

    /** Supprime un employé. */
    public void delete(String numEmp) throws SQLException {
        if (numEmp == null || numEmp.trim().isEmpty()) {
            throw new SQLException("L'ID de l'employé ne peut pas être vide.");
        }

        // Vérifie si l'employé a des affectations
        if (hasAffectations(numEmp)) {
            throw new SQLException("Impossible de supprimer l'employé " + numEmp + " : des affectations existent.");
        }

        String sql = "DELETE FROM EMPLOYE WHERE numEmp = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, numEmp);
            int rowsAffected = ps.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Aucun employé trouvé avec l'ID : " + numEmp);
            }
            System.out.println("Employé supprimé : " + numEmp);
        } catch (SQLException e) {
            throw new SQLException("Erreur lors de la suppression de l'employé : " + e.getMessage() + " (SQLState: " + e.getSQLState() + ")", e);
        }
    }

    /*------------------------------------------------------------------*
     *                      REQUÊTES DE LECTURE                          *
     *------------------------------------------------------------------*/

    /** Retourne tous les employés. */
    public List<Employe> findAll() throws SQLException {
        List<Employe> list = new ArrayList<>();
        String sql = "SELECT * FROM EMPLOYE";
        try (Connection conn = getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (SQLException e) {
            throw new SQLException("Erreur lors de la récupération des employés : " + e.getMessage() + " (SQLState: " + e.getSQLState() + ")", e);
        }
        return list;
    }

    /** Recherche par nom ou prénom (insensible à la casse). */
    public List<Employe> searchByNomOrPrenom(String term) throws SQLException {
        List<Employe> list = new ArrayList<>();
        String sql = "SELECT * FROM EMPLOYE WHERE UPPER(nom) LIKE UPPER(?) OR UPPER(prenom) LIKE UPPER(?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String pattern = "%" + term + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        } catch (SQLException e) {
            throw new SQLException("Erreur lors de la recherche des employés : " + e.getMessage() + " (SQLState: " + e.getSQLState() + ")", e);
        }
        return list;
    }

    /** Liste des employés non encore affectés. */
    public List<Employe> findNonAffectes() throws SQLException {
        List<Employe> list = new ArrayList<>();
        String sql = "SELECT * FROM EMPLOYE WHERE numEmp NOT IN (SELECT numEmp FROM AFFECTER)";
        try (Connection conn = getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (SQLException e) {
            throw new SQLException("Erreur lors de la récupération des employés non affectés : " + e.getMessage() + " (SQLState: " + e.getSQLState() + ")", e);
        }
        return list;
    }

    /*------------------------------------------------------------------*
     *                     MÉTHODE DE MAPPAGE                            *
     *------------------------------------------------------------------*/

    /** Convertit la ligne courante du ResultSet en objet Employe. */
    private Employe map(ResultSet rs) throws SQLException {
        return new Employe(
            rs.getString("numEmp"),
            rs.getString("civilite"),
            rs.getString("nom"),
            rs.getString("prenom"),
            rs.getString("mail"),
            rs.getString("poste"),
            rs.getString("idLieu")
        );
    }
}