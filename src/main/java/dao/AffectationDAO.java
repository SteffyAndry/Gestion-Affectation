package dao;

import model.Affectation;
import util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO class for managing Affectation entities in the database.
 * Provides CRUD operations and specific queries for the AFFECTER table.
 */
public class AffectationDAO {

    /*------------------------------------------------------------------*
     *  Méthodes utilitaires                                            *
     *------------------------------------------------------------------*/

    /** Établit une connexion à la base de données. */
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

    /** Vérifie si une affectation existe déjà. */
    public boolean exists(String numAffect) throws SQLException {
        String sql = "SELECT 1 FROM AFFECTER WHERE numAffect = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, numAffect);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** Vérifie si un employé existe. */
    private boolean employeExists(String numEmp) throws SQLException {
        String sql = "SELECT 1 FROM EMPLOYE WHERE numEmp = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, numEmp);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** Vérifie si un lieu existe. */
    private boolean lieuExists(String idLieu) throws SQLException {
        if (idLieu == null || idLieu.trim().isEmpty()) {
            return true; // ancienLieu peut être vide pour la première affectation
        }
        String sql = "SELECT 1 FROM LIEU WHERE idLieu = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, idLieu);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    /*------------------------------------------------------------------*
     *  CRUD                                                            *
     *------------------------------------------------------------------*/

    /**
     * Crée une nouvelle affectation. Si numAffect existe déjà,
     * on effectue plutôt un update pour éviter la clé dupliquée.
     */
    public void create(Affectation affectation) throws SQLException {
        if (affectation == null || affectation.getNumAffect() == null || affectation.getNumEmp() == null || affectation.getNouveauLieu() == null) {
            throw new SQLException("Données de l'affectation incomplètes : numAffect, numEmp ou nouveauLieu manquant.");
        }
        if (affectation.getNumAffect().trim().isEmpty() || affectation.getNumEmp().trim().isEmpty() || affectation.getNouveauLieu().trim().isEmpty()) {
            throw new SQLException("L'ID de l'affectation, l'ID de l'employé ou le nouveau lieu ne peut pas être vide.");
        }
        if (affectation.getDateAffect() == null || affectation.getDatePriseService() == null) {
            throw new SQLException("Les dates d'affectation et de prise de service ne peuvent pas être nulles.");
        }

        // Vérifier l'existence de l'employé
        if (!employeExists(affectation.getNumEmp())) {
            throw new SQLException("L'employé avec l'ID " + affectation.getNumEmp() + " n'existe pas.");
        }

        // Vérifier l'existence des lieux
        if (!lieuExists(affectation.getAncienLieu())) {
            throw new SQLException("L'ancien lieu avec l'ID " + affectation.getAncienLieu() + " n'existe pas.");
        }
        if (!lieuExists(affectation.getNouveauLieu())) {
            throw new SQLException("Le nouveau lieu avec l'ID " + affectation.getNouveauLieu() + " n'existe pas.");
        }

        if (exists(affectation.getNumAffect())) {
            update(affectation); // Mise à jour si l'affectation existe
            System.out.println("Affectation mise à jour : " + affectation.getNumAffect());
        } else {
            String sql = "INSERT INTO AFFECTER (numAffect, numEmp, ancienLieu, nouveauLieu, dateAffect, datePriseService) VALUES (?, ?, ?, ?, ?, ?)";
            try (Connection conn = getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, affectation.getNumAffect());
                stmt.setString(2, affectation.getNumEmp());
                stmt.setString(3, affectation.getAncienLieu() != null ? affectation.getAncienLieu() : "");
                stmt.setString(4, affectation.getNouveauLieu());
                stmt.setDate(5, Date.valueOf(affectation.getDateAffect()));
                stmt.setDate(6, Date.valueOf(affectation.getDatePriseService()));
                int rowsAffected = stmt.executeUpdate();
                if (rowsAffected > 0) {
                    System.out.println("Affectation insérée : " + affectation.getNumAffect());
                } else {
                    throw new SQLException("Échec de l'insertion de l'affectation : " + affectation.getNumAffect());
                }
            } catch (SQLException e) {
                String msg = "Erreur lors de l'insertion de l'affectation : " + e.getMessage() + " (SQLState: " + e.getSQLState() + ")";
                if (e.getSQLState() != null && e.getSQLState().equals("23505")) {
                    msg = "Erreur d'intégrité : l'ID " + affectation.getNumAffect() + " existe déjà.";
                } else if (e.getSQLState() != null && e.getSQLState().equals("23503")) {
                    msg = "Erreur de clé étrangère : employé ou lieu non valide.";
                } else if (e.getSQLState() != null && e.getSQLState().equals("23502")) {
                    msg = "Erreur : un champ requis (numEmp, nouveauLieu, dates) est vide ou null.";
                }
                throw new SQLException(msg, e);
            }
        }
    }

    /** Met à jour une affectation existante. */
    public void update(Affectation affectation) throws SQLException {
        if (affectation == null || affectation.getNumAffect() == null || affectation.getNumEmp() == null || affectation.getNouveauLieu() == null) {
            throw new SQLException("Données de l'affectation incomplètes : numAffect, numEmp ou nouveauLieu manquant.");
        }
        if (affectation.getNumAffect().trim().isEmpty() || affectation.getNumEmp().trim().isEmpty() || affectation.getNouveauLieu().trim().isEmpty()) {
            throw new SQLException("L'ID de l'affectation, l'ID de l'employé ou le nouveau lieu ne peut pas être vide.");
        }
        if (affectation.getDateAffect() == null || affectation.getDatePriseService() == null) {
            throw new SQLException("Les dates d'affectation et de prise de service ne peuvent pas être nulles.");
        }

        // Vérifier l'existence de l'employé
        if (!employeExists(affectation.getNumEmp())) {
            throw new SQLException("L'employé avec l'ID " + affectation.getNumEmp() + " n'existe pas.");
        }

        // Vérifier l'existence des lieux
        if (!lieuExists(affectation.getAncienLieu())) {
            throw new SQLException("L'ancien lieu avec l'ID " + affectation.getAncienLieu() + " n'existe pas.");
        }
        if (!lieuExists(affectation.getNouveauLieu())) {
            throw new SQLException("Le nouveau lieu avec l'ID " + affectation.getNouveauLieu() + " n'existe pas.");
        }

        String sql = "UPDATE AFFECTER SET numEmp = ?, ancienLieu = ?, nouveauLieu = ?, dateAffect = ?, datePriseService = ? WHERE numAffect = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, affectation.getNumEmp());
            stmt.setString(2, affectation.getAncienLieu() != null ? affectation.getAncienLieu() : "");
            stmt.setString(3, affectation.getNouveauLieu());
            stmt.setDate(4, Date.valueOf(affectation.getDateAffect()));
            stmt.setDate(5, Date.valueOf(affectation.getDatePriseService()));
            stmt.setString(6, affectation.getNumAffect());
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Aucune affectation trouvée avec l'ID : " + affectation.getNumAffect());
            }
        } catch (SQLException e) {
            String msg = "Erreur lors de la mise à jour de l'affectation : " + e.getMessage() + " (SQLState: " + e.getSQLState() + ")";
            if (e.getSQLState() != null && e.getSQLState().equals("23503")) {
                msg = "Erreur de clé étrangère : employé ou lieu non valide.";
            } else if (e.getSQLState() != null && e.getSQLState().equals("23502")) {
                msg = "Erreur : un champ requis (numEmp, nouveauLieu, dates) est vide ou null.";
            }
            throw new SQLException(msg, e);
        }
    }

    /** Supprime une affectation. */
    public void delete(String numAffect) throws SQLException {
        if (numAffect == null || numAffect.trim().isEmpty()) {
            throw new SQLException("L'ID de l'affectation ne peut pas être vide.");
        }
        String sql = "DELETE FROM AFFECTER WHERE numAffect = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, numAffect);
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Aucune affectation trouvée avec l'ID : " + numAffect);
            }
            System.out.println("Affectation supprimée : " + numAffect);
        } catch (SQLException e) {
            throw new SQLException("Erreur lors de la suppression de l'affectation : " + e.getMessage() + " (SQLState: " + e.getSQLState() + ")", e);
        }
    }

    /*------------------------------------------------------------------*
     *  Requêtes de lecture                                             *
     *------------------------------------------------------------------*/

    /** Retourne toutes les affectations. */
    public List<Affectation> findAll() throws SQLException {
        List<Affectation> list = new ArrayList<>();
        String sql = "SELECT * FROM AFFECTER";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (SQLException e) {
            throw new SQLException("Erreur lors de la récupération des affectations : " + e.getMessage() + " (SQLState: " + e.getSQLState() + ")", e);
        }
        return list;
    }

    /** Historique d’un employé. */
    public List<Affectation> findByNumEmp(String numEmp) throws SQLException {
        if (numEmp == null || numEmp.trim().isEmpty()) {
            throw new SQLException("L'ID de l'employé ne peut pas être vide.");
        }
        List<Affectation> list = new ArrayList<>();
        String sql = "SELECT * FROM AFFECTER WHERE numEmp = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, numEmp);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        } catch (SQLException e) {
            throw new SQLException("Erreur lors de la récupération de l'historique des affectations : " + e.getMessage() + " (SQLState: " + e.getSQLState() + ")", e);
        }
        return list;
    }

    /** Affectations entre deux dates. */
    public List<Affectation> findBetweenDates(LocalDate start, LocalDate end) throws SQLException {
        if (start == null || end == null) {
            throw new SQLException("Les dates de début et de fin ne peuvent pas être nulles.");
        }
        List<Affectation> list = new ArrayList<>();
        String sql = "SELECT * FROM AFFECTER WHERE dateAffect BETWEEN ? AND ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDate(1, Date.valueOf(start));
            stmt.setDate(2, Date.valueOf(end));
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        } catch (SQLException e) {
            throw new SQLException("Erreur lors de la récupération des affectations par dates : " + e.getMessage() + " (SQLState: " + e.getSQLState() + ")", e);
        }
        return list;
    }

    /*------------------------------------------------------------------*
     *  Mapping ResultSet → Objet                                       *
     *------------------------------------------------------------------*/

    private Affectation map(ResultSet rs) throws SQLException {
        return new Affectation(
            rs.getString("numAffect"),
            rs.getString("numEmp"),
            rs.getString("ancienLieu"),
            rs.getString("nouveauLieu"),
            rs.getDate("dateAffect").toLocalDate(),
            rs.getDate("datePriseService").toLocalDate()
        );
    }
}