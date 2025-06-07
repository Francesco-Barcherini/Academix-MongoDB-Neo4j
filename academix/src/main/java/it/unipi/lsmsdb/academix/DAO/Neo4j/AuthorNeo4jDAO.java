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
}
