package it.unipi.lsmsdb.academix.Controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import it.unipi.lsmsdb.academix.Config.Security.CustomUserDetails;
import it.unipi.lsmsdb.academix.DTO.AuthorDTO;
import it.unipi.lsmsdb.academix.DTO.PaperDTO;
import it.unipi.lsmsdb.academix.DTO.ResponseWrapper;
import it.unipi.lsmsdb.academix.Service.AuthService;
import it.unipi.lsmsdb.academix.Service.AuthorService;
import it.unipi.lsmsdb.academix.Service.PaperService;
import it.unipi.lsmsdb.academix.Service.exception.AcademixServiceException;
import lombok.AllArgsConstructor;

@RestController
@RequestMapping("/api/author")
@AllArgsConstructor
public class AuthorController {
    private final PaperService paperService;
    private final AuthorService authorService;
    private final AuthService authService;

    // Add new paper
    @PostMapping("/paper")
    public ResponseEntity<ResponseWrapper<PaperDTO>> addPaper(@RequestBody PaperDTO paperDTO) {
        try {
            // To add a Paper you must be Author or ADMIN
            CustomUserDetails userDetails = authService.getCurrentUserDetails();
            if (userDetails.getAuthorId() == null && !userDetails.getIsAdmin()) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new ResponseWrapper<>("You must be an Author or Admin to add a paper.", null));
            }

            PaperDTO addedPaper = paperService.addPaper(paperDTO);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ResponseWrapper<>("Paper added successfully.", addedPaper));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error adding paper: " + e.getMessage(), null));
        }
    }

    // Add new Author :WROTE Paper
    @PostMapping("/{authorId}/wrote")
    public ResponseEntity<ResponseWrapper<Integer>> addPaperAuthor(@PathVariable String authorId,
        @RequestParam(name = "paperId", required = true) String paperId,
        @RequestBody List<String> affiliations) {
        try {
            // To add a Paper-Author relationship you must be ADMIN
            // or be the User linked to the Author
            if (!authService.isUserLinkedToAuthorOrAdmin(authorId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new ResponseWrapper<>("You must be an Author or Admin to add a paper-author relationship.", null));
            }

            int result = paperService.addPaperAuthor(paperId, authorId, affiliations);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ResponseWrapper<>("Paper-Author relationship added successfully.", result));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error adding paper-author relationship: " + e.getMessage(), null));
        }
    }

    // Add new Venue :PUBLISHED Paper
    @PostMapping("/paper/{paperId}/publisher")
    public ResponseEntity<ResponseWrapper<Integer>> addPaperVenue(@PathVariable String paperId,
        @RequestParam(name = "venueId", required = true) String venueId) {
        try {
            if (!authService.isPaperAuthorOrAdmin(paperId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new ResponseWrapper<>("You must be the Author or Admin to add a paper-venue relationship.", null));
            }

            int result = paperService.addPaperVenue(paperId, venueId);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ResponseWrapper<>("Paper-Venue relationship added successfully.", result));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error adding paper-venue relationship: " + e.getMessage(), null));
        }
    }

    // Add new Paper :CITES Paper
    @PostMapping("/paper/{paperId}/cites")
    public ResponseEntity<ResponseWrapper<Integer>> addPaperCites(@PathVariable String paperId,
        @RequestParam(name = "citedPaperId", required = true) String citedPaperId) {
        try {
            if (!authService.isPaperAuthorOrAdmin(paperId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new ResponseWrapper<>("You must be the Author or Admin to add a paper-cited relationship.", null));
            }

            int result = paperService.addPaperCites(paperId, citedPaperId);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ResponseWrapper<>("Paper-Cited relationship added successfully.", result));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error adding paper-cited relationship: " + e.getMessage(), null));
        }
    }

    // Add new Author :AFFILIATED_TO Institution
    @PostMapping("/{authorId}/affiliation")
    public ResponseEntity<ResponseWrapper<Integer>> addAuthorAffiliation(@PathVariable String authorId,
            @RequestParam(name = "institutionId", required = true) String institutionId,
            @RequestBody Boolean isCurrent) {
        try {
            // To add an Author-Institution relationship you must be ADMIN
            // or be the User linked to the Author
            if (!authService.isUserLinkedToAuthorOrAdmin(authorId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new ResponseWrapper<>("You must be the Author or Admin to add an author-institution relationship.", null));
            }

            int result = authorService.addAuthorAffiliation(authorId, institutionId, isCurrent);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ResponseWrapper<>("Author-Institution relationship added successfully.", result));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error adding author-institution relationship: " + e.getMessage(),
                            null));
        }
    }

    // UPDATE Paper
    @PutMapping("/paper/{id}")
    public ResponseEntity<ResponseWrapper<PaperDTO>> updatePaper(@PathVariable String id, @RequestBody PaperDTO paperDTO) {
        try {
            if (!authService.isPaperAuthorOrAdmin(id)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new ResponseWrapper<>("You must be the Author or Admin to update a paper.", null));
            }
            PaperDTO updatedPaper = paperService.updatePaper(id, paperDTO);
            return ResponseEntity.ok(new ResponseWrapper<>("Paper updated successfully.", updatedPaper));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error updating paper: " + e.getMessage(), null));
        }
    }

    // DELETE Paper
    @DeleteMapping("/paper/{id}")
    public ResponseEntity<ResponseWrapper<Void>> deletePaper(@PathVariable String id) {
        try {
            if (!authService.isPaperAuthorOrAdmin(id)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new ResponseWrapper<>("You must be the Author or Admin to delete a paper.", null));
            }
            paperService.deletePaper(id);
            return ResponseEntity.ok(new ResponseWrapper<>("Paper deleted successfully.", null));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error deleting paper: " + e.getMessage(), null));
        }
    }

    // UPDATE Author
    @PutMapping("/{id}")
    public ResponseEntity<ResponseWrapper<AuthorDTO>> updateAuthor(@PathVariable String id, @RequestBody AuthorDTO authorDTO) {
        try {
            if (!authService.isUserLinkedToAuthorOrAdmin(id)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new ResponseWrapper<>("You must be the Author or Admin to update an author.", null));
            }
            AuthorDTO updatedAuthor = authorService.updateAuthor(id, authorDTO);
            return ResponseEntity.ok(new ResponseWrapper<>("Author updated successfully.", updatedAuthor));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error updating author: " + e.getMessage(), null));
        }
    }
    // DELETE Author
    @DeleteMapping("/{id}")
    public ResponseEntity<ResponseWrapper<Void>> deleteAuthor(@PathVariable String id) {
        try {
            if (!authService.isUserLinkedToAuthorOrAdmin(id)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new ResponseWrapper<>("You must be the Author or Admin to delete an author.", null));
            }
            authorService.deleteAuthor(id);
            return ResponseEntity.ok(new ResponseWrapper<>("Author deleted successfully.", null));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error deleting author: " + e.getMessage(), null));
        }
    }

    // UPDATE :AFFILIATED_TO.isCurrent
    @PutMapping("/{authorId}/affiliation")
    public ResponseEntity<ResponseWrapper<Void>> updateAuthorAffiliation(
            @PathVariable String authorId, 
            @RequestParam(name = "institutionId", required = true) String institutionId,
            @RequestBody Boolean isCurrent) {
        try {
            if (!authService.isUserLinkedToAuthorOrAdmin(authorId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new ResponseWrapper<>("You must be the Author or Admin to update an author affiliation.", null));
            }

            authorService.updateAuthorAffiliation(authorId, institutionId, isCurrent);
            return ResponseEntity.ok(new ResponseWrapper<>("Author affiliation updated successfully.", null));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error updating author affiliation: " + e.getMessage(), null));
        }
    }

    // DELETE :AFFILIATED_TO
    @DeleteMapping("/{authorId}/affiliation")
    public ResponseEntity<ResponseWrapper<Void>> deleteAuthorAffiliation(
            @PathVariable String authorId, 
            @RequestParam(name = "institutionId", required = true) String institutionId) {
        try {
            if (!authService.isUserLinkedToAuthorOrAdmin(authorId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new ResponseWrapper<>("You must be the Author or Admin to delete an author affiliation.", null));
            }

            authorService.deleteAuthorAffiliation(authorId, institutionId);
            return ResponseEntity.ok(new ResponseWrapper<>("Author affiliation deleted successfully.", null));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error deleting author affiliation: " + e.getMessage(), null));
        }
    }

    // DELETE :PUBLISHED
    @DeleteMapping("/paper/{paperId}/publisher")
    public ResponseEntity<ResponseWrapper<Void>> deletePaperVenue(@PathVariable String paperId,
        @RequestParam(name = "venueId", required = true) String venueId) {
        try {
            if (!authService.isPaperAuthorOrAdmin(paperId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new ResponseWrapper<>("You must be the Author or Admin to delete a paper-venue relationship.", null));
            }
            paperService.deletePaperVenue(paperId, venueId);
            return ResponseEntity.ok(new ResponseWrapper<>("Paper-Venue relationship deleted successfully.", null));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error deleting paper-venue relationship: " + e.getMessage(), null));
        }
    }

    // DELETE :CITES
    @DeleteMapping("/paper/{paperId}/cites")
    public ResponseEntity<ResponseWrapper<Void>> deletePaperCites(@PathVariable String paperId,
        @RequestParam(name = "citedPaperId", required = true) String citedPaperId) {
        try {
            if (!authService.isPaperAuthorOrAdmin(paperId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new ResponseWrapper<>("You must be the Author or Admin to delete a paper-cited relationship.", null));
            }
            paperService.deletePaperCites(paperId, citedPaperId);
            return ResponseEntity.ok(new ResponseWrapper<>("Paper-Cited relationship deleted successfully.", null));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error deleting paper-cited relationship: " + e.getMessage(), null));
        }
    }

    // DELETE :WROTE
    @DeleteMapping("/{authorId}/wrote")
    public ResponseEntity<ResponseWrapper<Void>> deletePaperAuthor(@PathVariable String authorId,
        @RequestParam(name = "paperId", required = true) String paperId) {
        try {
            if (!authService.isUserLinkedToAuthorOrAdmin(authorId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new ResponseWrapper<>("You must be the Author or Admin to delete a paper-author relationship.", null));
            }
            if (!authService.isPaperAuthorOrAdmin(paperId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new ResponseWrapper<>("You must be the Author or Admin to delete a paper-author relationship.", null));
            }
            paperService.deletePaperAuthor(paperId, authorId);
            return ResponseEntity.ok(new ResponseWrapper<>("Paper-Author relationship deleted successfully.", null));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error deleting paper-author relationship: " + e.getMessage(), null));
        }
    }
}
