package it.unipi.lsmsdb.academix.DAO.Neo4j;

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

    public Integer addPaperVenue(String paperId, String venueId) throws DAOException {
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

    public Integer addPaperCites(String paperId, String citedPaperId) throws DAOException {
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

    public Integer addPaperAuthor(String paperId, String authorId) throws DAOException {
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
}
