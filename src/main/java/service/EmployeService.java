package service;

import dao.EmployeDAO;
import model.Employe;

import java.sql.SQLException;
import java.util.List;
import java.util.regex.Pattern;

public class EmployeService {
    private final EmployeDAO employeDAO = new EmployeDAO();
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");

    public void createEmploye(Employe employe) throws SQLException {
        validateEmploye(employe);
        try {
            employeDAO.create(employe);
        } catch (SQLException e) {
            throw new SQLException("Échec de la création de l'employé : " + e.getMessage() + " (SQLState: " + e.getSQLState() + ")", e);
        }
    }

    public void updateEmploye(Employe employe) throws SQLException {
        validateEmploye(employe);
        try {
            employeDAO.update(employe);
        } catch (SQLException e) {
            throw new SQLException("Échec de la mise à jour de l'employé : " + e.getMessage() + " (SQLState: " + e.getSQLState() + ")", e);
        }
    }

    public void deleteEmploye(String numEmp) throws SQLException {
        if (numEmp == null || numEmp.trim().isEmpty()) {
            throw new IllegalArgumentException("L'ID de l'employé ne peut pas être vide.");
        }
        try {
            employeDAO.delete(numEmp);
        } catch (SQLException e) {
            throw new SQLException("Échec de la suppression de l'employé : " + e.getMessage() + " (SQLState: " + e.getSQLState() + ")", e);
        }
    }

    public List<Employe> getAllEmployes() throws SQLException {
        try {
            return employeDAO.findAll();
        } catch (SQLException e) {
            throw new SQLException("Échec de la récupération des employés : " + e.getMessage() + " (SQLState: " + e.getSQLState() + ")", e);
        }
    }

    public List<Employe> searchEmployes(String searchTerm) throws SQLException {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            throw new IllegalArgumentException("Le terme de recherche ne peut pas être vide.");
        }
        try {
            return employeDAO.searchByNomOrPrenom(searchTerm);
        } catch (SQLException e) {
            throw new SQLException("Échec de la recherche des employés : " + e.getMessage() + " (SQLState: " + e.getSQLState() + ")", e);
        }
    }

    public List<Employe> getNonAffectes() throws SQLException {
        try {
            return employeDAO.findNonAffectes();
        } catch (SQLException e) {
            throw new SQLException("Échec de la récupération des employés non affectés : " + e.getMessage() + " (SQLState: " + e.getSQLState() + ")", e);
        }
    }

    private void validateEmploye(Employe employe) throws IllegalArgumentException {
        if (employe == null) {
            throw new IllegalArgumentException("L'employé ne peut pas être null.");
        }
        if (employe.getNumEmp() == null || employe.getNumEmp().trim().isEmpty()) {
            throw new IllegalArgumentException("L'ID de l'employé ne peut pas être vide.");
        }
        if (employe.getIdLieu() == null || employe.getIdLieu().trim().isEmpty()) {
            throw new IllegalArgumentException("L'ID du lieu ne peut pas être vide.");
        }
        if (employe.getNom() == null || employe.getNom().trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom de l'employé ne peut pas être vide.");
        }
        if (employe.getPrenom() == null || employe.getPrenom().trim().isEmpty()) {
            throw new IllegalArgumentException("Le prénom de l'employé ne peut pas être vide.");
        }
        if (employe.getMail() != null && !employe.getMail().isEmpty() && !EMAIL_PATTERN.matcher(employe.getMail()).matches()) {
            throw new IllegalArgumentException("L'email n'est pas valide.");
        }
        if (employe.getCivilite() != null && employe.getCivilite().length() > 10) {
            throw new IllegalArgumentException("La civilité ne peut pas dépasser 10 caractères.");
        }
        if (employe.getNom().length() > 50) {
            throw new IllegalArgumentException("Le nom ne peut pas dépasser 50 caractères.");
        }
        if (employe.getPrenom().length() > 50) {
            throw new IllegalArgumentException("Le prénom ne peut pas dépasser 50 caractères.");
        }
        if (employe.getMail() != null && employe.getMail().length() > 100) {
            throw new IllegalArgumentException("L'email ne peut pas dépasser 100 caractères.");
        }
        if (employe.getPoste() != null && employe.getPoste().length() > 50) {
            throw new IllegalArgumentException("Le poste ne peut pas dépasser 50 caractères.");
        }
    }
}