package it.unipi.lsmsdb.academix.Service.impl;

import java.time.LocalDate;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import it.unipi.lsmsdb.academix.DAO.MongoDB.UserMongoDAO;
import it.unipi.lsmsdb.academix.DAO.Neo4j.UserNeo4jDAO;
import it.unipi.lsmsdb.academix.DAO.exception.DAOException;
import it.unipi.lsmsdb.academix.DTO.UserDTO;
import it.unipi.lsmsdb.academix.Model.MongoDB.User;
import it.unipi.lsmsdb.academix.Service.UserService;
import it.unipi.lsmsdb.academix.Service.exception.AcademixServiceException;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class UserServiceImpl implements UserService {
    @Autowired
    private final UserMongoDAO userMongoDAO;
    @Autowired
    private final UserNeo4jDAO userNeo4jDAO;

    public UserDTO addUser(UserDTO userDTO) throws AcademixServiceException {
        try {
            // Save the user in MongoDB
            userDTO.setAuthorId(null); // Ensure authorId is null for new users
            userDTO.setIsAdmin(false); // Default to non-admin
            userDTO.setRegistrationDate(LocalDate.now()); // Set registration date to current date

            userDTO.setId(userMongoDAO.addUser(userDTO).getId());
            // Save the user in Neo4j
            userNeo4jDAO.addUser(userDTO);

            return userDTO;
        } catch (DAOException e) {
            throw new AcademixServiceException("Error saving author: " + e.getMessage(), e);
        }
    }

    public int addFollow(String userId, String authorId) throws AcademixServiceException {
        System.out.println("DEBUG: addFollow called with userId: " + userId + ", authorId: " + authorId);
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

    // TODO
    // public UserDTO getUserById(String id) throws AcademixServiceException {
    //     // try {
    //     //     return userMongoDAO.getUserById(id)
    //     //             .orElseThrow(() -> new AcademixServiceException("Userr not found"));
    //     // } catch (DAOException e) {
    //     //     throw new AcademixServiceException("Error retrieving user: " + e.getMessage(), e);
    //     // }
    //     return new UserDTO();
    // }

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
        try {
            User user = userMongoDAO.updateUser(id, userDTO);
            UserDTO updatedUserDTO = toUserDTO(user);
            // Update the user in Neo4j
            userNeo4jDAO.updateUser(updatedUserDTO);
            return updatedUserDTO;
        } catch (DAOException e) {
            throw new AcademixServiceException("Error updating user: " + e.getMessage(), e);
        }
    }
    
    public void deleteUser(String id) throws AcademixServiceException {
        try {
            // Delete the user from MongoDB
            userMongoDAO.deleteUser(id);
            // Delete the user from Neo4j
            userNeo4jDAO.deleteUser(id);
        } catch (DAOException e) {
            throw new AcademixServiceException("Error deleting user: " + e.getMessage(), e);
        }
    }
}
