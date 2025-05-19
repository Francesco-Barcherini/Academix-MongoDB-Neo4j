package it.unipi.lsmsdb.academix.DAO.Neo4j;

import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.stereotype.Repository;

import it.unipi.lsmsdb.academix.DAO.exception.DAOException;
import it.unipi.lsmsdb.academix.DTO.UserDTO;
import it.unipi.lsmsdb.academix.Repository.Neo4j.UserNeo4jRepository;
import lombok.AllArgsConstructor;

@Repository
@AllArgsConstructor
public class UserNeo4jDAO {

    private final UserNeo4jRepository repo;
    private final Neo4jClient neo4jClient;

    public void addUser(UserDTO userDTO) throws DAOException {
        String cypherQuery = "MERGE (a:User {id: $id, username: $username})";
        try {
            neo4jClient.query(cypherQuery)
                .bind(userDTO.getId()).to("id")
                .bind(userDTO.getUsername()).to("username")
                .run();
        } catch (Exception e) {
            e.printStackTrace();
            throw new DAOException("Error saving Neo4j user: " + e.getMessage(), e);
        }
    }

    public int addFollow(String userId, String authorId) throws DAOException {
        String cypherQuery = "MATCH (a:User {id: $userId}) " +
                "MATCH (b:Author {id: $authorId}) " +
                "MERGE (a)-[:FOLLOWS]->(b)";
        try {
            return neo4jClient.query(cypherQuery)
                    .bind(userId).to("userId")
                    .bind(authorId).to("authorId")
                    .run()
                    .counters()
                    .relationshipsCreated();
        } catch (Exception e) {
            e.printStackTrace();
            throw new DAOException("Error adding follow relationship: " + e.getMessage(), e);
        }
    }


}
