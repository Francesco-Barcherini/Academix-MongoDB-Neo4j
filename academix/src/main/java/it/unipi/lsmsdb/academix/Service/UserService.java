package it.unipi.lsmsdb.academix.Service;

import it.unipi.lsmsdb.academix.DTO.UserDTO;
import it.unipi.lsmsdb.academix.Service.exception.AcademixServiceException;

public interface UserService {
    UserDTO addUser(UserDTO userDTO) throws AcademixServiceException;
    int addFollow(String userId, String authorId) throws AcademixServiceException;
    UserDTO getUserByUsername(String username) throws AcademixServiceException;

}
