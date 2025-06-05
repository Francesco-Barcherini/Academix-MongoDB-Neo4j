package it.unipi.lsmsdb.academix.DAO.Neo4j;

import java.util.List;

import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.stereotype.Repository;

import it.unipi.lsmsdb.academix.DAO.exception.DAOException;
import it.unipi.lsmsdb.academix.DTO.UserDTO;
import it.unipi.lsmsdb.academix.Model.MongoDB.EmbeddedAuthor;
import it.unipi.lsmsdb.academix.Model.MongoDB.EmbeddedInstitution;
import lombok.AllArgsConstructor;

@Repository
@AllArgsConstructor
public class UserNeo4jDAO {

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

    public void updateUser(UserDTO updatedUserDTO) throws DAOException {
        String cypherQuery = "MATCH (u:User {id: $id}) " +
                "SET u.username = $username";

        try {
            neo4jClient.query(cypherQuery)
                .bind(updatedUserDTO.getId()).to("id")
                .bind(updatedUserDTO.getUsername()).to("username")
                .run();
        } catch (Exception e) {
            e.printStackTrace();
            throw new DAOException("Error updating Neo4j user: " + e.getMessage(), e);
        }
    }

    public void deleteUser(String id) throws DAOException {
        String cypherQuery = "MATCH (u:User {id: $id}) " +
                "DETACH DELETE u";
        try {
            neo4jClient.query(cypherQuery)
                .bind(id).to("id")
                .run();
        } catch (Exception e) {
            e.printStackTrace();
            throw new DAOException("Error deleting Neo4j user: " + e.getMessage(), e);
        }
    }

    public List<EmbeddedAuthor> getFollowedAuthors(String userId) throws DAOException {
        String cypherQuery = "MATCH (u:User {id: $userId})-[:FOLLOWS]->(a:Author) " +
                " OPTIONAL MATCH (a)-[aff:AFFILIATED_TO {isCurrent: true}]->(i:Institution) " +
                " RETURN a.id AS id, a.name AS name, collect(DISTINCT {id: i.id, name: i.name}) AS affiliations";
        try {
            return neo4jClient.query(cypherQuery)
                .bind(userId).to("userId")
                .fetchAs(EmbeddedAuthor.class)
                .mappedBy((record, row) -> {
                    String id = row.get("id").asString();
                    String name = row.get("name").asString();
                    List<EmbeddedInstitution> affiliations = row.get("affiliations").asList(v -> {
                        if (v == null || v.isNull()) return null;
                        String instId = v.get("id").isNull() ? null : v.get("id").asString();
                        String instName = v.get("name").isNull() ? null : v.get("name").asString();
                        return new EmbeddedInstitution(instId, instName);
                    });
                    return new EmbeddedAuthor(id, name, affiliations);
                })
                .all()
                .stream()
                .toList();
        } catch (Exception e) {
            e.printStackTrace();    
            throw new DAOException("Error retrieving followed authors: " + e.getMessage(), e);
        }
    }

    public void deleteFollow(String userId, String authorId) throws DAOException {
        String cypherQuery = "MATCH (u:User {id: $userId})-[f:FOLLOWS]->(a:Author {id: $authorId}) " +
                "DELETE f";
        try {
            neo4jClient.query(cypherQuery)
                .bind(userId).to("userId")
                .bind(authorId).to("authorId")
                .run();
        } catch (Exception e) {
            e.printStackTrace();
            throw new DAOException("Error deleting follow relationship: " + e.getMessage(), e);
        }
    }
}
