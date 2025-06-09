package it.unipi.lsmsdb.academix.DAO.Neo4j;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.stereotype.Repository;

import it.unipi.lsmsdb.academix.DAO.exception.DAOException;
import it.unipi.lsmsdb.academix.DTO.AuthorPreviewDTO;
import it.unipi.lsmsdb.academix.DTO.EmbeddedAuthorDTO;
import it.unipi.lsmsdb.academix.DTO.EmbeddedInstitutionDTO;
import it.unipi.lsmsdb.academix.DTO.EmbeddedVenueDTO;
import it.unipi.lsmsdb.academix.DTO.PaperDTO;
import it.unipi.lsmsdb.academix.DTO.PaperPreviewDTO;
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

    public Long getNumPaperCitations(String paperId) throws DAOException {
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

    public void deletePaperVenue(String paperId, String venueId) throws DAOException {
        String cypherQuery = "MATCH (p:Paper {id: $paperId})<-[pub:PUBLISHED]-(v:Venue {id: $venueId}) " +
                "DELETE pub";
        try {
            neo4jClient.query(cypherQuery)
                    .bind(paperId).to("paperId")
                    .bind(venueId).to("venueId")
                    .run();
        } catch (Exception e) {
            e.printStackTrace();
            throw new DAOException("Error deleting paper-venue relationship: " + e.getMessage(), e);
        }
    }

    public List<PaperPreviewDTO> getPaperCitations(String id) throws DAOException {
        // Return the Union of Cited  and Citing Papers, first cited
        String cypherQuery = 
            "MATCH (p:Paper {id: $id})-[:CITES]->(c:Paper) " +
            "OPTIONAL MATCH (c)<-[:CITES]-(other:Paper) " +
            "OPTIONAL MATCH (a:Author)-[:WROTE]->(c) " +
            "OPTIONAL MATCH (c)<-[:PUBLISHED]-(venue:Venue) " +
            "WITH c, COUNT(DISTINCT other) AS numCitations, true AS isCited, collect(DISTINCT {id: a.id, name: a.name}) AS authors, venue " +
            "RETURN c.id AS id, c.title AS title, c.pubDate AS pubDate, numCitations, isCited, authors, venue " +

            "UNION " +

            "MATCH (p:Paper {id: $id})<-[:CITES]-(c:Paper) " +
            "OPTIONAL MATCH (c)<-[:CITES]-(other:Paper) " +
            "OPTIONAL MATCH (a:Author)-[:WROTE]->(c) " +
            "OPTIONAL MATCH (c)<-[:PUBLISHED]-(venue:Venue) " +
            "WITH c, COUNT(DISTINCT other) AS numCitations, false AS isCited, collect(DISTINCT {id: a.id, name: a.name}) AS authors, venue " +
            "RETURN c.id AS id, c.title AS title, c.pubDate AS pubDate, numCitations, isCited, authors, venue";

        try {
            return neo4jClient.query(cypherQuery)
                    .bind(id).to("id")
                    .fetchAs(PaperPreviewDTO.class)
                    .mappedBy((record, row) -> {
                        String paperId = row.get("id").asString();
                        String title = row.get("title").asString();
                        LocalDate pubDate = row.get("pubDate").asLocalDate();
                        Long numCitations = row.get("numCitations").asLong();
                        Boolean isCited = row.get("isCited").asBoolean();
                        List<AuthorPreviewDTO> authors = row.get("authors").asList(v -> {
                            if (v == null || v.isNull()) return null;
                            String authorId = v.get("id").isNull() ? null : v.get("id").asString();
                            String authorName = v.get("name").isNull() ? null : v.get("name").asString();
                            return new AuthorPreviewDTO(authorId, authorName);
                        });
                        EmbeddedVenueDTO venue = row.get("venue").isNull() ? null : new EmbeddedVenueDTO(
                                row.get("venue").get("id").asString(),
                                row.get("venue").get("name").asString()
                        );
                        return new PaperPreviewDTO(
                                paperId, title, pubDate, numCitations, isCited, authors, venue
                        );
                    })
                    .all()
                    .stream()
                    .toList();
        } catch (Exception e) {
            e.printStackTrace();
            throw new DAOException("Error retrieving paper citations: " + e.getMessage(), e);
        }
    }

    public void deletePaperCites(String paperId, String citedPaperId) throws DAOException {
        String cypherQuery = "MATCH (p:Paper {id: $paperId})-[c:CITES]->(cited:Paper {id: $citedPaperId}) " +
                "DELETE c";
        try {
            neo4jClient.query(cypherQuery)
                    .bind(paperId).to("paperId")
                    .bind(citedPaperId).to("citedPaperId")
                    .run();
        } catch (Exception e) {
            e.printStackTrace();
            throw new DAOException("Error deleting paper-cited relationship: " + e.getMessage(), e);
        }
    }

    public List<EmbeddedAuthorDTO> getPaperAuthors(String id) throws DAOException {
        String cypherQuery = "MATCH (p:Paper {id: $id})<-[:WROTE]-(a:Author) " +
            "OPTIONAL MATCH (a)-[aff:AFFILIATED_TO]->(inst:Institution) " +
            "RETURN a.id AS id, a.name AS name, " +
            "collect(DISTINCT {institutionId: inst.id, institutionName: inst.name, " +
            "isCurrent: aff.isCurrent}) AS affiliations";
        try {
            return neo4jClient.query(cypherQuery)
                    .bind(id).to("id")
                    .fetchAs(EmbeddedAuthorDTO.class)
                    .mappedBy((record, row) -> {
                        String authorId = row.get("id").asString();
                        String authorName = row.get("name").asString();
                        List<EmbeddedInstitutionDTO> affiliations = row.get("affiliations").asList(v -> {
                            if (v == null || v.isNull()) return null;
                            String institutionId = v.get("institutionId").isNull() ? null : v.get("institutionId").asString();
                            String institutionName = v.get("institutionName").isNull() ? null : v.get("institutionName").asString();
                            Boolean isCurrent = v.get("isCurrent").isNull() ? null : v.get("isCurrent").asBoolean();
                            return new EmbeddedInstitutionDTO(institutionId, institutionName, isCurrent);
                        });
                        return new EmbeddedAuthorDTO(authorId, authorName, affiliations);
                    })
                    .all()
                    .stream()
                    .toList();
        } catch (Exception e) {
            e.printStackTrace();
            throw new DAOException("Error retrieving paper authors: " + e.getMessage(), e);
        }
    }

    public void deletePaperAuthor(String paperId, String authorId) throws DAOException {
        String cypherQuery = "MATCH (p:Paper {id: $paperId})<-[w:WROTE]-(a:Author {id: $authorId}) " +
                "DELETE w";
        try {
            neo4jClient.query(cypherQuery)
                    .bind(paperId).to("paperId")
                    .bind(authorId).to("authorId")
                    .run();
        } catch (Exception e) {
            e.printStackTrace();
            throw new DAOException("Error deleting paper-author relationship: " + e.getMessage(), e);
        }
    }

    public Collection<Map<String, Object>> suggestPaper(String paper) throws DAOException {
        String cypherQuery = 
            "MATCH (current_p:Paper {id: $paper}) " +
            "CALL (current_p) { " +
            "    MATCH (current_p)-[:CITES]-(neighbor:Paper) " +
            "    RETURN collect(DISTINCT neighbor) AS neighbors " +
            "} " +
            "CALL (current_p, neighbors) { " +
            "        MATCH (current_p)<-[:CITES]-(:Paper)<-[:CITES]-(p_cc:Paper) " +
            "        WHERE NOT p_cc IN neighbors " +
            "        RETURN count(*) * 10 AS points, p_cc AS target_p " +
            "    UNION ALL " +
            "        MATCH (current_p)<-[:CITES]-(:Paper)-[:CITES]->(p_cC:Paper) " +
            "        WHERE NOT p_cC IN neighbors " +
            "        RETURN count(*) * 15 AS points, p_cC AS target_p " +
            "    UNION ALL " +
            "        MATCH (current_p)-[:CITES]->(:Paper)<-[:CITES]-(p_Cc:Paper) " +
            "        WHERE NOT p_Cc IN neighbors " +
            "        RETURN count(*) * 10 AS points, p_Cc AS target_p " +
            "    UNION ALL " +
            "        MATCH (current_p)-[:CITES]->(:Paper)-[:CITES]->(p_CC:Paper) " +
            "        WHERE NOT p_CC IN neighbors " +
            "        RETURN count(*) * 5 AS points, p_CC AS target_p " +
            "    UNION ALL " +
            "        MATCH (current_p)<-[:WROTE]-(A:Author)-[:WROTE]->(p_A:Paper) " +
            "        WHERE NOT p_A IN neighbors " +
            "        MATCH (A)<-[:FOLLOWS]-(u:User) " +
            "        WITH count(*) AS followers, A, p_A " +
            "        RETURN count(*) * 20 + sum(followers) AS points, p_A AS target_p " +
            "    UNION ALL " +
            "        MATCH (current_p)<-[:PUBLISHED]-(:Venue)-[:PUBLISHED]->(p_V:Paper) " +
            "        WHERE NOT p_V IN neighbors " +
            "        RETURN count(*) * 20 AS points, p_V AS target_p " +
            "} " +
            "WITH sum(points) AS points, " +
            "    CASE target_p.pubDate " +
            "        WHEN IS NULL THEN 0 " +
            "        ELSE 10 - duration.between(date(target_p.pubDate), date()).years " +
            "    END AS bonus, " +
            "    target_p AS paper " +
            "RETURN points + CASE bonus " +
            "        WHEN <= 0 THEN 0 " +
            "        ELSE bonus * 3 " +
            "    END AS points, " +
            "    paper.id AS id, " +
            "    paper.title AS title " +
            "ORDER BY points DESC " +
            "LIMIT 10";

        try {
            return neo4jClient.query(cypherQuery)
                    .bind(paper).to("paper")
                    .fetch()
                    .all();

        } catch (Exception e) {
            e.printStackTrace();
            throw new DAOException("Error computing suggestion: " + e.getMessage(), e);
        }
    }

    public Collection<Map<String, Object>> suggestPaperPersonalized(String paper, String user) throws DAOException {
        String cypherQuery = 
            "MATCH (current_u:User {id: $user}) " +
            "CALL (current_u) { " +
            "    MATCH (current_u)-[:FOLLOWS]->(:Author)-[:WROTE]->(followed_paper_direct:Paper) " +
            "    RETURN collect(DISTINCT followed_paper_direct) AS followed_papers_direct " +
            "} " +
            "CALL (current_u) { " +
            "    RETURN COLLECT { " +
            "            MATCH (current_u)-[:FOLLOWS]->(:Author)-[:WROTE]->(:Paper)<-[:WROTE]-(:Author)-[:WROTE]->(followed_paper_indirect:Paper) " +
            "            RETURN followed_paper_indirect " +
            "        UNION DISTINCT " +
            "            MATCH (current_u)-[:FOLLOWS]->(:Author)-[:AFFILIATED_TO]->(:Institution)<-[:AFFILIATED_TO]-(:Author)-[:WROTE]->(followed_paper_indirect:Paper) " +
            "            RETURN followed_paper_indirect " +
            "    } AS followed_papers_indirect " +
            "} " +
            "MATCH (current_p:Paper {id: $paper}) " +
            "CALL (current_p) { " +
            "    MATCH (current_p)-[:CITES]-(neighbor:Paper) " +
            "    RETURN collect(DISTINCT neighbor) AS neighbors " +
            "} " +
            "CALL (current_p, neighbors) { " +
            "        MATCH (current_p)<-[:CITES]-(:Paper)<-[:CITES]-(p_cc:Paper) " +
            "        WHERE NOT p_cc IN neighbors " +
            "        RETURN count(*) * 10 AS points, p_cc AS target_p " +
            "    UNION ALL " +
            "        MATCH (current_p)<-[:CITES]-(:Paper)-[:CITES]->(p_cC:Paper) " +
            "        WHERE NOT p_cC IN neighbors " +
            "        RETURN count(*) * 15 AS points, p_cC AS target_p " +
            "    UNION ALL " +
            "        MATCH (current_p)-[:CITES]->(:Paper)<-[:CITES]-(p_Cc:Paper) " +
            "        WHERE NOT p_Cc IN neighbors " +
            "        RETURN count(*) * 10 AS points, p_Cc AS target_p " +
            "    UNION ALL " +
            "        MATCH (current_p)-[:CITES]->(:Paper)-[:CITES]->(p_CC:Paper) " +
            "        WHERE NOT p_CC IN neighbors " +
            "        RETURN count(*) * 5 AS points, p_CC AS target_p " +
            "    UNION ALL " +
            "        MATCH (current_p)<-[:WROTE]-(A:Author)-[:WROTE]->(p_A:Paper) " +
            "        WHERE NOT p_A IN neighbors " +
            "        MATCH (A)<-[:FOLLOWS]-(u:User) " +
            "        WITH count(*) AS followers, A, p_A " +
            "        RETURN count(*) * 20 + sum(followers) AS points, p_A AS target_p " +
            "    UNION ALL " +
            "        MATCH (current_p)<-[:PUBLISHED]-(:Venue)-[:PUBLISHED]->(p_V:Paper) " +
            "        WHERE NOT p_V IN neighbors " +
            "        RETURN count(*) * 20 AS points, p_V AS target_p " +
            "} " +
            "WITH sum(points) AS points, " +
            "    CASE target_p.pubDate " +
            "        WHEN IS NULL THEN 0 " +
            "        ELSE 10 - duration.between(date(target_p.pubDate), date()).years " +
            "    END AS bonus, " +
            "    CASE " +
            "        WHEN target_p IN followed_papers_direct THEN 500 " +
            "        WHEN target_p IN followed_papers_indirect THEN 100 " +
            "        ELSE 0 " +
            "    END AS follow_bonus, " +
            "    target_p AS paper " +
            "RETURN points + follow_bonus + CASE bonus " +
            "        WHEN <= 0 THEN 0 " +
            "        ELSE bonus * 3 " +
            "    END AS points, " +
            "    paper.id AS id, " +
            "    paper.title AS title " +
            "ORDER BY points DESC " +
            "LIMIT 10";

        try {
            return neo4jClient.query(cypherQuery)
                    .bind(user).to("user")
                    .bind(paper).to("paper")
                    .fetch()
                    .all();

        } catch (Exception e) {
            e.printStackTrace();
            throw new DAOException("Error computing suggestion: " + e.getMessage(), e);
        }
    }

    public Collection<Map<String, Object>> news(String user, String since) throws DAOException {
        String cypherQuery = 
            "MATCH (:User {id: $user})-[:FOLLOWS]->(a:Author)-[:WROTE]->(p:Paper) " +
            "WHERE date(p.pubDate) >= date($since) " +
            "RETURN p.title AS title, p.id AS id, p.pubDate AS pubDate, collect(a.name) AS author " +
            "ORDER BY date(pubDate)";

        try {
            return neo4jClient.query(cypherQuery)
                    .bind(user).to("user")
                    .bind(since).to("since")
                    .fetch()
                    .all();

        } catch (Exception e) {
            e.printStackTrace();
            throw new DAOException("Error computing news: " + e.getMessage(), e);
        }
    }
}
