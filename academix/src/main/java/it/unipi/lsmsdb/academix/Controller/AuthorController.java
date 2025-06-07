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
@RequestMapping("/api/authors")
@AllArgsConstructor
public class AuthorController {
    private final PaperService paperService;
    private final AuthorService authorService;
    private final AuthService authService;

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

    // UPDATE :AFFILIATED_TO.isCurrent
    @PutMapping("/authors/{authorId}/institutions/{institutionId}")
    public ResponseEntity<ResponseWrapper<Void>> updateAuthorAffiliation(
            @PathVariable String authorId, @PathVariable String institutionId,
            @RequestBody Boolean isCurrent) {
        try {
            authorService.updateAuthorAffiliation(authorId, institutionId, isCurrent);
            return ResponseEntity.ok(new ResponseWrapper<>("Author affiliation updated successfully.", null));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error updating author affiliation: " + e.getMessage(), null));
        }
    }

    // DELETE :AFFILIATED_TO
    @DeleteMapping("/authors/{authorId}/institutions/{institutionId}")
    public ResponseEntity<ResponseWrapper<Void>> deleteAuthorAffiliation(
            @PathVariable String authorId, @PathVariable String institutionId) {
        try {
            authorService.deleteAuthorAffiliation(authorId, institutionId);
            return ResponseEntity.ok(new ResponseWrapper<>("Author affiliation deleted successfully.", null));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error deleting author affiliation: " + e.getMessage(), null));
        }
    }

    // DELETE :PUBLISHED
    @DeleteMapping("/papers/{paperId}/venues/{venueId}")
    public ResponseEntity<ResponseWrapper<Void>> deletePaperVenue(@PathVariable String paperId,
            @PathVariable String venueId) {
        try {
            paperService.deletePaperVenue(paperId, venueId);
            return ResponseEntity.ok(new ResponseWrapper<>("Paper-Venue relationship deleted successfully.", null));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error deleting paper-venue relationship: " + e.getMessage(), null));
        }
    }

        // DELETE :CITES
    @DeleteMapping("/papers/{paperId}/cites/{citedPaperId}")
    public ResponseEntity<ResponseWrapper<Void>> deletePaperCites(@PathVariable String paperId,
            @PathVariable String citedPaperId) {
        try {
            paperService.deletePaperCites(paperId, citedPaperId);
            return ResponseEntity.ok(new ResponseWrapper<>("Paper-Cited relationship deleted successfully.", null));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error deleting paper-cited relationship: " + e.getMessage(), null));
        }
    }

    // DELETE :WROTE
    @DeleteMapping("/papers/{paperId}/authors/{authorId}")
    public ResponseEntity<ResponseWrapper<Void>> deletePaperAuthor(@PathVariable String paperId,
            @PathVariable String authorId) {
        try {
            paperService.deletePaperAuthor(paperId, authorId);
            return ResponseEntity.ok(new ResponseWrapper<>("Paper-Author relationship deleted successfully.", null));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error deleting paper-author relationship: " + e.getMessage(), null));
        }
    }
}
