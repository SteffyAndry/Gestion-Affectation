package model;

import java.time.LocalDate;

/**
 * Entity class representing an affectation in the database.
 */
public class Affectation {
    private String numAffect;
    private String numEmp;
    private String ancienLieu;
    private String nouveauLieu;
    private LocalDate dateAffect;
    private LocalDate datePriseService;

    public Affectation(String numAffect, String numEmp, String ancienLieu, String nouveauLieu, LocalDate dateAffect, LocalDate datePriseService) {
        this.numAffect = numAffect;
        this.numEmp = numEmp;
        this.ancienLieu = ancienLieu;
        this.nouveauLieu = nouveauLieu;
        this.dateAffect = dateAffect;
        this.datePriseService = datePriseService;
    }

    // Getters and Setters
    public String getNumAffect() { return numAffect; }
    public void setNumAffect(String numAffect) { this.numAffect = numAffect; }
    public String getNumEmp() { return numEmp; }
    public void setNumEmp(String numEmp) { this.numEmp = numEmp; }
    public String getAncienLieu() { return ancienLieu; }
    public void setAncienLieu(String ancienLieu) { this.ancienLieu = ancienLieu; }
    public String getNouveauLieu() { return nouveauLieu; }
    public void setNouveauLieu(String nouveauLieu) { this.nouveauLieu = nouveauLieu; }
    public LocalDate getDateAffect() { return dateAffect; }
    public void setDateAffect(LocalDate dateAffect) { this.dateAffect = dateAffect; }
    public LocalDate getDatePriseService() { return datePriseService; }
    public void setDatePriseService(LocalDate datePriseService) { this.datePriseService = datePriseService; }

    @Override
    public String toString() {
        return "Affectation{" +
               "numAffect='" + numAffect + '\'' +
               ", numEmp='" + numEmp + '\'' +
               ", ancienLieu='" + ancienLieu + '\'' +
               ", nouveauLieu='" + nouveauLieu + '\'' +
               ", dateAffect=" + dateAffect +
               ", datePriseService=" + datePriseService +
               '}';
    }
}