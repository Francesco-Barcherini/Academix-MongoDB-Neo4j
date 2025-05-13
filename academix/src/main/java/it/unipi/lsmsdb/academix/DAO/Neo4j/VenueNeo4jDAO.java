package it.unipi.lsmsdb.academix.DAO.Neo4j;

import org.springframework.stereotype.Repository;

import it.unipi.lsmsdb.academix.DAO.exception.DAOException;
import it.unipi.lsmsdb.academix.DTO.VenueDTO;
import it.unipi.lsmsdb.academix.Model.Neo4j.Venue;
import it.unipi.lsmsdb.academix.Repository.Neo4j.VenueNeo4jRepository;

@Repository
public class VenueNeo4jDAO {

    VenueNeo4jRepository repo;
    public VenueNeo4jDAO(VenueNeo4jRepository repo) {
        this.repo = repo;
    }

    public Venue addVenue(VenueDTO venueDTO) throws DAOException {
        Venue venue = new Venue();
        venue.setId(venueDTO.getId());
        venue.setName(venueDTO.getName());
        try {
            return repo.save(venue);
        } catch (Exception e) {
            e.printStackTrace();
            throw new DAOException("Error saving Neo4j venue: " + e.getMessage(), e);
        }
    }
}
