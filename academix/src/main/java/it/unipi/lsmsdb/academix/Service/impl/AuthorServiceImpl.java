package it.unipi.lsmsdb.academix.Service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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

    public AuthorDTO addAuthor(AuthorDTO authorDTO) throws AcademixServiceException {
        try {
            authorDTO.setCurrentAffiliations(new ArrayList<>());
            authorDTO.setPastAffiliations(new ArrayList<>());
            authorDTO.setPapers(new ArrayList<>());
            // Save the author in MongoDB
            authorDTO.setId(authorMongoDAO.addAuthor(authorDTO).getId());
            // Save the author in Neo4j
            authorNeo4jDAO.addAuthor(authorDTO);

            return authorDTO;
        } catch (DAOException e) {
            throw new AcademixServiceException("Error saving author: " + e.getMessage(), e);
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


    @Override
    public AuthorDTO updateAuthor(String id, AuthorDTO authorDTO) throws AcademixServiceException {
        try {
            Author author = authorMongoDAO.updateAuthor(id, authorDTO);
            AuthorDTO updatedAuthorDTO = toAuthorDTO(author);
            // Update the author in Neo4j
            authorNeo4jDAO.updateAuthor(id, updatedAuthorDTO);
            
            paperMongoDAO.updateAuthors(id, updatedAuthorDTO);

            return updatedAuthorDTO;
        } catch (DAOException e) {
            throw new AcademixServiceException("Error updating author: " + e.getMessage(), e);
        }
    }


    @Override
    public void deleteAuthor(String id) throws AcademixServiceException {
        try {
            // Delete the author from MongoDB
            authorMongoDAO.deleteAuthor(id);
            // Delete the author from Neo4j
            authorNeo4jDAO.deleteAuthor(id);
            // Delete the author's papers from MongoDB
            paperMongoDAO.removeAuthors(id);
            // Set User.authorId to null in MongoDB
            userMongoDAO.removeAuthorIdFromUsers(id);
        } catch (DAOException e) {
            throw new AcademixServiceException("Error deleting author: " + e.getMessage(), e);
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
        try {
            authorMongoDAO.updateAuthorAffiliation(authorId, institutionId, isCurrent);
            authorNeo4jDAO.updateAuthorAffiliation(authorId, institutionId, isCurrent);
        } catch (DAOException e) {
            throw new AcademixServiceException("Error updating author affiliation: " + e.getMessage(), e);
        }
    }


    @Override
    public void deleteAuthorAffiliation(String authorId, String institutionId) throws AcademixServiceException {
        try {
            // Delete the affiliation from MongoDB
            authorMongoDAO.deleteAuthorAffiliation(authorId, institutionId);
            // Delete the affiliation from Neo4j
            authorNeo4jDAO.deleteAuthorAffiliation(authorId, institutionId);
            // Delete Papers.authors.affiliations
            paperMongoDAO.removeAuthorAffiliation(authorId, institutionId);

        } catch (DAOException e) {
            throw new AcademixServiceException("Error deleting author affiliation: " + e.getMessage(), e);
        }
    }
}
