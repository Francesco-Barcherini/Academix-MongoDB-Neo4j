package it.unipi.lsmsdb.academix.Service.impl;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import org.bson.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.mongodb.client.ClientSession;
import com.mongodb.client.MongoClient;

import it.unipi.lsmsdb.academix.DAO.MongoDB.AuthorMongoDAO;
import it.unipi.lsmsdb.academix.DAO.MongoDB.InstitutionMongoDAO;
import it.unipi.lsmsdb.academix.DAO.MongoDB.PaperMongoDAO;
import it.unipi.lsmsdb.academix.DAO.Neo4j.InsititutionNeo4jDAO;
import it.unipi.lsmsdb.academix.DAO.exception.DAOException;
import it.unipi.lsmsdb.academix.DTO.EmbeddedAuthorDTO;
import it.unipi.lsmsdb.academix.DTO.InstitutionDTO;
import it.unipi.lsmsdb.academix.Model.MongoDB.Institution;
import it.unipi.lsmsdb.academix.Service.InstitutionService;
import it.unipi.lsmsdb.academix.Service.exception.AcademixServiceException;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class InstitutionServiceImpl implements InstitutionService {
    private static final Logger LOGGER = LoggerFactory.getLogger(InstitutionServiceImpl.class);
    private final InstitutionMongoDAO institutionMongoDAO;
    private final InsititutionNeo4jDAO institutionNeo4jDAO;
    
    private final PaperMongoDAO paperMongoDAO;
    private final AuthorMongoDAO authorMongoDAO;
    private final MongoClient mongoClient;

    private InstitutionDTO toInstitutionDTO(Institution institution) {
        InstitutionDTO institutionDTO = new InstitutionDTO();
        institutionDTO.setId(institution.getId());
        institutionDTO.setName(institution.getName());
        institutionDTO.setDescription(institution.getDescription());
        return institutionDTO;
    }

    @Override
    public InstitutionDTO addInstitution(InstitutionDTO institutionDTO) throws AcademixServiceException {
        ClientSession session = mongoClient.startSession();
        Boolean neo4j = false;
        try {
            session.startTransaction();
            Institution institution = institutionMongoDAO.addInstitution(institutionDTO);
            
            InstitutionDTO institutionCreatedDTO = toInstitutionDTO(institution);
            institutionNeo4jDAO.addInstitution(institutionCreatedDTO);
            neo4j = true;
            session.commitTransaction();
            return institutionCreatedDTO;
        } catch (DAOException e) {
            if (neo4j) {
                LOGGER.error("Institution {} was added to Neo4j but not to MongoDB. Please check the data consistency.", institutionDTO.getName());
            }
            session.abortTransaction();
            throw new AcademixServiceException("Error adding institution: " + e.getMessage(), e);
        } finally {
            session.close();
        }
    }

    @Override
    public InstitutionDTO getInstitutionById(String id) throws AcademixServiceException {
        try {
            Institution institution = institutionMongoDAO.getInstitutionById(id)
                    .orElseThrow(() -> new AcademixServiceException("Institution not found"));
            return toInstitutionDTO(institution);
        } catch (DAOException e) {
            throw new AcademixServiceException("Error retrieving institution: " + e.getMessage(), e);
        }
    }

    @Override
    public InstitutionDTO updateInstitution(String id, InstitutionDTO institutionDTO) throws AcademixServiceException {
        ClientSession session = mongoClient.startSession();
        Boolean neo4j = false;
        try {
            session.startTransaction();
            Institution institution = institutionMongoDAO.updateInstitution(id, institutionDTO);
            InstitutionDTO institutionUpdatedDTO = toInstitutionDTO(institution);
            
            // Update Papers.authors.affiliations in MongoDB
            paperMongoDAO.updateAuthorsAffiliations(id, institutionDTO.getName());

            // Update Authors.affiliations in MongoDB
            authorMongoDAO.updateAffiliations(id, institutionDTO.getName());

            institutionNeo4jDAO.updateInstitution(institutionUpdatedDTO);
            neo4j = true;
            session.commitTransaction();

            return institutionUpdatedDTO;
        } catch (DAOException e) {
            if (neo4j) {
                LOGGER.error("Institution {} was updated in Neo4j but not in MongoDB. Please check the data consistency.", institutionDTO.getName());
            }
            session.abortTransaction();
            throw new AcademixServiceException("Error updating institution: " + e.getMessage(), e);
        } finally {
            session.close();
        }
    }

    @Override
    public void deleteInstitution(String id) throws AcademixServiceException {
        ClientSession session = mongoClient.startSession();
        Boolean neo4j = false;
        try {
            session.startTransaction();
            institutionMongoDAO.deleteInstitution(id);

            // Remove institution from Papers.authors.affiliations in MongoDB
            paperMongoDAO.removeAuthorsAffiliations(id);

            // Remove institution from Authors.affiliations in MongoDB
            authorMongoDAO.removeAffiliations(id);


            institutionNeo4jDAO.deleteInstitution(id);
            neo4j = true;
            session.commitTransaction();


        } catch (DAOException e) {
            if (neo4j) {
                LOGGER.error("Institution {} was deleted in Neo4j but not in MongoDB. Please check the data consistency.", id);
            }
            session.abortTransaction();
            throw new AcademixServiceException("Error deleting institution: " + e.getMessage(), e);
        } finally {
            session.close();
        }
    }

    @Override
    public Collection<Map<String, Object>> institutionCollaborations(String institution) throws AcademixServiceException {
        try {
            return institutionNeo4jDAO.institutionCollaborations(institution);
        } catch (DAOException e) {
            throw new AcademixServiceException("Error during computation: " + e.getMessage(), e);
        }
    }

    @Override
    public Collection<Map<String, Object>> institutionVenues(String institution) throws AcademixServiceException {
        try {
            return institutionNeo4jDAO.institutionVenues(institution);
        } catch (DAOException e) {
            throw new AcademixServiceException("Error during computation: " + e.getMessage(), e);
        }
    }

    @Override
    public Document getInstitutionCounts(String id) {
        try {
            return institutionNeo4jDAO.getInstitutionCounts(id);
        } catch (DAOException e) {
            LOGGER.error("Error retrieving institution counts: {}", e.getMessage());
            return new Document();
        }
    }

    @Override
    public List<EmbeddedAuthorDTO> getInstitutionAuthors(String id) throws AcademixServiceException {
        try {
            return institutionNeo4jDAO.getInstitutionAuthors(id);
        } catch (DAOException e) {
            throw new AcademixServiceException("Error retrieving institution authors: " + e.getMessage(), e);
        }
    }
}
