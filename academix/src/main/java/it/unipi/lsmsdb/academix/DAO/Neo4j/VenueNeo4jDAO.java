package it.unipi.lsmsdb.academix.DAO.Neo4j;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import org.bson.Document;
import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.stereotype.Repository;

import it.unipi.lsmsdb.academix.DAO.exception.DAOException;
import it.unipi.lsmsdb.academix.DTO.AuthorPreviewDTO;
import it.unipi.lsmsdb.academix.DTO.PaperPreviewDTO;
import it.unipi.lsmsdb.academix.DTO.VenueDTO;
import it.unipi.lsmsdb.academix.Model.Neo4j.Venue;
import it.unipi.lsmsdb.academix.Repository.Neo4j.VenueNeo4jRepository;
import lombok.AllArgsConstructor;

@Repository
@AllArgsConstructor
public class VenueNeo4jDAO {

    VenueNeo4jRepository repo;
    Neo4jClient neo4jClient;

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

    public void updateVenue(VenueDTO venueUpdatedDTO) throws DAOException {
        // id, name
        String query = "MATCH (v:Venue {id: $id}) " +
                "SET v.name = $name";
        try {
            neo4jClient.query(query)
                    .bind(venueUpdatedDTO.getId()).to("id")
                    .bind(venueUpdatedDTO.getName()).to("name")
                    .run();
        } catch (Exception e) {
            throw new DAOException("Error updating Neo4j venue: " + e.getMessage(), e);
        }
    }

    public void deleteVenue(String id) {
        String query = "MATCH (v:Venue {id: $id}) " +
                "DETACH DELETE v";
        try {
            neo4jClient.query(query)
                    .bind(id).to("id")
                    .run();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public Collection<Map<String, Object>> venueInstitutions(String venue) throws DAOException {
        String cypherQuery = 
            "MATCH (:Venue {id: $venue})-[:PUBLISHED]->(p:Paper)<-[:WROTE]-(:Author)-[:AFFILIATED_TO {isCurrent: true}]->(i:Institution) " +
            "WITH DISTINCT p, i " +
            "RETURN i.name AS name, i.id AS id, count(*) AS publications " +
            "ORDER BY publications DESC";

        try {
            return neo4jClient.query(cypherQuery)
                    .bind(venue).to("venue")
                    .fetch()
                    .all();

        } catch (Exception e) {
            e.printStackTrace();
            throw new DAOException("Error computing institutions: " + e.getMessage(), e);
        }
    }

    public Document getVenueCounts(String id) throws DAOException {
        // COUNT papers, citations, authors
        // venue -:PUBLISHED-> p:paper <-[:CITES]- paper, (p)<-[:WROTE]- a:author
        String query = "MATCH (v:Venue {id: $id})-[:PUBLISHED]->(p:Paper) " +
                "OPTIONAL MATCH (p)<-[:CITES]-(c:Paper) " +
                "OPTIONAL MATCH (p)<-[:WROTE]-(a:Author) " +
                "RETURN COUNT(p) AS papers, COUNT(DISTINCT c) AS citations, COUNT(DISTINCT a) AS authors";
        try {
            return neo4jClient.query(query)
                    .bind(id).to("id")
                    .fetchAs(Document.class)
                    .mappedBy((typeStream, record) -> {
                        Document doc = new Document();
                        if (record.get("papers") != null) {
                            doc.append("papers", record.get("papers").asInt());
                        } else {
                            doc.append("papers", 0);
                        }
                        if (record.get("citations") != null) {
                            doc.append("citations", record.get("citations").asInt());
                        } else {
                            doc.append("citations", 0);
                        }
                        if (record.get("authors") != null) {
                            doc.append("authors", record.get("authors").asInt());
                        } else {
                            doc.append("authors", 0);
                        }
                        return doc;
                    })
                    .one()
                    .orElseThrow(() -> new DAOException("No data found for venue with id: " + id));
        } catch (Exception e) {
            throw new DAOException("Error retrieving venue counts: " + e.getMessage(), e);
        }
    }



    public List<PaperPreviewDTO> getVenuePapers(String id) throws DAOException {
        // Papers published by Venue
        // For each: id, title, pubDate, authors {AuthorPreviewDTO}, numCitations
        // venue -:PUBLISHED-> p:paper <-[:WROTE]- a:author, (p) <-[:CITES]- c:paper
        String query = "MATCH (v:Venue {id: $id})-[:PUBLISHED]->(p:Paper) " +
                "OPTIONAL MATCH (p)<-[:WROTE]-(a:Author) " +
                "OPTIONAL MATCH (p)<-[:CITES]-(c:Paper) " +
                "RETURN p.id AS id, p.title AS title, p.pubDate AS pubDate, " +
                "collect(DISTINCT {id: a.id, name: a.name}) AS authors, " +
                "COUNT(DISTINCT c) AS numCitations";

        try {
            return neo4jClient.query(query)
                    .bind(id).to("id")
                    .fetchAs(PaperPreviewDTO.class)
                    .mappedBy((typeSystem, record) -> {
                        PaperPreviewDTO paper = new PaperPreviewDTO();
                        paper.setId(record.get("id").asString());
                        paper.setTitle(record.get("title").asString());
                        paper.setPubDate(record.get("pubDate").asLocalDate());
                        paper.setNumCitations(record.get("numCitations").asLong());
                        List<AuthorPreviewDTO> authors = record.get("authors").asList(author -> {
                            AuthorPreviewDTO authorDTO = new AuthorPreviewDTO();
                            authorDTO.setId(author.get("id").asString());
                            authorDTO.setName(author.get("name").asString());
                            return authorDTO;
                        });
                        paper.setAuthors(authors);
                        return paper;
                    })
                    .all()
                    .stream()
                    .toList();
        } catch (Exception e) {
            throw new DAOException("Error retrieving venue papers: " + e.getMessage(), e);
        }
    }
}
