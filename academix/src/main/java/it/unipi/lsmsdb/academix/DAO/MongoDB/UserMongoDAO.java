package it.unipi.lsmsdb.academix.DAO.MongoDB;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Repository;

import it.unipi.lsmsdb.academix.DAO.exception.DAOException;
import it.unipi.lsmsdb.academix.DTO.UserDTO;
import it.unipi.lsmsdb.academix.Model.MongoDB.User;
import it.unipi.lsmsdb.academix.Repository.MongoDB.UserMongoRepository;
import lombok.AllArgsConstructor;

@Repository
@AllArgsConstructor
public class UserMongoDAO {

    @Autowired
    private final UserMongoRepository repo;
    private final MongoTemplate mongoTemplate;

    public User addUser(User user) throws DAOException {
        try {
            return repo.save(user);
        } catch (Exception e) {
            throw new DAOException("Error saving MongoDB user: " + e.getMessage(), e);
        }
    }

    public User addUser(UserDTO userDTO) throws DAOException {
        User user = new User();
        user.fromDTO(userDTO);

        return addUser(user);
    }

    public Optional<User> getUserById(String id) throws DAOException {
        try {
            return repo.findById(id);
        } catch (Exception e) {
            throw new DAOException("Error retrieving MongoDB user: " + e.getMessage(), e);
        }
    }

    public Optional<User> getUserByUsername(String username) throws DAOException {
        try {
            Query query = new Query(Criteria.where("username").is(username));
            return Optional.ofNullable(mongoTemplate.findOne(query, User.class));
        } catch (Exception e) {
            throw new DAOException("Error retrieving MongoDB user: " + e.getMessage(), e);
        }
    }

    public User updateUser(String id, UserDTO userDTO) throws DAOException {
        
        try {
            User user = repo.findById(id)
                .orElseThrow(() -> new DAOException("User not found"));
            // private String username;
            // private String passwordHash;
            // private String email;
            // private Settings settings;
            user.setUsername(userDTO.getUsername());
            user.setPasswordHash(userDTO.getPasswordHash());
            user.setEmail(userDTO.getEmail());
            user.setSettings(userDTO.getSettings());

            return repo.save(user);
        } catch (Exception e) {
            throw new DAOException("Error updating MongoDB user: " + e.getMessage(), e);
        }
    }

    public void deleteUser(String id) throws DAOException {
        try {
            repo.deleteById(id);

        } catch (Exception e) {
            throw new DAOException("Error deleting MongoDB user: " + e.getMessage(), e);
        }
    }

    private Boolean isAuthorAlreadyLinked(String authorId) {
        Query query = new Query(Criteria.where("authorId").is(authorId));
        return mongoTemplate.exists(query, User.class);
    }

    public void linkUserToAuthor(String userId, String authorId) throws DAOException {
        try {
            User user = repo.findById(userId)
                .orElseThrow(() -> new DAOException("User not found"));
            
            if (user.getAuthorId() != null) {
                throw new DAOException("User already linked to an author");
            }

            // check that no other user is linked to the same author
            if (isAuthorAlreadyLinked(authorId)) {
                throw new DAOException("Author already linked to another user");
            }

            user.setAuthorId(authorId);
            repo.save(user);
        } catch (Exception e) {
            throw new DAOException("Error linking user to author: " + e.getMessage(), e);
        }   
    }

    public void updateLinkToAuthor(String userId, String authorId) throws DAOException {
        try {
            User user = repo.findById(userId)
                .orElseThrow(() -> new DAOException("User not found"));

            // check that no other user is linked to the same author
            if (user.getAuthorId() != authorId && isAuthorAlreadyLinked(authorId)) {
                throw new DAOException("Author already linked to another user");
            }

            user.setAuthorId(authorId);
            repo.save(user);
        } catch (Exception e) {
            throw new DAOException("Error updating link to author: " + e.getMessage(), e);
        }
    }

    public void unlinkUserFromAuthor(String userId) throws DAOException {
    try {
            User user = repo.findById(userId)
                .orElseThrow(() -> new DAOException("User not found"));

            user.setAuthorId(null);
            repo.save(user);
        } catch (Exception e) {
            throw new DAOException("Error unlinking user from author: " + e.getMessage(), e);
        }
    }

    public void removeAuthorIdFromUsers(String authorId) throws DAOException {
        Query query = new Query(Criteria.where("authorId").is(authorId));
        Update update = new Update().unset("authorId");
        try {
            mongoTemplate.updateFirst(query, update, User.class);
        } catch (Exception e) {
            throw new DAOException("Error removing authorId from users: " + e.getMessage(), e);
        }
    }
}
