package it.unipi.lsmsdb.academix.Service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import it.unipi.lsmsdb.academix.Config.Security.CustomUserDetails;
import it.unipi.lsmsdb.academix.DAO.Neo4j.AuthorNeo4jDAO;
import it.unipi.lsmsdb.academix.DAO.exception.DAOException;
import it.unipi.lsmsdb.academix.Service.AuthService;
import it.unipi.lsmsdb.academix.Service.exception.AcademixServiceException;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class AuthServiceImpl implements AuthService {

    @Autowired
    private final AuthorNeo4jDAO authorNeo4jDAO;

        @Override
        public CustomUserDetails getCurrentUserDetails() throws AcademixServiceException {
            try {
                Authentication auth = SecurityContextHolder.getContext().getAuthentication();
                Object principal = auth.getPrincipal();
                if (!(principal instanceof CustomUserDetails)) {
                    throw new AcademixServiceException("User not authenticated or invalid user details");
                }
                CustomUserDetails userDetails = (CustomUserDetails) auth.getPrincipal();
                if (userDetails == null) {
                    throw new AcademixServiceException("User not authenticated");
                }
                return userDetails;
            } catch (Exception e) {
                throw new AcademixServiceException("Error retrieving user details: " + e.getMessage(), e);
            }
        }

        @Override
        public Boolean isUserLinkedToAuthor(String authorId) throws AcademixServiceException {
            CustomUserDetails userDetails = getCurrentUserDetails();

            return userDetails.getAuthorId().equals(authorId);
        }

        @Override
        public Boolean isUserLinkedToPaper(String paperId) throws AcademixServiceException {
            // check if the current user is linked to an author who wrote paperId
            CustomUserDetails userDetails = getCurrentUserDetails();

            if (userDetails.getAuthorId() == null) {
                return false; // User is not linked to any author
            }
            try {
                return authorNeo4jDAO.isAuthorOfPaper(userDetails.getAuthorId(), paperId);
            } catch (DAOException e) {
                throw new AcademixServiceException("Error checking paper authorship: " + e.getMessage(), e);
            }
        }

        @Override
        public Boolean isLoggedUser(String userId) throws AcademixServiceException {
            CustomUserDetails userDetails = getCurrentUserDetails();
            return userDetails.getId().equals(userId);
        }

        @Override
        public Boolean isLoggedUserOrAdmin(String userId) throws AcademixServiceException {
            CustomUserDetails userDetails = getCurrentUserDetails();
            return userDetails.getId().equals(userId) || userDetails.getIsAdmin();
        }

        @Override
        public Boolean isPaperAuthorOrAdmin(String paperId) throws AcademixServiceException {
            CustomUserDetails userDetails = getCurrentUserDetails();
            if (userDetails.getIsAdmin()) {
                return true; // Admin can access any paper
            }
            return isUserLinkedToPaper(paperId);
        }

        @Override
        public Boolean isUserLinkedToAuthorOrAdmin(String authorId) throws AcademixServiceException {
            CustomUserDetails userDetails = getCurrentUserDetails();
            if (userDetails.getIsAdmin()) {
                return true; // Admin can access any author
            }
            return isUserLinkedToAuthor(authorId);
        }
}
