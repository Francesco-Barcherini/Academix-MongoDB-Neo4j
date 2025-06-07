package it.unipi.lsmsdb.academix.Service.impl;

import java.time.LocalDate;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mongodb.client.ClientSession;
import com.mongodb.client.MongoClient;

import it.unipi.lsmsdb.academix.DAO.MongoDB.UserMongoDAO;
import it.unipi.lsmsdb.academix.DAO.Neo4j.UserNeo4jDAO;
import it.unipi.lsmsdb.academix.DAO.exception.DAOException;
import it.unipi.lsmsdb.academix.DTO.EmbeddedAuthorDTO;
import it.unipi.lsmsdb.academix.DTO.UserDTO;
import it.unipi.lsmsdb.academix.DTO.EmbeddedInstitutionDTO;
import it.unipi.lsmsdb.academix.Model.MongoDB.EmbeddedAuthor;
import it.unipi.lsmsdb.academix.Model.MongoDB.User;
import it.unipi.lsmsdb.academix.Service.UserService;
import it.unipi.lsmsdb.academix.Service.exception.AcademixServiceException;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class UserServiceImpl implements UserService {
    private static final Logger LOGGER = LoggerFactory.getLogger(UserServiceImpl.class);
    @Autowired
    private final UserMongoDAO userMongoDAO;
    @Autowired
    private final UserNeo4jDAO userNeo4jDAO;
    @Autowired
    private final MongoClient mongoClient;

    public UserDTO addUser(UserDTO userDTO) throws AcademixServiceException {
        ClientSession session = mongoClient.startSession();
        Boolean neo4j = false;
        try {
            session.startTransaction();
            // Save the user in MongoDB
            userDTO.setAuthorId(null); // Ensure authorId is null for new users
            userDTO.setIsAdmin(false); // Default to non-admin
            userDTO.setRegistrationDate(LocalDate.now()); // Set registration date to current date

            userDTO.setId(userMongoDAO.addUser(userDTO).getId());
            // Save the user in Neo4j
            userNeo4jDAO.addUser(userDTO);
            neo4j = true;
            session.commitTransaction();

            return userDTO;
        } catch (DAOException e) {
            if (neo4j) {
                LOGGER.error("User {} was added to Neo4j but not to MongoDB. Please check the data consistency.", userDTO.getUsername());
            }
            session.abortTransaction();
            throw new AcademixServiceException("Error saving author: " + e.getMessage(), e);
        } finally {
            session.close();
        }
    }

    public int addFollow(String userId, String authorId) throws AcademixServiceException {
        try {
            int newRels = userNeo4jDAO.addFollow(userId, authorId);
            return newRels;
        } catch (DAOException e) {
            throw new AcademixServiceException("Error adding follow: " + e.getMessage(), e);
        }
    }

    public UserDTO getUserByUsername(String username) throws AcademixServiceException {
        try {
            User user = userMongoDAO.getUserByUsername(username)
                    .orElseThrow(() -> new AcademixServiceException("User not found"));
            UserDTO userDTO = new UserDTO();
            userDTO.setId(user.getId());
            userDTO.setUsername(user.getUsername());
            userDTO.setPasswordHash(user.getPasswordHash());
            userDTO.setIsAdmin(user.getIsAdmin());
            userDTO.setAuthorId(user.getAuthorId());
            return userDTO;
            
        } catch (DAOException e) {
            throw new AcademixServiceException("Error retrieving user: " + e.getMessage(), e);
        }
    }

    public UserDTO getUserById(String id) throws AcademixServiceException {
        try {
            User user = userMongoDAO.getUserById(id)
                    .orElseThrow(() -> new AcademixServiceException("User not found"));
            UserDTO userDTO = new UserDTO();
            userDTO.setId(user.getId());
            userDTO.setUsername(user.getUsername());
            userDTO.setEmail(user.getEmail());
            userDTO.setAuthorId(user.getAuthorId());
            userDTO.setIsAdmin(user.getIsAdmin());
            userDTO.setRegistrationDate(user.getRegistrationDate());
            userDTO.setSettings(user.getSettings());
            return userDTO;
        } catch (DAOException e) {
            throw new AcademixServiceException("Error retrieving user: " + e.getMessage(), e);
        }
    }

    private UserDTO toUserDTO(User user) {
        UserDTO userDTO = new UserDTO();
        userDTO.setId(user.getId());
        userDTO.setUsername(user.getUsername());
        userDTO.setEmail(user.getEmail());
        userDTO.setAuthorId(user.getAuthorId());
        userDTO.setIsAdmin(user.getIsAdmin());
        userDTO.setRegistrationDate(user.getRegistrationDate());
        userDTO.setSettings(user.getSettings());
        
        return userDTO;
    }

    public UserDTO updateUser(String id, UserDTO userDTO) throws AcademixServiceException {
        ClientSession session = mongoClient.startSession();
        Boolean neo4j = false;
        try {
            session.startTransaction();
            User user = userMongoDAO.updateUser(id, userDTO);
            UserDTO updatedUserDTO = toUserDTO(user);
            // Update the user in Neo4j
            userNeo4jDAO.updateUser(updatedUserDTO);
            neo4j = true;
            session.commitTransaction();
            return updatedUserDTO;
        } catch (DAOException e) {
            if (neo4j) {
                LOGGER.error("User {} was updated in Neo4j but not in MongoDB. Please check the data consistency.", userDTO.getUsername());
            }
            session.abortTransaction();
            throw new AcademixServiceException("Error updating user: " + e.getMessage(), e);
        } finally {
            session.close();
        }
    }
    
    public void deleteUser(String id) throws AcademixServiceException {
        ClientSession session = mongoClient.startSession();
        Boolean neo4j = false;
        try {
            session.startTransaction();
            // Delete the user from MongoDB
            userMongoDAO.deleteUser(id);
            // Delete the user from Neo4j
            userNeo4jDAO.deleteUser(id);
            neo4j = true;
            session.commitTransaction();
        } catch (DAOException e) {
            if (neo4j) {
                LOGGER.error("User with ID {} was deleted in Neo4j but not in MongoDB. Please check the data consistency.", id);
            }
            session.abortTransaction();
            throw new AcademixServiceException("Error deleting user: " + e.getMessage(), e);
        } finally {
            session.close();
        }
    }

    @Override
    public List<EmbeddedAuthorDTO> getFollowedAuthors(String userId) throws AcademixServiceException {
        try {
            List<EmbeddedAuthor> followedAuthors = userNeo4jDAO.getFollowedAuthors(userId);
            if (followedAuthors == null || followedAuthors.isEmpty()) {
                throw new AcademixServiceException("No followed authors found for user with ID: " + userId);
            }
            return followedAuthors.stream()
                    // must transform EmbeddedInstitution to EmbeddedInstitutionDTO
                    .map(author -> new EmbeddedAuthorDTO(
                            author.getId(),
                            author.getName(),
                            author.getAffiliations().stream()
                                    .map(institution -> new EmbeddedInstitutionDTO(
                                            institution.getId(),
                                            institution.getName(),
                                            true))
                                    .toList()))
                    .toList();
        } catch (DAOException e) {
            throw new AcademixServiceException("Error retrieving followed authors: " + e.getMessage(), e);
        }
    }

    @Override
    public void deleteFollow(String userId, String authorId) throws AcademixServiceException {
        try {
            userNeo4jDAO.deleteFollow(userId, authorId);
        } catch (DAOException e) {
            throw new AcademixServiceException("Error deleting follow: " + e.getMessage(), e);
        }
    }

    @Override
    public void linkUserToAuthor(String userId, String authorId) throws AcademixServiceException {
        try {
            // check if the author exists in MongoDB
            if (userMongoDAO.getUserById(userId).isEmpty()) {
                throw new AcademixServiceException("User not found with ID: " + userId);
            }
            // Link the user to the author in MongoDB
            userMongoDAO.linkUserToAuthor(userId, authorId);
        } catch (DAOException e) {
            throw new AcademixServiceException("Error linking user to author: " + e.getMessage(), e);
        }
    }

    @Override
    public void updateLinkToAuthor(String userId, String authorId) throws AcademixServiceException {
        try {
            // check if the author exists in MongoDB
            if (userMongoDAO.getUserById(userId).isEmpty()) {
                throw new AcademixServiceException("User not found with ID: " + userId);
            }
            // Update the link to the author in MongoDB
            userMongoDAO.updateLinkToAuthor(userId, authorId);
        } catch (DAOException e) {
            throw new AcademixServiceException("Error updating link to author: " + e.getMessage(), e);
        }
    }

    @Override
    public void unlinkUserFromAuthor(String userId) throws AcademixServiceException {
    try {
            // Unlink the user from the author in MongoDB
            userMongoDAO.unlinkUserFromAuthor(userId);
        } catch (DAOException e) {
            throw new AcademixServiceException("Error unlinking user from author: " + e.getMessage(), e);
        }
    }
}
