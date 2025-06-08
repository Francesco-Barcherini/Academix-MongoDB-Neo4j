package it.unipi.lsmsdb.academix.Service.impl;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mongodb.client.ClientSession;
import com.mongodb.client.MongoClient;

import it.unipi.lsmsdb.academix.DAO.MongoDB.AuthorMongoDAO;
import it.unipi.lsmsdb.academix.DAO.MongoDB.InstitutionMongoDAO;
import it.unipi.lsmsdb.academix.DAO.MongoDB.PaperMongoDAO;
import it.unipi.lsmsdb.academix.DAO.MongoDB.UserMongoDAO;
import it.unipi.lsmsdb.academix.DAO.Neo4j.AuthorNeo4jDAO;
import it.unipi.lsmsdb.academix.DAO.exception.DAOException;
import it.unipi.lsmsdb.academix.DTO.AuthorDTO;
import it.unipi.lsmsdb.academix.DTO.EmbeddedInstitutionDTO;
import it.unipi.lsmsdb.academix.Model.MongoDB.Author;
import it.unipi.lsmsdb.academix.Model.MongoDB.EmbeddedInstitution;
import it.unipi.lsmsdb.academix.Model.MongoDB.Institution;
import it.unipi.lsmsdb.academix.Service.AuthorService;
import it.unipi.lsmsdb.academix.Service.exception.AcademixServiceException;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class AuthorServiceImpl implements AuthorService {
    private static final Logger LOGGER = LoggerFactory.getLogger(AuthorServiceImpl.class);
    @Autowired
    private final AuthorMongoDAO authorMongoDAO;
    @Autowired
    private final AuthorNeo4jDAO authorNeo4jDAO;
    @Autowired
    private final InstitutionMongoDAO institutionMongoDAO;
    @Autowired
    private final PaperMongoDAO paperMongoDAO;
    @Autowired
    private final UserMongoDAO userMongoDAO;
    private final MongoClient mongoClient;

    public AuthorDTO addAuthor(AuthorDTO authorDTO) throws AcademixServiceException {
        ClientSession session = mongoClient.startSession();
        Boolean neo4j = false;
        try {
            session.startTransaction();
            authorDTO.setCurrentAffiliations(new ArrayList<>());
            authorDTO.setPastAffiliations(new ArrayList<>());
            authorDTO.setPapers(new ArrayList<>());
            // Save the author in MongoDB
            authorDTO.setId(authorMongoDAO.addAuthor(authorDTO).getId());
            // Save the author in Neo4j
            authorNeo4jDAO.addAuthor(authorDTO);
            neo4j = true;
            session.commitTransaction();

            return authorDTO;
        } catch (DAOException e) {
            if (neo4j) {
                LOGGER.error("Author {} was added to Neo4j but not to MongoDB. Please check the data consistency.", authorDTO.getName());
            }
            session.abortTransaction();
            throw new AcademixServiceException("Error saving author: " + e.getMessage(), e);
        } finally {
            session.close();
        }
    }


    public AuthorDTO getAuthorById(String id) throws AcademixServiceException {
        try {
            Author author = authorMongoDAO.getAuthorById(id)
                    .orElseThrow(() -> new AcademixServiceException("Author not found"));
            AuthorDTO authorDTO = toAuthorDTO(author);
            return authorDTO;
        } catch (DAOException e) {
            throw new AcademixServiceException("Error retrieving author: " + e.getMessage(), e);
        }
    }

    private AuthorDTO toAuthorDTO(Author author) {
        // Id, orcid, name, biography
        AuthorDTO authorDTO = new AuthorDTO();
        authorDTO.setId(author.getId());
        authorDTO.setOrcid(author.getOrcid());
        authorDTO.setName(author.getName());
        authorDTO.setBiography(author.getBiography());
        return authorDTO;
    }

    public int addAuthorAffiliation(String authorId, String institutionId, Boolean isCurrent) throws AcademixServiceException {
        ClientSession session = mongoClient.startSession();
        Boolean neo4j = false;
        try {
            session.startTransaction();
            // Check if author and Institution exist in MongoDB
            Author author = authorMongoDAO.getAuthorById(authorId)
                    .orElseThrow(() -> new AcademixServiceException("Author not found"));
            Institution institution = institutionMongoDAO.getInstitutionById(institutionId)
                    .orElseThrow(() -> new AcademixServiceException("Institution not found"));

            EmbeddedInstitution embeddedInstitution = new EmbeddedInstitution(institution.getId(), institution.getName());

            if (author.getCurrentAffiliations() == null) {
                author.setCurrentAffiliations(new ArrayList<>());
            }

            if (author.getPastAffiliations() == null) {
                author.setPastAffiliations(new ArrayList<>());
            }

            if (isCurrent) {
                if (author.getCurrentAffiliations().stream()
                        .anyMatch(affiliation -> affiliation.getId().equals(institutionId))) {
                    // Set the name of the current affiliation
                    author.getCurrentAffiliations().stream()
                            .filter(affiliation -> affiliation.getId().equals(institutionId))
                            .forEach(affiliation -> affiliation.setName(institution.getName()));
                } else if (author.getPastAffiliations().stream()
                        .anyMatch(affiliation -> affiliation.getId().equals(institutionId))) {
                    // Move the affiliation from past to current
                    author.getPastAffiliations().stream()
                            .filter(affiliation -> affiliation.getId().equals(institutionId))
                            .forEach(affiliation -> {
                                affiliation.setName(institution.getName());
                                author.getCurrentAffiliations().add(affiliation);
                            });
                    author.getPastAffiliations().removeIf(affiliation -> affiliation.getId().equals(institutionId));
                } else {
                    author.getCurrentAffiliations().add(embeddedInstitution);
                }

            } else {
                if (author.getCurrentAffiliations().stream()
                        .anyMatch(affiliation -> affiliation.getId().equals(institutionId))) {
                    // Move the affiliation from current to past
                    author.getCurrentAffiliations().stream()
                            .filter(affiliation -> affiliation.getId().equals(institutionId))
                            .forEach(affiliation -> {
                                affiliation.setName(institution.getName());
                                author.getPastAffiliations().add(affiliation);
                            });
                    author.getCurrentAffiliations().removeIf(affiliation -> affiliation.getId().equals(institutionId));
                } else if (author.getPastAffiliations().stream()
                        .anyMatch(affiliation -> affiliation.getId().equals(institutionId))) {
                    // Set the name of the past affiliation
                    author.getPastAffiliations().stream()
                            .filter(affiliation -> affiliation.getId().equals(institutionId))
                            .forEach(affiliation -> affiliation.setName(institution.getName()));
                } else {
                    // Add the new past affiliation
                    author.getPastAffiliations().add(embeddedInstitution);
                }
            }
            
            // Save the updated author in MongoDB
            authorMongoDAO.addAuthor(author);

            int res = authorNeo4jDAO.addAuthorAffiliation(authorId, institutionId, isCurrent);
            neo4j = true;
            session.commitTransaction();
            return res;

        } catch (DAOException e) {
            if (neo4j) {
                LOGGER.error("Author affiliation for author {} and institution {} was added to Neo4j but not to MongoDB. Please check the data consistency.", authorId, institutionId);
            }
            session.abortTransaction();
            throw new AcademixServiceException("Error adding author affiliation: " + e.getMessage(), e);
        } finally {
            session.close();
        }
    }

    public org.bson.Document authorWitIndexes(String id, Integer years) throws AcademixServiceException {
        try {
            return authorMongoDAO.authorWitIndexes(id, years);
        } catch (DAOException e) {
            throw new AcademixServiceException("Error during author retrieval: " + e.getMessage(), e);
        }
    }

    public org.bson.Document searchAuthor(String query) throws AcademixServiceException {
        try {
            return authorMongoDAO.searchAuthor(query);
        } catch (DAOException e) {
            throw new AcademixServiceException("Error during author search: " + e.getMessage(), e);
        }
    }


    @Override
    public AuthorDTO updateAuthor(String id, AuthorDTO authorDTO) throws AcademixServiceException {
        ClientSession session = mongoClient.startSession();
        Boolean neo4j = false;
        try {
            session.startTransaction();
            Author author = authorMongoDAO.updateAuthor(id, authorDTO);
            AuthorDTO updatedAuthorDTO = toAuthorDTO(author);
            
            paperMongoDAO.updateAuthors(id, updatedAuthorDTO);

            // Update the author in Neo4j
            authorNeo4jDAO.updateAuthor(id, updatedAuthorDTO);
            neo4j = true;
            session.commitTransaction();

            return updatedAuthorDTO;
        } catch (DAOException e) {
            if (neo4j) {
                LOGGER.error("Author {} was updated in Neo4j but not in MongoDB. Please check the data consistency.", authorDTO.getName());
            }
            session.abortTransaction();
            throw new AcademixServiceException("Error updating author: " + e.getMessage(), e);
        } finally {
            session.close();
        }
    }


    @Override
    public void deleteAuthor(String id) throws AcademixServiceException {
        ClientSession session = mongoClient.startSession();
        Boolean neo4j = false;
        try {
            session.startTransaction();
            // Delete the author from MongoDB
            authorMongoDAO.deleteAuthor(id);
            // Delete the author's papers from MongoDB
            paperMongoDAO.removeAuthors(id);
            // Set User.authorId to null in MongoDB
            userMongoDAO.removeAuthorIdFromUsers(id);
            // Delete the author from Neo4j
            authorNeo4jDAO.deleteAuthor(id);
            neo4j = true;
            session.commitTransaction();
        } catch (DAOException e) {
            if (neo4j) {
                LOGGER.error("Author with ID {} was deleted in Neo4j but not in MongoDB. Please check the data consistency.", id);
            }
            session.abortTransaction();
            throw new AcademixServiceException("Error deleting author: " + e.getMessage(), e);
        } finally {
            session.close();
        }
    }


    @Override
    public List<EmbeddedInstitutionDTO> getAuthorAffiliations(String id) throws AcademixServiceException {
        try {
            List<EmbeddedInstitutionDTO> institutions = authorNeo4jDAO.getAuthorAffiliations(id);
            if (institutions.isEmpty()) {
                throw new AcademixServiceException("No affiliations found for author with id: " + id);
            }
            return institutions;
        } catch (DAOException e) {
            throw new AcademixServiceException("Error retrieving author affiliations: " + e.getMessage(), e);
        }
    }


    @Override
    public void updateAuthorAffiliation(String authorId, String institutionId, Boolean isCurrent)
            throws AcademixServiceException {
        // move the affiliation from current to past or vice versa
        // update the :AFFILIATED_TO.isCurrent property in Neo4j

        ClientSession session = mongoClient.startSession();
        Boolean neo4j = false;
        try {
            session.startTransaction();
            authorMongoDAO.updateAuthorAffiliation(authorId, institutionId, isCurrent);
            authorNeo4jDAO.updateAuthorAffiliation(authorId, institutionId, isCurrent);
            neo4j = true;
            session.commitTransaction();
        } catch (DAOException e) {
            if (neo4j) {
                LOGGER.error("Author affiliation for author {} and institution {} was updated in Neo4j but not in MongoDB. Please check the data consistency.", authorId, institutionId);
            }
            session.abortTransaction();
            throw new AcademixServiceException("Error updating author affiliation: " + e.getMessage(), e);
        } finally {
            session.close();
        }
    }


    @Override
    public void deleteAuthorAffiliation(String authorId, String institutionId) throws AcademixServiceException {
        ClientSession session = mongoClient.startSession();
        Boolean neo4j = false;
        try {
            session.startTransaction();
            // Delete the affiliation from MongoDB
            authorMongoDAO.deleteAuthorAffiliation(authorId, institutionId);
            // Delete Papers.authors.affiliations
            paperMongoDAO.removeAuthorAffiliation(authorId, institutionId);
            // Delete the affiliation from Neo4j
            authorNeo4jDAO.deleteAuthorAffiliation(authorId, institutionId);
            neo4j = true;
            session.commitTransaction();
        } catch (DAOException e) {
            if (neo4j) {
                LOGGER.error("Author affiliation for author {} and institution {} was deleted in Neo4j but not in MongoDB. Please check the data consistency.", authorId, institutionId);
            }
            session.abortTransaction();
            throw new AcademixServiceException("Error deleting author affiliation: " + e.getMessage(), e);
        } finally {
            session.close();
        }
    }

    @Override
    public Collection<Map<String, Object>> distance(String start, String end) throws AcademixServiceException {
        try {
            return authorNeo4jDAO.distance(start, end);
        } catch (DAOException e) {
            throw new AcademixServiceException("Error during computation: " + e.getMessage(), e);
        }
    }

    @Override
    public Collection<Map<String, Object>> authorCollaborators(String author) throws AcademixServiceException {
        try {
            return authorNeo4jDAO.authorCollaborators(author);
        } catch (DAOException e) {
            throw new AcademixServiceException("Error during computation: " + e.getMessage(), e);
        }
    }

    @Override
    public Collection<Map<String, Object>> suggestAuthor(String author) throws AcademixServiceException {
        try {
            return authorNeo4jDAO.suggestAuthor(author);
        } catch (DAOException e) {
            throw new AcademixServiceException("Error during computation: " + e.getMessage(), e);
        }
    }

    @Override
    public Collection<Map<String, Object>> suggestAuthorPersonalized(String author, String userId) throws AcademixServiceException {
        try {
            return authorNeo4jDAO.suggestAuthorPersonalized(author, userId);
        } catch (DAOException e) {
            throw new AcademixServiceException("Error during computation: " + e.getMessage(), e);
        }
    }
}
