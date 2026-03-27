package service;

import dao.AffectationDAO;
import model.Affectation;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Service class for managing affectation-related business logic.
 * Interacts with AffectationDAO to perform CRUD operations and specific queries.
 */
public class AffectationService {
    private final AffectationDAO affectationDAO = new AffectationDAO();

    /**
     * Creates a new affectation in the database.
     * @param affectation The affectation to create.
     * @throws SQLException If a database error occurs.
     * @throws IllegalArgumentException If required fields are invalid.
     */
    public void createAffectation(Affectation affectation) throws SQLException {
        validateAffectation(affectation);
        try {
            affectationDAO.create(affectation);
        } catch (SQLException e) {
            throw new SQLException("Échec de la création de l'affectation : " + e.getMessage() + " (SQLState: " + e.getSQLState() + ")", e);
        }
    }

    /**
     * Retrieves all affectations from the database.
     * @return A list of all affectations.
     * @throws SQLException If a database error occurs.
     */
    public List<Affectation> getAllAffectations() throws SQLException {
        try {
            return affectationDAO.findAll();
        } catch (SQLException e) {
            throw new SQLException("Échec de la récupération des affectations : " + e.getMessage() + " (SQLState: " + e.getSQLState() + ")", e);
        }
    }

    /**
     * Updates an existing affectation in the database.
     * @param affectation The affectation to update.
     * @throws SQLException If a database error occurs.
     * @throws IllegalArgumentException If required fields are invalid.
     */
    public void updateAffectation(Affectation affectation) throws SQLException {
        validateAffectation(affectation);
        try {
            affectationDAO.update(affectation);
        } catch (SQLException e) {
            throw new SQLException("Échec de la mise à jour de l'affectation : " + e.getMessage() + " (SQLState: " + e.getSQLState() + ")", e);
        }
    }

    /**
     * Deletes an affectation from the database by its ID.
     * @param numAffect The ID of the affectation to delete.
     * @throws SQLException If a database error occurs.
     * @throws IllegalArgumentException If numAffect is empty or null.
     */
    public void deleteAffectation(String numAffect) throws SQLException {
        if (numAffect == null || numAffect.trim().isEmpty()) {
            throw new IllegalArgumentException("L'ID de l'affectation ne peut pas être vide.");
        }
        try {
            affectationDAO.delete(numAffect);
        } catch (SQLException e) {
            throw new SQLException("Échec de la suppression de l'affectation : " + e.getMessage() + " (SQLState: " + e.getSQLState() + ")", e);
        }
    }

    /**
     * Retrieves the history of affectations for a specific employee.
     * @param numEmp The employee ID.
     * @return A list of affectations for the employee.
     * @throws SQLException If a database error occurs.
     * @throws IllegalArgumentException If numEmp is empty or null.
     */
    public List<Affectation> getHistoriqueAffectations(String numEmp) throws SQLException {
        if (numEmp == null || numEmp.trim().isEmpty()) {
            throw new IllegalArgumentException("L'ID de l'employé ne peut pas être vide.");
        }
        try {
            return affectationDAO.findByNumEmp(numEmp);
        } catch (SQLException e) {
            throw new SQLException("Échec de la récupération de l'historique des affectations : " + e.getMessage() + " (SQLState: " + e.getSQLState() + ")", e);
        }
    }

    /**
     * Retrieves affectations between two dates.
     * @param startDate The start date of the range.
     * @param endDate The end date of the range.
     * @return A list of affectations within the date range.
     * @throws SQLException If a database error occurs.
     * @throws IllegalArgumentException If dates are null.
     */
    public List<Affectation> getAffectationsBetweenDates(LocalDate startDate, LocalDate endDate) throws SQLException {
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Les dates de début et de fin ne peuvent pas être nulles.");
        }
        try {
            return affectationDAO.findBetweenDates(startDate, endDate);
        } catch (SQLException e) {
            throw new SQLException("Échec de la récupération des affectations par dates : " + e.getMessage() + " (SQLState: " + e.getSQLState() + ")", e);
        }
    }

    /**
     * Validates an affectation's required fields.
     * @param affectation The affectation to validate.
     * @throws IllegalArgumentException If required fields are invalid.
     */
    private void validateAffectation(Affectation affectation) {
        if (affectation == null) {
            throw new IllegalArgumentException("L'affectation ne peut pas être null.");
        }
        if (affectation.getNumAffect() == null || affectation.getNumAffect().trim().isEmpty()) {
            throw new IllegalArgumentException("L'ID de l'affectation ne peut pas être vide.");
        }
        if (affectation.getNumEmp() == null || affectation.getNumEmp().trim().isEmpty()) {
            throw new IllegalArgumentException("L'ID de l'employé ne peut pas être vide.");
        }
        if (affectation.getNouveauLieu() == null || affectation.getNouveauLieu().trim().isEmpty()) {
            throw new IllegalArgumentException("Le nouveau lieu ne peut pas être vide.");
        }
        if (affectation.getDateAffect() == null) {
            throw new IllegalArgumentException("La date d'affectation ne peut pas être nulle.");
        }
        if (affectation.getDatePriseService() == null) {
            throw new IllegalArgumentException("La date de prise de service ne peut pas être nulle.");
        }
    }
}