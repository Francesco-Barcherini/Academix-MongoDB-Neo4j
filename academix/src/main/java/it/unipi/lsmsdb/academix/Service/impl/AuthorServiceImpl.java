package it.unipi.lsmsdb.academix.Service.impl;

import java.util.ArrayList;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import it.unipi.lsmsdb.academix.DAO.MongoDB.AuthorMongoDAO;
import it.unipi.lsmsdb.academix.DAO.MongoDB.InstitutionMongoDAO;
import it.unipi.lsmsdb.academix.DAO.MongoDB.PaperMongoDAO;
import it.unipi.lsmsdb.academix.DAO.MongoDB.VenueMongoDAO;
import it.unipi.lsmsdb.academix.DAO.Neo4j.AuthorNeo4jDAO;
import it.unipi.lsmsdb.academix.DAO.exception.DAOException;
import it.unipi.lsmsdb.academix.DTO.AuthorDTO;
import it.unipi.lsmsdb.academix.Model.MongoDB.Author;
import it.unipi.lsmsdb.academix.Model.MongoDB.EmbeddedInstitution;
import it.unipi.lsmsdb.academix.Model.MongoDB.Institution;
import it.unipi.lsmsdb.academix.Service.AuthorService;
import it.unipi.lsmsdb.academix.Service.exception.AcademixServiceException;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class AuthorServiceImpl implements AuthorService {
    @Autowired
    private final AuthorMongoDAO authorMongoDAO;
    @Autowired
    private final AuthorNeo4jDAO authorNeo4jDAO;
    @Autowired
    private final InstitutionMongoDAO institutionMongoDAO;
    @Autowired
    private final PaperMongoDAO paperMongoDAO;
    @Autowired
    private final VenueMongoDAO venueMongoDAO;

    public AuthorDTO addAuthor(AuthorDTO authorDTO) throws AcademixServiceException {
        try {
            // Save the author in MongoDB
            authorDTO.setId(authorMongoDAO.addAuthor(authorDTO).getId());
            // Save the author in Neo4j
            authorNeo4jDAO.addAuthor(authorDTO);

            return authorDTO;
        } catch (DAOException e) {
            throw new AcademixServiceException("Error saving author: " + e.getMessage(), e);
        }
    }

    // TODO
    public AuthorDTO getAuthorById(String id) throws AcademixServiceException {
        // try {
        //     return authorMongoDAO.getAuthorById(id)
        //             .orElseThrow(() -> new AcademixServiceException("Author not found"));
        // } catch (DAOException e) {
        //     throw new AcademixServiceException("Error retrieving author: " + e.getMessage(), e);
        // }
        return new AuthorDTO();
    }

    public int addAuthorAffiliation(String authorId, String institutionId, Boolean isCurrent) throws AcademixServiceException {
        try {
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

            return authorNeo4jDAO.addAuthorAffiliation(authorId, institutionId, isCurrent);

        } catch (DAOException e) {
            throw new AcademixServiceException("Error adding author affiliation: " + e.getMessage(), e);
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
    
}
