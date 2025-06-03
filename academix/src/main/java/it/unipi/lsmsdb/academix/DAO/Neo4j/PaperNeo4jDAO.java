package it.unipi.lsmsdb.academix.DAO.Neo4j;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.stereotype.Repository;

import it.unipi.lsmsdb.academix.DAO.exception.DAOException;
import it.unipi.lsmsdb.academix.DTO.PaperDTO;
import it.unipi.lsmsdb.academix.Model.Neo4j.Paper;
import it.unipi.lsmsdb.academix.Repository.Neo4j.PaperNeo4jRepository;
import lombok.AllArgsConstructor;

@Repository
@AllArgsConstructor
public class PaperNeo4jDAO {
    // Neo4j repository for Paper
    private final PaperNeo4jRepository repo;
    private final Neo4jClient neo4jClient;


    // Add a new paper to the Neo4j database
    public Paper addPaper(PaperDTO paperDTO) throws DAOException {
        Paper paper = new Paper();
        paper.setId(paperDTO.getId());
        paper.setDoi(paperDTO.getDoi());
        paper.setTitle(paperDTO.getTitle());
        paper.setPubDate(paperDTO.getPubDate());

        try {
            return repo.save(paper);
        } catch (Exception e) {
            e.printStackTrace();
            throw new DAOException("Error saving Neo4j paper: " + e.getMessage(), e);
        }
    }

    public int addPaperVenue(String paperId, String venueId) throws DAOException {
        // Create a Cypher query to create the relationship
        String cypherQuery = "MATCH (p:Paper {id: $paperId}) " +
        "MATCH (v:Venue {id: $venueId}) " +
        "MERGE (p)<-[:PUBLISHED]-(v)";
        try {
            // Execute the query
            return neo4jClient.query(cypherQuery)
            .bind(paperId).to("paperId")
            .bind(venueId).to("venueId")
            .run()
            .counters()
            .relationshipsCreated();
            
        } catch (Exception e) {
            e.printStackTrace();
            throw new DAOException("Error adding paper-venue relationship: " + e.getMessage(), e);
        }        
    }

    public int addPaperCites(String paperId, String citedPaperId) throws DAOException {
        // Create a Cypher query to create the relationship
        String cypherQuery = "MATCH (p:Paper {id: $paperId}) " +
        "MATCH (c:Paper {id: $citedPaperId}) " +
        "MERGE (p)-[:CITES]->(c)";
        try {
            // Execute the query
            return neo4jClient.query(cypherQuery)
            .bind(paperId).to("paperId")
            .bind(citedPaperId).to("citedPaperId")
            .run()
            .counters()
            .relationshipsCreated();
            
        } catch (Exception e) {
            e.printStackTrace();
            throw new DAOException("Error adding paper-cited relationship: " + e.getMessage(), e);
        }
    }

    public int addPaperAuthor(String paperId, String authorId) throws DAOException {
        // Create a Cypher query to create the relationship
        String cypherQuery = "MATCH (p:Paper {id: $paperId}) " +
        "MATCH (a:Author {id: $authorId}) " +
        "MERGE (a)-[:WROTE]->(p)";
        try {
            // Execute the query
            return neo4jClient.query(cypherQuery)
            .bind(paperId).to("paperId")
            .bind(authorId).to("authorId")
            .run()
            .counters()
            .relationshipsCreated();
            
        } catch (Exception e) {
            e.printStackTrace();
            throw new DAOException("Error adding paper-author relationship: " + e.getMessage(), e);
        }
    }

    public Long getPaperCitations(String paperId) throws DAOException {
        String cypherQuery = "MATCH (p:Paper {id: $paperId})<-[r:CITES]-(c:Paper) " +
                "RETURN COUNT(r) AS numCitations";

        try {
            return neo4jClient.query(cypherQuery)
                    .bind(paperId).to("paperId")
                    .fetch()
                    .one()
                    .map(row -> (Long) row.get("numCitations"))
                    .orElse(0L);

        } catch (Exception e) {
            e.printStackTrace();
            throw new DAOException("Error retrieving paper citations: " + e.getMessage(), e);
        }
    }

    public Map<String, Long> getPapersCitations() throws DAOException {
        String cypherQuery = "MATCH (p:Paper)<-[r:CITES]-(c:Paper) " +
                "RETURN p.id AS _id, COUNT(r) AS numCitations";

        try {
            return neo4jClient.query(cypherQuery)
                    .fetch()
                    .all()
                    .stream()
                    .collect(Collectors.toMap(
                            row -> (String) row.get("_id"),
                            row -> (Long) row.get("numCitations")
                    ));
        } catch (Exception e) {
            e.printStackTrace();
            throw new DAOException("Error retrieving papers citations: " + e.getMessage(), e);
        }
        
    }

    public List<Map<String,String>> getPapersAuthors() throws DAOException {
        String cypherQuery = "MATCH (p:Paper)<-[r:WROTE]-(a:Author) " +
                "RETURN p.id AS paperId, a.id AS authorId";

        try {
            return neo4jClient.query(cypherQuery)
                    .fetch()
                    .all()
                    .stream()
                    .map(row -> Map.of(
                            "paperId", (String) row.get("paperId"),
                            "authorId", (String) row.get("authorId")
                    ))
                    .collect(Collectors.toList());
        } catch (Exception e) {
            e.printStackTrace();
            throw new DAOException("Error retrieving papers authors: " + e.getMessage(), e);
        }
    }

    public void updatePaper(PaperDTO updatedPaperDTO) throws DAOException {
        String cypherQuery = "MATCH (p:Paper {id: $id}) " +
                "SET p.doi = $doi, p.title = $title, p.pubDate = $pubDate";

        try {
            neo4jClient.query(cypherQuery)
                    .bind(updatedPaperDTO.getId()).to("id")
                    .bind(updatedPaperDTO.getDoi()).to("doi")
                    .bind(updatedPaperDTO.getTitle()).to("title")
                    .bind(updatedPaperDTO.getPubDate()).to("pubDate")
                    .run();
        } catch (Exception e) {
            e.printStackTrace();
            throw new DAOException("Error updating paper: " + e.getMessage(), e);
        }
    }

    public void deletePaper(String id) throws DAOException {
        String cypherQuery = "MATCH (p:Paper {id: $id}) DETACH DELETE p";

        try {
            neo4jClient.query(cypherQuery)
                    .bind(id).to("id")
                    .run();
        } catch (Exception e) {
            e.printStackTrace();
            throw new DAOException("Error deleting paper: " + e.getMessage(), e);
        }
    }
}
