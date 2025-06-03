package it.unipi.lsmsdb.academix.Controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import it.unipi.lsmsdb.academix.Config.Security.CustomUserDetails;
import it.unipi.lsmsdb.academix.DTO.AuthorDTO;
import it.unipi.lsmsdb.academix.DTO.PaperDTO;
import it.unipi.lsmsdb.academix.DTO.ResponseWrapper;
import it.unipi.lsmsdb.academix.DTO.UserDTO;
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

    // Add new ull("papers", new Query(Criteria.where("_id").is(id)));Paper :CITES Paper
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

    ///////////////////////////
    /// //  CRUD OPERATIONS  //
    ///////////////////////////
    
    // READ User
    @GetMapping("/{id}")
    public ResponseEntity<ResponseWrapper<UserDTO>> getUserById(
        @PathVariable String id) {
        try {
            UserDTO user = userService.getUserById(id);
            return ResponseEntity.status(HttpStatus.FOUND)
                    .body(new ResponseWrapper<>("User details:", user));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error getting user: " + e.getMessage(), null));
        }
    }

    // UPDATE User
    @PutMapping("/{id}")
    public ResponseEntity<ResponseWrapper<UserDTO>> updateUser(@PathVariable String id, @RequestBody UserDTO userDTO) {
        try {
            UserDTO updatedUser = userService.updateUser(id, userDTO);
            return ResponseEntity.ok(new ResponseWrapper<>("User updated successfully.", updatedUser));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error updating user: " + e.getMessage(), null));
        }
    }

    // DELETE User
    @DeleteMapping("/{id}")
    public ResponseEntity<ResponseWrapper<Void>> deleteUser(@PathVariable String id) {
        try {
            userService.deleteUser(id);
            return ResponseEntity.ok(new ResponseWrapper<>("User deleted successfully.", null));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error deleting user: " + e.getMessage(), null));
        }
    }

    // UPDATE Paper
    @PutMapping("/papers/{id}")
    public ResponseEntity<ResponseWrapper<PaperDTO>> updatePaper(@PathVariable String id, @RequestBody PaperDTO paperDTO) {
        try {
            PaperDTO updatedPaper = paperService.updatePaper(id, paperDTO);
            return ResponseEntity.ok(new ResponseWrapper<>("Paper updated successfully.", updatedPaper));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error updating paper: " + e.getMessage(), null));
        }
    }

    // DELETE Paper
    @DeleteMapping("/papers/{id}")
    public ResponseEntity<ResponseWrapper<Void>> deletePaper(@PathVariable String id) {
        try {
            paperService.deletePaper(id);
            return ResponseEntity.ok(new ResponseWrapper<>("Paper deleted successfully.", null));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error deleting paper: " + e.getMessage(), null));
        }
    }

    // UPDATE Author
    @PutMapping("/authors/{id}")
    public ResponseEntity<ResponseWrapper<AuthorDTO>> updateAuthor(@PathVariable String id, @RequestBody AuthorDTO authorDTO) {
        try {
            AuthorDTO updatedAuthor = authorService.updateAuthor(id, authorDTO);
            return ResponseEntity.ok(new ResponseWrapper<>("Author updated successfully.", updatedAuthor));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error updating author: " + e.getMessage(), null));
        }
    }
    // DELETE Author
    @DeleteMapping("/authors/{id}")
    public ResponseEntity<ResponseWrapper<Void>> deleteAuthor(@PathVariable String id) {
        try {
            authorService.deleteAuthor(id);
            return ResponseEntity.ok(new ResponseWrapper<>("Author deleted successfully.", null));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error deleting author: " + e.getMessage(), null));
        }
    }
}
