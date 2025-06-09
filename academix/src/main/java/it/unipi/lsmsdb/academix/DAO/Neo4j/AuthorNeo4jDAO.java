package it.unipi.lsmsdb.academix.DAO.Neo4j;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.stereotype.Repository;

import it.unipi.lsmsdb.academix.DAO.exception.DAOException;
import it.unipi.lsmsdb.academix.DTO.AuthorDTO;
import it.unipi.lsmsdb.academix.DTO.EmbeddedInstitutionDTO;
import lombok.AllArgsConstructor;

@Repository
@AllArgsConstructor
public class AuthorNeo4jDAO {

    private final Neo4jClient neo4jClient;

    public void addAuthor(AuthorDTO authorDTO) throws DAOException {
        String cypherQuery = "MERGE (a:Author {id: $id, name: $name})";
        try {
            neo4jClient.query(cypherQuery)
                .bind(authorDTO.getId()).to("id")
                .bind(authorDTO.getName()).to("name")
                .run();
        } catch (Exception e) {
            e.printStackTrace();
            throw new DAOException("Error saving Neo4j author: " + e.getMessage(), e);
        }
    }

    public int addAuthorAffiliation(String authorId, String institutionId, Boolean isCurrent) throws DAOException {
        String cypherQuery = "MATCH (a:Author {id: $authorId}) MATCH (i:Institution {id: $institutionId}) " +
            "MERGE (a)-[r:AFFILIATED_TO]->(i) " +
            "SET r.isCurrent = $isCurrent";
        try {
            return neo4jClient.query(cypherQuery)
                .bind(authorId).to("authorId")
                .bind(institutionId).to("institutionId")
                .bind(isCurrent).to("isCurrent")
                .run()
                .counters()
                .relationshipsCreated();
        } catch (Exception e) {
            e.printStackTrace();
            throw new DAOException("Error saving Neo4j author affiliation: " + e.getMessage(), e);
        }
    }

    public void updateAuthor(String id, AuthorDTO updatedAuthorDTO) throws DAOException {
        // update name, orcid
        String cypherQuery = "MATCH (a:Author {id: $id}) " +
                "SET a.name = $name, a.orcid = $orcid";
        try {
            neo4jClient.query(cypherQuery)
                .bind(id).to("id")
                .bind(updatedAuthorDTO.getName()).to("name")
                .bind(updatedAuthorDTO.getOrcid()).to("orcid")
                .run();
        } catch (Exception e) {
            e.printStackTrace();
            throw new DAOException("Error updating Neo4j author: " + e.getMessage(), e);
        }
    }

    public void deleteAuthor(String id) throws DAOException {
        String cypherQuery = "MATCH (a:Author {id: $id}) DETACH DELETE a";
        try {
            neo4jClient.query(cypherQuery)
                .bind(id).to("id")
                .run();
        } catch (Exception e) {
            e.printStackTrace();
            throw new DAOException("Error deleting Neo4j author: " + e.getMessage(), e);
        }
    }

    public List<EmbeddedInstitutionDTO> getAuthorAffiliations(String id) throws DAOException {
        // retrieve author affiliations from Neo4j like MATCH (a:Author)-[aff:AFFILIATED_TO]->(i:Institution) WHERE a.id = "53663604300" RETURN i.id, i.name, aff.isCurrent
        String cypherQuery = "MATCH (a:Author)-[aff:AFFILIATED_TO]->(i:Institution) " +
                "WHERE a.id = $authorId " +
                "RETURN i.id AS id, i.name AS name, aff.isCurrent AS isCurrent";
        try {
            return neo4jClient.query(cypherQuery)
                .bind(id).to("authorId")
                .fetchAs(EmbeddedInstitutionDTO.class)
                .mappedBy((typeSystem, record) -> {
                    EmbeddedInstitutionDTO institution = new EmbeddedInstitutionDTO();
                    institution.setId(record.get("id").asString());
                    institution.setName(record.get("name").asString());
                    institution.setIsCurrent(record.get("isCurrent").asBoolean());
                    return institution;
                })
                .all()
                .stream()
                .toList();
        } catch (Exception e) {
            e.printStackTrace();
            throw new DAOException("Error retrieving author affiliations from Neo4j: " + e.getMessage(), e);
        }
    }

    public void updateAuthorAffiliation(String authorId, String institutionId, Boolean isCurrent) throws DAOException {
        String cypherQuery = "MATCH (a:Author {id: $authorId})-[r:AFFILIATED_TO]->(i:Institution {id: $institutionId}) " +
                "SET r.isCurrent = $isCurrent";
        try {
            neo4jClient.query(cypherQuery)
                .bind(authorId).to("authorId")
                .bind(institutionId).to("institutionId")
                .bind(isCurrent).to("isCurrent")
                .run();
        } catch (Exception e) {
            e.printStackTrace();
            throw new DAOException("Error updating author affiliation in Neo4j: " + e.getMessage(), e);
        }
    }

    public void deleteAuthorAffiliation(String authorId, String institutionId) throws DAOException {
        String cypherQuery = "MATCH (a:Author {id: $authorId})-[r:AFFILIATED_TO]->(i:Institution {id: $institutionId}) " +
                "DELETE r";
        try {
            neo4jClient.query(cypherQuery)
                .bind(authorId).to("authorId")
                .bind(institutionId).to("institutionId")
                .run();
        } catch (Exception e) {
            e.printStackTrace();
            throw new DAOException("Error deleting author affiliation in Neo4j: " + e.getMessage(), e);
        }
    }

    public Boolean isAuthorOfPaper(String authorId, String paperId) throws DAOException {
        String cypherQuery = "MATCH (a:Author {id: $authorId})-[:WROTE]->(p:Paper {id: $paperId}) RETURN COUNT(p) > 0 AS exists";
        try {
            return neo4jClient.query(cypherQuery)
                .bind(authorId).to("authorId")
                .bind(paperId).to("paperId")
                .fetchAs(Boolean.class)
                .mappedBy((typeSystem, record) -> record.get("exists").asBoolean())
                .one()
                .orElse(false);
        } catch (Exception e) {
            e.printStackTrace();
            throw new DAOException("Error checking if author is linked to paper in Neo4j: " + e.getMessage(), e);
        }
    }
    
    public Collection<Map<String, Object>> distance(String start, String end) throws DAOException {
        String cypherQuery = 
            "MATCH path = SHORTEST 1 (:Author {id: $start})-[:WROTE]-+(:Author {id: $end}) " +
            "RETURN length(path)/2 AS distance, COLLECT { " +
            "    MATCH (A:Author) WHERE A IN nodes(path) " +
            "    RETURN A.name " +
            "} AS path";

        try {
            return neo4jClient.query(cypherQuery)
                    .bind(start).to("start")
                    .bind(end).to("end")
                    .fetch()
                    .all();

        } catch (Exception e) {
            e.printStackTrace();
            throw new DAOException("Error computing distance: " + e.getMessage(), e);
        }
    }
    
    public Collection<Map<String, Object>> authorCollaborators(String author) throws DAOException {
        String cypherQuery = 
            "MATCH (:Author {id: $author})-[:WROTE]->(:Paper)<-[:WROTE]-(a:Author) " +
            "RETURN a.name AS name, a.id AS id, COLLECT { " +
            "    MATCH (a)-[:AFFILIATED_TO {isCurrent: true}]->(i:Institution) " +
            "    RETURN i.name " +
            "} AS affiliations, count(*) AS publications " +
            "ORDER BY publications DESC";

        try {
            return neo4jClient.query(cypherQuery)
                    .bind(author).to("author")
                    .fetch()
                    .all();

        } catch (Exception e) {
            e.printStackTrace();
            throw new DAOException("Error retrieving collaborators: " + e.getMessage(), e);
        }
    }
    
    public Collection<Map<String, Object>> suggestAuthor(String author) throws DAOException {
        String cypherQuery = 
            "MATCH (current_a:Author {id: $author}) " +
            "CALL (current_a) { " +
            "    MATCH (current_a)-[:WROTE]->(:Paper)<-[:WROTE]-(neighbor:Author) " +
            "    RETURN collect(DISTINCT neighbor) AS neighbors " +
            "} " +
            "CALL (current_a, neighbors) { " +
            "        MATCH (current_a)-[:WROTE]-{4,4}(a:Author) " +
            "        WHERE NOT a IN neighbors " +
            "        RETURN count(*) * 15 AS points, a AS target_a " +
            "    UNION ALL " +
            "        MATCH (current_a)-[:WROTE]->(:Paper)-[:CITES]-(:Paper)<-[:WROTE]-(a:Author) " +
            "        WHERE NOT a IN neighbors " +
            "        RETURN count(*) * 5 AS points, a AS target_a " +
            "    UNION ALL " +
            "        MATCH (current_a)-[c_aff:AFFILIATED_TO]->(:Institution)<-[a_aff:AFFILIATED_TO]-(a:Author) " +
            "        WHERE NOT a IN neighbors " +
            "        RETURN count(*) * 10 + sum(CASE " +
            "            WHEN c_aff.isCurrent AND a_aff.isCurrent THEN 10 " +
            "            WHEN c_aff.isCurrent AND NOT a_aff.isCurrent THEN 3 " +
            "            WHEN NOT c_aff.isCurrent AND a_aff.isCurrent THEN 1 " +
            "            ELSE 0 " +
            "        END) AS points, a AS target_a " +
            "} " +
            "WITH sum(points) AS points, " +
            "    COUNT { " +
            "        (target_a)<-[:FOLLOWS]-(:User) " +
            "    } AS bonus, " +
            "    target_a AS author " +
            "RETURN points + bonus AS points, " +
            "    author.id AS id, " +
            "    author.name AS name " +
            "ORDER BY points DESC " +
            "LIMIT 10";

        try {
            return neo4jClient.query(cypherQuery)
                    .bind(author).to("author")
                    .fetch()
                    .all();

        } catch (Exception e) {
            e.printStackTrace();
            throw new DAOException("Error retrieving suggestions: " + e.getMessage(), e);
        }
    }
    
    public Collection<Map<String, Object>> suggestAuthorPersonalized(String author, String userId) throws DAOException {
        String cypherQuery = 
            "MATCH (current_u:User {id: $user}) " +
            "CALL (current_u) { " +
            "    MATCH (current_u)-[:FOLLOWS]->(a:Author) " +
            "    RETURN collect(DISTINCT a) AS followed_authors_direct " +
            "} " +
            "CALL (current_u) { " +
            "    RETURN COLLECT { " +
            "            MATCH (current_u)-[:FOLLOWS]->(:Author)-[:WROTE]->(:Paper)<-[:WROTE]-(followed_author_indirect:Author) " +
            "            RETURN followed_author_indirect " +
            "        UNION DISTINCT " +
            "            MATCH (current_u)-[:FOLLOWS]->(:Author)-[:AFFILIATED_TO]->(:Institution)<-[:AFFILIATED_TO]-(followed_author_indirect:Author) " +
            "            RETURN followed_author_indirect " +
            "    } AS followed_authors_indirect " +
            "} " +
            "MATCH (current_a:Author {id: $author}) " +
            "CALL (current_a) { " +
            "    MATCH (current_a)-[:WROTE]->(:Paper)<-[:WROTE]-(neighbor:Author) " +
            "    RETURN collect(DISTINCT neighbor) AS neighbors " +
            "} " +
            "CALL (current_a, neighbors) { " +
            "        MATCH (current_a)-[:WROTE]-{4,4}(a:Author) " +
            "        WHERE NOT a IN neighbors " +
            "        RETURN count(*) * 15 AS points, a AS target_a " +
            "    UNION ALL " +
            "        MATCH (current_a)-[:WROTE]->(:Paper)-[:CITES]-(:Paper)<-[:WROTE]-(a:Author) " +
            "        WHERE NOT a IN neighbors " +
            "        RETURN count(*) * 5 AS points, a AS target_a " +
            "    UNION ALL " +
            "        MATCH (current_a)-[c_aff:AFFILIATED_TO]->(:Institution)<-[a_aff:AFFILIATED_TO]-(a:Author) " +
            "        WHERE NOT a IN neighbors " +
            "        RETURN count(*) * 10 + sum(CASE " +
            "            WHEN c_aff.isCurrent AND a_aff.isCurrent THEN 10 " +
            "            WHEN c_aff.isCurrent AND NOT a_aff.isCurrent THEN 3 " +
            "            WHEN NOT c_aff.isCurrent AND a_aff.isCurrent THEN 1 " +
            "            ELSE 0 " +
            "        END) AS points, a AS target_a " +
            "} " +
            "WITH sum(points) AS points, " +
            "    COUNT { " +
            "        (target_a)<-[:FOLLOWS]-(:User) " +
            "    } AS bonus, " +
            "    CASE " +
            "        WHEN target_a IN followed_authors_direct THEN -100 " +
            "        WHEN target_a IN followed_authors_indirect THEN 50 " +
            "        ELSE 0 " +
            "    END AS follow_bonus, " +
            "    target_a AS author " +
            "RETURN points + bonus + follow_bonus AS points, " +
            "    author.id AS id, " +
            "    author.name AS name " +
            "ORDER BY points DESC " +
            "LIMIT 10";

        try {
            return neo4jClient.query(cypherQuery)
                    .bind(userId).to("user")
                    .bind(author).to("author")
                    .fetch()
                    .all();

        } catch (Exception e) {
            e.printStackTrace();
            throw new DAOException("Error retrieving suggestions: " + e.getMessage(), e);
        }
    }
}
