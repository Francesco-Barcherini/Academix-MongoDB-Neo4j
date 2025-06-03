package it.unipi.lsmsdb.academix.DAO.Neo4j;

import java.util.List;

import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.stereotype.Repository;

import it.unipi.lsmsdb.academix.DAO.exception.DAOException;
import it.unipi.lsmsdb.academix.DTO.AuthorDTO;
import it.unipi.lsmsdb.academix.DTO.EmbeddedInstitutionDTO;
import it.unipi.lsmsdb.academix.DTO.InstitutionDTO;
import lombok.AllArgsConstructor;

@Repository
@AllArgsConstructor
public class AuthorNeo4jDAO {

    private final Neo4jClient neo4jClient;

    public void addAuthor(AuthorDTO authorDTO) throws DAOException {
        String cypherQuery = "MERGE (a:Author {id: , name: })";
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
        String cypherQuery = "MATCH (a:Author {id: }) MATCH (i:Institution {id: }) " +
                "MERGE (a)-[r:AFFILIATED_TO]->(i) " +
                "SET r.isCurrent = ";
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
        String cypherQuery = "MATCH (a:Author {id: }) " +
                "SET a.name = , a.orcid = ";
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
        String cypherQuery = "MATCH (a:Author {id: }) DETACH DELETE a";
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
}
