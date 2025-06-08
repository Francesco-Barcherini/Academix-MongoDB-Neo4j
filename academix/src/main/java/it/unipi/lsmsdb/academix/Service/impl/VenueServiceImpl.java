package it.unipi.lsmsdb.academix.Service.impl;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import org.bson.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.mongodb.client.MongoClient;
import com.mongodb.client.ClientSession;

import it.unipi.lsmsdb.academix.DAO.MongoDB.PaperMongoDAO;
import it.unipi.lsmsdb.academix.DAO.MongoDB.VenueMongoDAO;
import it.unipi.lsmsdb.academix.DAO.Neo4j.VenueNeo4jDAO;
import it.unipi.lsmsdb.academix.DAO.exception.DAOException;
import it.unipi.lsmsdb.academix.DTO.PaperPreviewDTO;
import it.unipi.lsmsdb.academix.DTO.VenueDTO;
import it.unipi.lsmsdb.academix.Model.MongoDB.Venue;
import it.unipi.lsmsdb.academix.Service.VenueService;
import it.unipi.lsmsdb.academix.Service.exception.AcademixServiceException;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class VenueServiceImpl implements VenueService {
    private static final Logger LOGGER = LoggerFactory.getLogger(VenueServiceImpl.class);
    private final VenueMongoDAO venueMongoDAO;
    private final VenueNeo4jDAO venueNeo4jDAO;
    private final PaperMongoDAO paperMongoDAO;
    private final MongoClient mongoClient;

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
        ClientSession session = mongoClient.startSession();
        Boolean neo4j = false;
        try {
            session.startTransaction();

            // Save the venue in MongoDB
            Venue venue = venueMongoDAO.addVenue(venueDTO);
            
            VenueDTO venueCreatedDTO = toVenueDTO(venue);
            venueNeo4jDAO.addVenue(venueCreatedDTO);
            neo4j = true;
            session.commitTransaction();

            return venueCreatedDTO;
        } catch (DAOException e) {
            // neo4j has saved the venue -> log inconsistency
            if (neo4j)
                LOGGER.error("Venue {} was added to Neo4j but not to MongoDB. Please check the data consistency.", venueDTO.getName());
            session.abortTransaction();
            throw new AcademixServiceException("Error adding venue: " + e.getMessage(), e);
        } finally {
            session.close();
        }
    }

    @Override
    public VenueDTO getVenueById(String id) throws AcademixServiceException {
        try {
            Venue venue = venueMongoDAO.getVenueById(id)
                    .orElseThrow(() -> new AcademixServiceException("Venue not found"));
            return toVenueDTO(venue);
        } catch (DAOException e) {
            throw new AcademixServiceException("Error retrieving venue: " + e.getMessage(), e);
        }
    }

    @Override
    public VenueDTO updateVenue(String id, VenueDTO venueDTO) throws AcademixServiceException {
        ClientSession session = mongoClient.startSession();
        Boolean neo4j = false;
        try {
            session.startTransaction();

            // Update the venue in MongoDB
            Venue venue = venueMongoDAO.updateVenue(id, venueDTO);
            VenueDTO venueUpdatedDTO = toVenueDTO(venue);
            paperMongoDAO.updateVenues(id, venueUpdatedDTO.getName());
            // Update the venue in Neo4j
            venueNeo4jDAO.updateVenue(venueUpdatedDTO);
            neo4j = true;
            session.commitTransaction();

            return venueUpdatedDTO;
        } catch (DAOException e) {
            if (neo4j) {
                LOGGER.error("Venue {} was updated in Neo4j but not in MongoDB. Please check the data consistency.", venueDTO.getName());
            }
            session.abortTransaction();
            throw new AcademixServiceException("Error updating venue: " + e.getMessage(), e);
        } finally {
            session.close();
        }
    }

    @Override
    public void deleteVenue(String id) throws AcademixServiceException {
        ClientSession session = mongoClient.startSession();
        Boolean neo4j = false;
        try {
            session.startTransaction();
            // Delete the venue from MongoDB
            venueMongoDAO.deleteVenue(id);
            // Remove the venue from all papers
            paperMongoDAO.removeVenues(id);
            // Delete the venue from Neo4j
            venueNeo4jDAO.deleteVenue(id);
            neo4j = true;
            session.commitTransaction();
        } catch (DAOException e) {
            if (neo4j) {
                LOGGER.error("Venue with ID {} was deleted from Neo4j but not from MongoDB. Please check the data consistency.", id);
            }
            session.abortTransaction();
            throw new AcademixServiceException("Error deleting venue: " + e.getMessage(), e);
        } finally {
            session.close();
        }
    }

    @Override
    public Collection<Map<String, Object>> venueInstitutions(String venue) throws AcademixServiceException {
        try {
            return venueNeo4jDAO.venueInstitutions(venue);
        } catch (DAOException e) {
            throw new AcademixServiceException("Error during computation: " + e.getMessage(), e);
        }
    }

    @Override
    public Document getVenueCounts(String id) throws AcademixServiceException {
        try {
            return venueNeo4jDAO.getVenueCounts(id);
        } catch (DAOException e) {
            throw new AcademixServiceException("Error retrieving venue counts: " + e.getMessage(), e);
        }
    }

    @Override
    public List<PaperPreviewDTO> getVenuePapers(String id) throws AcademixServiceException {
    try {
            return venueNeo4jDAO.getVenuePapers(id);
        } catch (DAOException e) {
            throw new AcademixServiceException("Error retrieving venue papers: " + e.getMessage(), e);
        }
    }
}
