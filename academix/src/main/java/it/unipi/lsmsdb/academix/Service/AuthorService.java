package it.unipi.lsmsdb.academix.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import it.unipi.lsmsdb.academix.DTO.AuthorDTO;
import it.unipi.lsmsdb.academix.DTO.EmbeddedInstitutionDTO;
import it.unipi.lsmsdb.academix.Service.exception.AcademixServiceException;

public interface AuthorService {
    AuthorDTO addAuthor(AuthorDTO authorDTO) throws AcademixServiceException;
    AuthorDTO getAuthorById(String id) throws AcademixServiceException;
    int addAuthorAffiliation(String authorId, String institutionId, Boolean isCurrent) throws AcademixServiceException;
    public org.bson.Document authorWitIndexes(String id, Integer years) throws AcademixServiceException;
    public org.bson.Document searchAuthor(String query) throws AcademixServiceException;
    AuthorDTO updateAuthor(String id, AuthorDTO authorDTO) throws AcademixServiceException;
    void deleteAuthor(String id) throws AcademixServiceException;
    List<EmbeddedInstitutionDTO> getAuthorAffiliations(String id) throws AcademixServiceException;
    void updateAuthorAffiliation(String authorId, String institutionId, Boolean isCurrent) throws AcademixServiceException;
    void deleteAuthorAffiliation(String authorId, String institutionId) throws AcademixServiceException;
    Collection<Map<String, Object>> distance(String start, String end) throws AcademixServiceException;
    Collection<Map<String, Object>> authorCollaborators(String author) throws AcademixServiceException;
    Collection<Map<String, Object>> suggestAuthor(String author) throws AcademixServiceException;
    Collection<Map<String, Object>> suggestAuthorPersonalized(String author, String userId) throws AcademixServiceException;
}
