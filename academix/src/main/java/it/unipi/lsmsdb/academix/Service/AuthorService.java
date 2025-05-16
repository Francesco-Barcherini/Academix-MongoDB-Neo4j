package it.unipi.lsmsdb.academix.Service;

import it.unipi.lsmsdb.academix.DTO.AuthorDTO;
import it.unipi.lsmsdb.academix.Service.exception.AcademixServiceException;

public interface AuthorService {
    AuthorDTO addAuthor(AuthorDTO authorDTO) throws AcademixServiceException;
    AuthorDTO getAuthorById(String id) throws AcademixServiceException;
    Integer addAuthorAffiliation(String authorId, String institutionId, Boolean isCurrent) throws AcademixServiceException;
}
