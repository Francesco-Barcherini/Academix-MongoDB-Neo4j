package it.unipi.lsmsdb.academix.DAO.MongoDB;

import java.util.Optional;

import org.springframework.stereotype.Repository;

import it.unipi.lsmsdb.academix.DAO.exception.DAOException;
import it.unipi.lsmsdb.academix.DTO.VenueDTO;
import it.unipi.lsmsdb.academix.Model.MongoDB.Venue;
import it.unipi.lsmsdb.academix.Repository.MongoDB.VenueMongoRepository;

@Repository
public class VenueMongoDAO {

    VenueMongoRepository repo;
    public VenueMongoDAO(VenueMongoRepository repo) {
        this.repo = repo;
    }

    public Venue addVenue(VenueDTO venueDTO) throws DAOException {
        Venue venue = new Venue();
        venue.setId(venueDTO.getId());
        venue.setName(venueDTO.getName());
        venue.setType(venueDTO.getType());
        venue.setIssn(venueDTO.getIssn());
        venue.setPublisher(venueDTO.getPublisher());
        try {
            return repo.save(venue);
        } catch (Exception e) {
            throw new DAOException("Error saving Mongo venue: " + e.getMessage(), e);
        }
    }

    public Venue updateVenue(VenueDTO venueDTO) throws DAOException {
        // Update the existing Venue object and save it to the database
        Venue venue = repo.findById(venueDTO.getId())
            .orElseThrow(() -> new DAOException("Venue not found"));
        venue.setName(venueDTO.getName());
        venue.setType(venueDTO.getType());
        venue.setIssn(venueDTO.getIssn());
        venue.setPublisher(venueDTO.getPublisher());
        try {
            return repo.save(venue);
        } catch (Exception e) {
            throw new DAOException("Error updating Mongo venue: " + e.getMessage(), e);
        }
    }

    public Optional<Venue> getVenueById(String venueId) throws DAOException {
        try {
            return repo.findById(venueId);
        } catch (Exception e) {
            throw new DAOException("Error retrieving venue: " + e.getMessage(), e);
        }
    }

    public void deleteVenue(String id) throws DAOException {
        try {
            repo.deleteById(id);
        } catch (Exception e) {
            throw new DAOException("Error deleting Mongo venue: " + e.getMessage(), e);
        }
    }
}
