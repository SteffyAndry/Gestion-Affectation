package service;

import dao.LieuDAO;
import model.Lieu;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.List;

/**
 * Service class for managing lieu-related business logic.
 * Interacts with LieuDAO to perform CRUD operations.
 */
public class LieuService {
    private static final Logger LOGGER = LoggerFactory.getLogger(LieuService.class);
    private final LieuDAO lieuDAO = new LieuDAO();

    /**
     * Creates a new lieu in the database.
     * @param lieu The lieu to create.
     * @throws SQLException If a database error occurs.
     */
    public void createLieu(Lieu lieu) throws SQLException {
        lieuDAO.create(lieu);
        LOGGER.info("Lieu créé avec succès : {}", lieu.getIdLieu());
    }

    /**
     * Retrieves all lieux from the database.
     * @return A list of all lieux.
     * @throws SQLException If a database error occurs.
     */
    public List<Lieu> getAllLieux() throws SQLException {
        List<Lieu> lieux = lieuDAO.findAll();
        LOGGER.info("Récupération de {} lieux", lieux.size());
        return lieux;
    }

    /**
     * Updates an existing lieu in the database.
     * @param lieu The lieu to update.
     * @throws SQLException If a database error occurs.
     */
    public void updateLieu(Lieu lieu) throws SQLException {
        lieuDAO.update(lieu);
        LOGGER.info("Lieu mis à jour avec succès : {}", lieu.getIdLieu());
    }

    /**
     * Deletes a lieu from the database by its ID.
     * @param idLieu The ID of the lieu to delete.
     * @throws SQLException If a database error occurs or the lieu is referenced.
     */
    public void deleteLieu(String idLieu) throws SQLException {
        try {
            lieuDAO.delete(idLieu);
            LOGGER.info("Lieu supprimé avec succès : {}", idLieu);
        } catch (SQLException e) {
            LOGGER.error("Erreur lors de la suppression du lieu {} : {}", idLieu, e.getMessage());
            throw new SQLException("Échec de la suppression du lieu : " + e.getMessage(), e);
        }
    }
}