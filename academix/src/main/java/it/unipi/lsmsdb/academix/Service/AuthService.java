package it.unipi.lsmsdb.academix.Service;

import it.unipi.lsmsdb.academix.Config.Security.CustomUserDetails;
import it.unipi.lsmsdb.academix.Service.exception.AcademixServiceException;

// authentication methods and user management
public interface AuthService {
    CustomUserDetails getCurrentUserDetails() throws AcademixServiceException;
    Boolean isUserLinkedToAuthor(String authorId) throws AcademixServiceException;
    Boolean isUserLinkedToPaper(String paperId) throws AcademixServiceException;
    Boolean isLoggedUser(String userId) throws AcademixServiceException;
    Boolean isLoggedUserOrAdmin(String userId) throws AcademixServiceException;
    Boolean isPaperAuthorOrAdmin(String paperId) throws AcademixServiceException;
    Boolean isUserLinkedToAuthorOrAdmin(String authorId) throws AcademixServiceException;
}
