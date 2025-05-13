package it.unipi.lsmsdb.academix.Service.impl;

import org.springframework.stereotype.Service;

import it.unipi.lsmsdb.academix.DAO.MongoDB.VenueMongoDAO;
import it.unipi.lsmsdb.academix.DAO.Neo4j.VenueNeo4jDAO;
import it.unipi.lsmsdb.academix.DAO.exception.DAOException;
import it.unipi.lsmsdb.academix.DTO.VenueDTO;
import it.unipi.lsmsdb.academix.Model.MongoDB.Venue;
import it.unipi.lsmsdb.academix.Service.VenueService;
import it.unipi.lsmsdb.academix.Service.exception.AcademixServiceException;

@Service
public class VenueServiceImpl implements VenueService {
    private final VenueMongoDAO venueMongoDAO;
    private final VenueNeo4jDAO venueNeo4jDAO;

    public VenueServiceImpl(VenueMongoDAO venueMongoDAO, VenueNeo4jDAO venueNeo4jDAO) {
        this.venueMongoDAO = venueMongoDAO;
        this.venueNeo4jDAO = venueNeo4jDAO;
    }

    private VenueDTO toVenueDTO(Venue venue) {
        VenueDTO venueDTO = new VenueDTO();
        venueDTO.setId(venue.getId());
        venueDTO.setName(venue.getName());
        venueDTO.setType(venue.getType());
        venueDTO.setIssn(venue.getIssn());
        venueDTO.setPublisher(venue.getPublisher());
        return venueDTO;
    }

    @Override
    public VenueDTO addVenue(VenueDTO venueDTO) throws AcademixServiceException {
        try {
            // Save the venue in MongoDB
            Venue venue = venueMongoDAO.addVenue(venueDTO);
            
            VenueDTO venueCreatedDTO = toVenueDTO(venue);
            venueNeo4jDAO.addVenue(venueCreatedDTO);
            return venueCreatedDTO;
        } catch (DAOException e) {
            throw new AcademixServiceException("Error adding venue: " + e.getMessage(), e);
        }
    }
}
