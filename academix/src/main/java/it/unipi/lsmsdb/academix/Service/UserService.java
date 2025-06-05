package it.unipi.lsmsdb.academix.Service;

import java.util.List;

import it.unipi.lsmsdb.academix.DTO.EmbeddedAuthorDTO;
import it.unipi.lsmsdb.academix.DTO.UserDTO;
import it.unipi.lsmsdb.academix.Service.exception.AcademixServiceException;

public interface UserService {
    UserDTO addUser(UserDTO userDTO) throws AcademixServiceException;
    int addFollow(String userId, String authorId) throws AcademixServiceException;
    UserDTO getUserByUsername(String username) throws AcademixServiceException;
    UserDTO getUserById(String id) throws AcademixServiceException;
    UserDTO updateUser(String id, UserDTO userDTO) throws AcademixServiceException;
    void deleteUser(String id) throws AcademixServiceException;
    List<EmbeddedAuthorDTO> getFollowedAuthors(String userId) throws AcademixServiceException;
    void deleteFollow(String userId, String authorId) throws AcademixServiceException;
    void linkUserToAuthor(String userId, String authorId) throws AcademixServiceException;
    void updateLinkToAuthor(String userId, String authorId) throws AcademixServiceException;
    void unlinkUserFromAuthor(String userId) throws AcademixServiceException;
}
