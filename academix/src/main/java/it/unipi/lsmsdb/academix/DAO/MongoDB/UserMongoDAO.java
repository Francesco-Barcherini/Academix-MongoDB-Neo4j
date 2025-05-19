package it.unipi.lsmsdb.academix.DAO.MongoDB;

import java.util.List;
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
import it.unipi.lsmsdb.academix.Model.MongoDB.EmbeddedPaper;
import it.unipi.lsmsdb.academix.Model.MongoDB.Paper;
import it.unipi.lsmsdb.academix.Repository.MongoDB.UserMongoRepository;
import lombok.AllArgsConstructor;

@Repository
@AllArgsConstructor
public class UserMongoDAO {

    @Autowired
    private final UserMongoRepository repo;
    private final MongoTemplate mongoTemplate;

    @Autowired
    private final PaperMongoDAO paperMongoDAO;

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

}
