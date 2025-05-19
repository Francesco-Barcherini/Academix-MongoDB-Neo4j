package it.unipi.lsmsdb.academix.Controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import it.unipi.lsmsdb.academix.Config.Security.CustomUserDetails;
import it.unipi.lsmsdb.academix.DTO.AuthorDTO;
import it.unipi.lsmsdb.academix.DTO.PaperDTO;
import it.unipi.lsmsdb.academix.DTO.ResponseWrapper;
import it.unipi.lsmsdb.academix.Model.MongoDB.Author;
import it.unipi.lsmsdb.academix.Service.AuthorService;
import it.unipi.lsmsdb.academix.Service.PaperService;
import it.unipi.lsmsdb.academix.Service.UserService;
import it.unipi.lsmsdb.academix.Service.exception.AcademixServiceException;
import lombok.AllArgsConstructor;

@RestController
@RequestMapping("/api/users")
@AllArgsConstructor
public class RegisteredUserController {
    private final PaperService paperService;
    private final AuthorService authorService;
    private final UserService userService;

    // Add new paper
    @PostMapping("/papers")
    public ResponseEntity<ResponseWrapper<PaperDTO>> addPaper(@RequestBody PaperDTO paperDTO) {
        try {
            PaperDTO addedPaper = paperService.addPaper(paperDTO);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ResponseWrapper<>("Paper added successfully.", addedPaper));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error adding paper: " + e.getMessage(), null));
        }
    }

    // Add new Venue :PUBLISHED Paper
    @PostMapping("/papers/{paperId}/venues/{venueId}")
    public ResponseEntity<ResponseWrapper<Integer>> addPaperVenue(@PathVariable String paperId,
            @PathVariable String venueId) {
        try {
            int result = paperService.addPaperVenue(paperId, venueId);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ResponseWrapper<>("Paper-Venue relationship added successfully.", result));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error adding paper-venue relationship: " + e.getMessage(), null));
        }
    }

    // Add new Paper :CITES Paper
    @PostMapping("/papers/{paperId}/cites/{citedPaperId}")
    public ResponseEntity<ResponseWrapper<Integer>> addPaperCites(@PathVariable String paperId,
            @PathVariable String citedPaperId) {
        try {
            int result = paperService.addPaperCites(paperId, citedPaperId);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ResponseWrapper<>("Paper-Cited relationship added successfully.", result));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error adding paper-cited relationship: " + e.getMessage(), null));
        }
    }

    // Add new Author :WROTE Paper
    @PostMapping("/papers/{paperId}/authors/{authorId}")
    public ResponseEntity<ResponseWrapper<Integer>> addPaperAuthor(@PathVariable String paperId,
            @PathVariable String authorId,
            @RequestBody List<String> affiliations) {
        try {
            int result = paperService.addPaperAuthor(paperId, authorId, affiliations);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ResponseWrapper<>("Paper-Author relationship added successfully.", result));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error adding paper-author relationship: " + e.getMessage(), null));
        }
    }

    // Add new Author
    @PostMapping("/authors")
    public ResponseEntity<ResponseWrapper<AuthorDTO>> addAuthor(@RequestBody AuthorDTO authorDTO) {
        try {
            AuthorDTO addedAuthor = authorService.addAuthor(authorDTO);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ResponseWrapper<>("Author added successfully.", addedAuthor));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error adding author: " + e.getMessage(), null));
        }
    }

    // Add new Author :AFFILIATED_TO Institution
    @PostMapping("/authors/{authorId}/institutions/{institutionId}")
    public ResponseEntity<ResponseWrapper<Integer>> addAuthorAffiliation(@PathVariable String authorId,
            @PathVariable String institutionId,
            @RequestBody Boolean isCurrent) {
        try {
            int result = authorService.addAuthorAffiliation(authorId, institutionId, isCurrent);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ResponseWrapper<>("Author-Institution relationship added successfully.", result));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error adding author-institution relationship: " + e.getMessage(),
                            null));
        }
    }

    // Add new User :FOLLOWS Author
    @PostMapping("/users/{userId}/authors/{authorId}")
    public ResponseEntity<ResponseWrapper<Integer>> addUserFollow(@PathVariable String userId,
            @PathVariable String authorId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        CustomUserDetails userDetails = (CustomUserDetails) auth.getPrincipal();
        System.out.println("Authenticated user id: " + userDetails.getId());
        System.out.println("Authenticated user is admin: " + userDetails.getIsAdmin());
        System.out.println("Authenticated user author id: " + userDetails.getAuthorId());

        // if (!userDetails.getIsAdmin() && !userDetails.getId().equals(userId)) {
        //     return ResponseEntity.status(HttpStatus.FORBIDDEN)
        //             .body(new ResponseWrapper<>("You are not authorized to perform this action.", null));
        // }

        try {
            int result = userService.addFollow(userId, authorId);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ResponseWrapper<>("User-Author relationship added successfully.", result));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error adding user-author relationship: " + e.getMessage(), null));
        }
    }
}
