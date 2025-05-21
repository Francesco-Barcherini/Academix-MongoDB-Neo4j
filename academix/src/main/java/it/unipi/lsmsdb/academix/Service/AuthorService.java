package it.unipi.lsmsdb.academix.Service;

import it.unipi.lsmsdb.academix.DTO.AuthorDTO;
import it.unipi.lsmsdb.academix.Service.exception.AcademixServiceException;

public interface AuthorService {
    AuthorDTO addAuthor(AuthorDTO authorDTO) throws AcademixServiceException;
    AuthorDTO getAuthorById(String id) throws AcademixServiceException;
    int addAuthorAffiliation(String authorId, String institutionId, Boolean isCurrent) throws AcademixServiceException;
    public org.bson.Document authorWitIndexes(String id, Integer years) throws AcademixServiceException;
    public org.bson.Document searchAuthor(String query) throws AcademixServiceException;
}
