package it.unipi.lsmsdb.academix.DAO.Neo4j;

import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.stereotype.Repository;

import it.unipi.lsmsdb.academix.DAO.exception.DAOException;
import it.unipi.lsmsdb.academix.DTO.AuthorDTO;
import it.unipi.lsmsdb.academix.Repository.Neo4j.AuthorNeo4jRepository;
import lombok.AllArgsConstructor;

@Repository
@AllArgsConstructor
public class AuthorNeo4jDAO {

    private final AuthorNeo4jRepository repo;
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

    public Integer addAuthorAffiliation(String authorId, String institutionId, Boolean isCurrent) throws DAOException {
        String cypherQuery = "MATCH (a:Author {id: $authorId}) MATCH (i:Institution {id: $institutionId}) " +
                "MERGE (a)-[:AFFILIATED_TO {isCurrent: $isCurrent}]->(i)";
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

}
