package it.unipi.lsmsdb.academix.Service.impl;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Map;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mongodb.client.ClientSession;
import com.mongodb.client.MongoClient;

import it.unipi.lsmsdb.academix.DAO.MongoDB.AuthorMongoDAO;
import it.unipi.lsmsdb.academix.DAO.MongoDB.InstitutionMongoDAO;
import it.unipi.lsmsdb.academix.DAO.MongoDB.PaperMongoDAO;
import it.unipi.lsmsdb.academix.DAO.MongoDB.VenueMongoDAO;
import it.unipi.lsmsdb.academix.DAO.Neo4j.PaperNeo4jDAO;
import it.unipi.lsmsdb.academix.DAO.exception.DAOException;
import it.unipi.lsmsdb.academix.DTO.EmbeddedAuthorDTO;
import it.unipi.lsmsdb.academix.DTO.EmbeddedVenueDTO;
import it.unipi.lsmsdb.academix.DTO.PaperDTO;
import it.unipi.lsmsdb.academix.DTO.PaperPreviewDTO;
import it.unipi.lsmsdb.academix.Model.MongoDB.Author;
import it.unipi.lsmsdb.academix.Model.MongoDB.EmbeddedAuthor;
import it.unipi.lsmsdb.academix.Model.MongoDB.EmbeddedVenue;
import it.unipi.lsmsdb.academix.Model.MongoDB.Institution;
import it.unipi.lsmsdb.academix.Model.MongoDB.Paper;
import it.unipi.lsmsdb.academix.Model.MongoDB.Venue;
import it.unipi.lsmsdb.academix.Service.PaperService;
import it.unipi.lsmsdb.academix.Service.exception.AcademixServiceException;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class PaperServiceImpl implements PaperService {
    private static final Logger LOGGER = LoggerFactory.getLogger(PaperServiceImpl.class);
    @Autowired
    private final PaperMongoDAO paperMongoDAO;
    @Autowired
    private final PaperNeo4jDAO paperNeo4jDAO;
    @Autowired
    private final VenueMongoDAO venueMongoDAO;
    @Autowired
    private final AuthorMongoDAO authorMongoDAO;
    @Autowired
    private final InstitutionMongoDAO institutionMongoDAO;
    private final MongoClient mongoClient;

    public PaperDTO addPaper(PaperDTO paperDTO) throws AcademixServiceException {
        ClientSession session = mongoClient.startSession();
        Boolean neo4j = false;
        try {
            session.startTransaction();
            // Check redundancies
            paperDTO.setAuthors(new ArrayList<>());
            paperDTO.setNumCitations(0L);
            paperDTO.setVenue(null); // Ensure venue is null for new papers

            // Save the paper in MongoDB
            paperDTO.setId(paperMongoDAO.addPaper(paperDTO).getId());
            // Save the paper in Neo4j
            paperNeo4jDAO.addPaper(paperDTO);
            neo4j = true;
            session.commitTransaction();
            return paperDTO;
        } catch (DAOException e) {
            if (neo4j) {
                LOGGER.error("Paper {} was added to Neo4j but not to MongoDB. Please check the data consistency.", paperDTO.getTitle());
            }
            session.abortTransaction();
            throw new AcademixServiceException("Error saving paper: " + e.getMessage(), e);
        } finally {
            session.close();
        }
    }

    public int addPaperVenue(String paperId, String venueId) throws AcademixServiceException {
        ClientSession session = mongoClient.startSession();
        Boolean neo4j = false;
        try {
            session.startTransaction();
            // Check if the paper and venue exist in MongoDB
            Paper paper = paperMongoDAO.getPaperById(paperId)
                    .orElseThrow(() -> new AcademixServiceException("Paper not found"));
            Venue venue = venueMongoDAO.getVenueById(venueId)
                    .orElseThrow(() -> new AcademixServiceException("Venue not found"));

            if (paper.getVenue() != null)
                throw new AcademixServiceException("Paper already has a Venue");

            // Add the EmbeddedVenue to the paper in MongoDB
            EmbeddedVenue embeddedVenue = new EmbeddedVenue();
            embeddedVenue.setId(venue.getId());
            embeddedVenue.setName(venue.getName());

            paper.setVenue(embeddedVenue);
            paperMongoDAO.addPaper(paper);

            // Add the relationship in Neo4j
            int res = paperNeo4jDAO.addPaperVenue(paperId, venueId);
            neo4j = true;
            session.commitTransaction();
            return res;
        } catch (DAOException e) {
            if (neo4j) {
                LOGGER.error("Venue {} was added to Neo4j but not to MongoDB. Please check the data consistency.", venueId);
            }
            session.abortTransaction();
            throw new AcademixServiceException("Error adding venue to paper: " + e.getMessage(), e);
        } finally {
            session.close();
        }
    }

    public void setPaperNumCitations(String paperId) throws AcademixServiceException {
        ClientSession session = mongoClient.startSession();
        try {
            session.startTransaction();
            // retrieve the number of citations from Neo4j
            Long numCitations = paperNeo4jDAO.getNumPaperCitations(paperId);
            if (numCitations == null) {
                throw new AcademixServiceException("Paper not found in Neo4j");
            }

            // Update the number of citations in MongoDB Papers
            Paper paper = paperMongoDAO.getPaperById(paperId)
                    .orElseThrow(() -> new AcademixServiceException("Paper not found"));
            paper.setNumCitations(numCitations);
            paperMongoDAO.addPaper(paper);

            // Update the number of citations in MongoDB Authors
            authorMongoDAO.updateNumCitations(paperId, numCitations);
            session.commitTransaction();

        } catch (DAOException e) {
            session.abortTransaction();
            throw new AcademixServiceException("Error updating paper citations: " + e.getMessage(), e);
        } finally {
            session.close();
        }
    }

    public int addPaperCites(String paperId, String citedPaperId) throws AcademixServiceException {
        try {
            // Add the relationship in Neo4j
            int newRels = paperNeo4jDAO.addPaperCites(paperId, citedPaperId);
            if (newRels == 0) {
                return 0; // No relationship created
            }

            // update numCitations in MongoDB
            setPaperNumCitations(citedPaperId);

            return newRels;

        } catch (DAOException e) {
            // consistency error
            LOGGER.error("Paper {} was cited in Neo4j but not in MongoDB. Please check the data consistency.", citedPaperId);
            throw new AcademixServiceException("Error adding cited paper: " + e.getMessage(), e);
        }
    }

    public int addPaperAuthor(String paperId, String authorId, List<String> affiliations) throws AcademixServiceException {
        ClientSession session = mongoClient.startSession();
        Boolean neo4j = false;
        try {
            session.startTransaction();
            // check if the paper and author exist in MongoDB
            Paper paper = paperMongoDAO.getPaperById(paperId)
                    .orElseThrow(() -> new AcademixServiceException("Paper not found"));
            Author author = authorMongoDAO.getAuthorById(authorId)
                    .orElseThrow(() -> new AcademixServiceException("Author not found"));
            List<Institution> institutions = new ArrayList<>();

            // check if the affiliations exist in MongoDB (Institutions)
            if (affiliations != null && !affiliations.isEmpty()) {
                for (String affiliation : affiliations) {
                    Institution institution = institutionMongoDAO.getInstitutionById(affiliation)
                            .orElseThrow(() -> new AcademixServiceException("Institution not found"));

                    // Check if the institution is in current or past affiliations of the author
                    boolean isAffiliated = (author.getCurrentAffiliations() != null && 
                        author.getCurrentAffiliations().stream().anyMatch(inst -> inst.getId().equals(affiliation)))
                        || (author.getPastAffiliations() != null && 
                        author.getPastAffiliations().stream().anyMatch(inst -> inst.getId().equals(affiliation)));

                    if (!isAffiliated) {
                        throw new AcademixServiceException("Institution " + affiliation + " is not in author's current or past affiliations");
                    }

                    institutions.add(institution);
                }
            }

            // Add the EmbeddedAuthor to the paper in MongoDB if not already present
            if (paper.getAuthors() == null) {
                // Initialize the authors list if it's null, List of EmbeddedAuthor
                paper.setAuthors(List.of(new EmbeddedAuthor(author, institutions)));

            } else {
                // Check if the author is already present in the paper
                boolean authorExists = paper.getAuthors().stream()
                        .anyMatch(existingAuthor -> existingAuthor.getId().equals(authorId));

                if (authorExists) {
                    // Remove the existing author from the paper and add the new one, in the same position in the list
                    List<EmbeddedAuthor> existingAuthors = paper.getAuthors();
                    int index = existingAuthors.indexOf(existingAuthors.stream()
                            .filter(existingAuthor -> existingAuthor.getId().equals(authorId))
                            .findFirst()
                            .orElse(null));
                    existingAuthors.remove(index);
                    existingAuthors.add(index, new EmbeddedAuthor(author, institutions));
                    paper.setAuthors(existingAuthors);
                } else {
                    // Add the new author to the paper
                    List<EmbeddedAuthor> existingAuthors = paper.getAuthors();
                    existingAuthors.add(new EmbeddedAuthor(author, institutions));
                    paper.setAuthors(existingAuthors);
                }
            }

            // Save the updated paper in MongoDB
            Paper updatedPaper = paperMongoDAO.addPaper(paper);

            // Save the redundancy in AuthorMongoDAO
            authorMongoDAO.addPaperToAuthor(author, updatedPaper);

            // Add the relationship in Neo4j
            int res = paperNeo4jDAO.addPaperAuthor(paperId, authorId);
            neo4j = true;
            session.commitTransaction();
            return res;

        } catch (DAOException e) {
            if (neo4j) {
                LOGGER.error("Author {} was added to Neo4j but not to MongoDB. Please check the data consistency.", authorId);
            }
            session.abortTransaction();
            throw new AcademixServiceException("Error adding author to paper: " + e.getMessage(), e);
        } finally {
            session.close();
        }
    }

    public org.bson.Document rankInstitutions(String topic, Integer years) throws AcademixServiceException {
        try {
            return paperMongoDAO.rankInstitutions(topic, years);
        } catch (DAOException e) {
            throw new AcademixServiceException("Error ranking institutions: " + e.getMessage(), e);
        }
    }

    public org.bson.Document rankTopics(String institution, Integer years) throws AcademixServiceException {
        try {
            return paperMongoDAO.rankTopics(institution, years);
        } catch (DAOException e) {
            throw new AcademixServiceException("Error ranking topics: " + e.getMessage(), e);
        }
    }

    public org.bson.Document searchPaper(String query, String topic, String startDate, String endDate) throws AcademixServiceException {
        try {
            return paperMongoDAO.searchPaper(query, topic, startDate, endDate);
        } catch (DAOException e) {
            throw new AcademixServiceException("Error during search: " + e.getMessage(), e);
        }
    }

    private PaperDTO toPaperDTO(Paper paper) {
        PaperDTO paperDTO = new PaperDTO();
        paperDTO.setId(paper.getId());
        paperDTO.setDoi(paper.getDoi());
        paperDTO.setTitle(paper.getTitle());
        paperDTO.setAbstractText(paper.getAbstractText());
        paperDTO.setPubDate(paper.getPubDate());
        paperDTO.setNumPages(paper.getNumPages());
        paperDTO.setKeyWords(paper.getKeyWords());
        paperDTO.setTopics(paper.getTopics());
        paperDTO.setNumCitations(paper.getNumCitations());
        paperDTO.setVenue(paper.getVenue() != null ? new EmbeddedVenueDTO(paper.getVenue().getId(), paper.getVenue().getName()) : null);
        paperDTO.setLink(paper.getLink());

        paperDTO.setAuthors(paper.getAuthors() != null ? 
            paper.getAuthors().stream()
                .map(author -> new EmbeddedAuthorDTO(author))
                .toList() 
                : null);
        return paperDTO;
    }

    @Override
    public PaperDTO getPaperById(String id) throws AcademixServiceException {
        try {
            Paper paper = paperMongoDAO.getPaperById(id)
                    .orElseThrow(() -> new AcademixServiceException("Paper not found"));
            PaperDTO paperDTO = toPaperDTO(paper);
            return paperDTO;
        } catch (DAOException e) {
            throw new AcademixServiceException("Error retrieving paper: " + e.getMessage(), e);
        }
    }

    @Override
    public PaperDTO updatePaper(String id, PaperDTO paperDTO) throws AcademixServiceException {
        ClientSession session = mongoClient.startSession();
        Boolean neo4j = false;
        try {
            session.startTransaction();
            Paper paper = paperMongoDAO.updatePaper(id, paperDTO);
            PaperDTO updatedPaperDTO = toPaperDTO(paper);
            
            // Update Authors.papers
            authorMongoDAO.updatePapers(id, updatedPaperDTO);

            // Update the paper in Neo4j
            paperNeo4jDAO.updatePaper(updatedPaperDTO);
            neo4j = true;
            session.commitTransaction();
            
            return updatedPaperDTO;
        } catch (DAOException e) {
            if (neo4j) {
                LOGGER.error("Paper {} was updated in Neo4j but not in MongoDB. Please check the data consistency.", paperDTO.getTitle());
            }
            session.abortTransaction();
            throw new AcademixServiceException("Error updating paper: " + e.getMessage(), e);
        }
    }

    @Override
    public void deletePaper(String id) throws AcademixServiceException {
        ClientSession session = mongoClient.startSession();
        Boolean neo4j = false;
        try {
            session.startTransaction();
            // Delete the paper from MongoDB
            paperMongoDAO.deletePaper(id);
            // Remove the paper from all authors
            authorMongoDAO.removePapers(id);
            // Delete the paper from Neo4j
            paperNeo4jDAO.deletePaper(id);
            neo4j = true;
            session.commitTransaction();
        } catch (DAOException e) {
            if (neo4j) {
                LOGGER.error("Paper with ID {} was deleted in Neo4j but not in MongoDB. Please check the data consistency.", id);
            }
            session.abortTransaction();
            throw new AcademixServiceException("Error deleting paper: " + e.getMessage(), e);
        } finally {
            session.close();
        }
    }

    @Override
    public void deletePaperVenue(String paperId, String venueId) throws AcademixServiceException {
        ClientSession session = mongoClient.startSession();
        Boolean neo4j = false;
        try {
            session.startTransaction();
            // Check if the paper exists in MongoDB
            Paper paper = paperMongoDAO.getPaperById(paperId)
                    .orElseThrow(() -> new AcademixServiceException("Paper not found"));

            // Remove the EmbeddedVenue from the paper
            if (paper.getVenue() != null && paper.getVenue().getId().equals(venueId)) {
                paper.setVenue(null);
                paperMongoDAO.addPaper(paper); // Update the paper in MongoDB
            }

            // Remove the relationship in Neo4j
            paperNeo4jDAO.deletePaperVenue(paperId, venueId);
            neo4j = true;
            session.commitTransaction();

        } catch (DAOException e) {
            if (neo4j) {
                LOGGER.error("Venue {} was deleted from Neo4j but not from MongoDB. Please check the data consistency.", venueId);
            }
            session.abortTransaction();
            throw new AcademixServiceException("Error deleting venue from paper: " + e.getMessage(), e);
        } finally {
            session.close();
        }
    }

    @Override
    public List<PaperPreviewDTO> getPaperCitations(String id) throws AcademixServiceException {
    try {
            // Retrieve the citations from Neo4j
            List<PaperPreviewDTO> citations = paperNeo4jDAO.getPaperCitations(id);
            if (citations == null || citations.isEmpty()) {
                return new ArrayList<>(); // Return an empty list if no citations found
            }
            return citations;
        } catch (DAOException e) {
            throw new AcademixServiceException("Error retrieving paper citations: " + e.getMessage(), e);
        }
    }

    @Override
    public void deletePaperCites(String paperId, String citedPaperId) throws AcademixServiceException {
        // delete the relationship in Neo4j
        // update Paper.numCitations in MongoDB
        // update Author.papers.numCitations in MongoDB
        try {
            // Delete the relationship in Neo4j
            paperNeo4jDAO.deletePaperCites(paperId, citedPaperId);
            // Update the number of citations in MongoDB
            setPaperNumCitations(citedPaperId);
        } catch (DAOException e) {
            LOGGER.error("Cited paper {} was deleted in Neo4j but not in MongoDB. Please check the data consistency.", citedPaperId);
            throw new AcademixServiceException("Error deleting cited paper: " + e.getMessage(), e);
        }
    }

    @Override
    public List<EmbeddedAuthorDTO> getPaperAuthors(String id) throws AcademixServiceException {
    try {
            // Retrieve the authors from Neo4j
            List<EmbeddedAuthorDTO> authors = paperNeo4jDAO.getPaperAuthors(id);
            if (authors == null || authors.isEmpty()) {
                return new ArrayList<>(); // Return an empty list if no authors found
            }
            return authors;
        } catch (DAOException e) {
            throw new AcademixServiceException("Error retrieving paper authors: " + e.getMessage(), e);
        }
    }

    @Override
    public void deletePaperAuthor(String paperId, String authorId) throws AcademixServiceException {
        // delete the relationship in Neo4j
        // update Paper.authors in MongoDB (pull)
        // update Author.papers in MongoDB (pull)
        ClientSession session = mongoClient.startSession();
        Boolean neo4j = false;
        try {
            session.startTransaction();

            // Update the paper in MongoDB
            Paper paper = paperMongoDAO.getPaperById(paperId)
                    .orElseThrow(() -> new AcademixServiceException("Paper not found"));
            paper.setAuthors(paper.getAuthors().stream()
                    .filter(author -> !author.getId().equals(authorId))
                    .toList());
            paperMongoDAO.addPaper(paper);

            // Update the author in MongoDB
            Author author = authorMongoDAO.getAuthorById(authorId)
                    .orElseThrow(() -> new AcademixServiceException("Author not found"));
            author.setPapers(author.getPapers().stream()
                    .filter(p -> !p.getId().equals(paperId))
                    .toList());
            authorMongoDAO.addAuthor(author);

            // Delete the relationship in Neo4j
            paperNeo4jDAO.deletePaperAuthor(paperId, authorId);
            neo4j = true;
            session.commitTransaction();

        } catch (DAOException e) {
            if (neo4j) {
                LOGGER.error("Author {} was deleted from Neo4j but not from MongoDB. Please check the data consistency.", authorId);
            }
            session.abortTransaction();
            throw new AcademixServiceException("Error deleting author from paper: " + e.getMessage(), e);
        } finally {
            session.close();
        }
    }

    public Collection<Map<String, Object>> suggestPaper(String paper) throws AcademixServiceException {
        try {
            return paperNeo4jDAO.suggestPaper(paper);
        } catch (DAOException e) {
            throw new AcademixServiceException("Error during computation: " + e.getMessage(), e);
        }
    }

    public Collection<Map<String, Object>> suggestPaperPersonalized(String paper, String user) throws AcademixServiceException {
        try {
            return paperNeo4jDAO.suggestPaperPersonalized(paper, user);
        } catch (DAOException e) {
            throw new AcademixServiceException("Error during computation: " + e.getMessage(), e);
        }
    }

    public Collection<Map<String, Object>> news(String user, String since) throws AcademixServiceException {
        try {
            return paperNeo4jDAO.news(user, since);
        } catch (DAOException e) {
            throw new AcademixServiceException("Error during computation: " + e.getMessage(), e);
        }
    }

    @Override
    public Map<String, Long> getTotalCounts() throws AcademixServiceException {
        try {
            return paperMongoDAO.getTotalCounts();
        } catch (DAOException e) {
            throw new AcademixServiceException("Error retrieving total counts: " + e.getMessage(), e);
        }
    }
}
