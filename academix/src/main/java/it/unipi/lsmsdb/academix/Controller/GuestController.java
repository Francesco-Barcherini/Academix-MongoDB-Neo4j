package it.unipi.lsmsdb.academix.Controller;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import it.unipi.lsmsdb.academix.DTO.EmbeddedAuthorDTO;
import it.unipi.lsmsdb.academix.DTO.EmbeddedInstitutionDTO;
import it.unipi.lsmsdb.academix.DTO.InstitutionDTO;
import it.unipi.lsmsdb.academix.DTO.PaperDTO;
import it.unipi.lsmsdb.academix.DTO.PaperPreviewDTO;
import it.unipi.lsmsdb.academix.DTO.ResponseWrapper;
import it.unipi.lsmsdb.academix.DTO.UserDTO;
import it.unipi.lsmsdb.academix.DTO.VenueDTO;
import it.unipi.lsmsdb.academix.Service.AuthorService;
import it.unipi.lsmsdb.academix.Service.InstitutionService;
import it.unipi.lsmsdb.academix.Service.PaperService;
import it.unipi.lsmsdb.academix.Service.UserService;
import it.unipi.lsmsdb.academix.Service.VenueService;
import it.unipi.lsmsdb.academix.Service.exception.AcademixServiceException;
import lombok.AllArgsConstructor;

@RestController
@RequestMapping("/api/guest")
@AllArgsConstructor
public class GuestController {
    private final PaperService paperService;
    private final AuthorService authorService;
    private final InstitutionService institutionService;
    private final VenueService venueService;
    private final UserService userService;

    // Rank institutions (opt.: topic filtering, last n years filter)
    @GetMapping("/ranking/institutions")
    public ResponseEntity<ResponseWrapper<org.bson.Document>> rankInstitutions(
        @RequestParam(name = "topic", required = false) String topic,
        @RequestParam(name = "years", required = false) Integer years
    ) {
        try {
            org.bson.Document a = paperService.rankInstitutions(topic, years);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ResponseWrapper<>("Ranked institutions:", a));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error computing rankings: " + e.getMessage(), null));
        }
    }

    // Rank topics for each institution (opt.: in the last n years) ranked by number of papers published
    @GetMapping("/ranking/topics")
    public ResponseEntity<ResponseWrapper<org.bson.Document>> rankTopics(
        @RequestParam(name = "institution", required = true) String institution,
        @RequestParam(name = "years", required = false) Integer years
    ) {
        try {
            org.bson.Document a = paperService.rankTopics(institution, years);
            return ResponseEntity.status(HttpStatus.OK)
                    .body(new ResponseWrapper<>("Ranked topics:", a));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error computing rankings: " + e.getMessage(), null));
        }
    }

    // Simple search paper (given a string)
    // searches text in title, abstract and keywords, but NOT authors, affiliations and venue name
    // title is more relevant
    // filter by pubDate, topics
    @GetMapping("/search/paper")
    public ResponseEntity<ResponseWrapper<org.bson.Document>> searchPaper(
        @RequestParam(name = "query", required = true) String query,
        @RequestParam(name = "topic", required = false) String topic,
        @RequestParam(name = "startDate", required = false) String startDate,
        @RequestParam(name = "endDate", required = false) String endDate
    ) {
        try {
            org.bson.Document a = paperService.searchPaper(query, topic, startDate, endDate);
            return ResponseEntity.status(HttpStatus.OK)
                    .body(new ResponseWrapper<>("Search results:", a));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error searching papers: " + e.getMessage(), null));
        }
    }

    // Return author data by id with H-INDEX and i10 index (Computed both in allTime and last n years, n defaults to 5 if null):
    @GetMapping("/author")
    public ResponseEntity<ResponseWrapper<org.bson.Document>> authorWitIndexes(
        @RequestParam(name = "id", required = true) String id,
        @RequestParam(name = "years", required = false) Integer years
    ) {
        try {
            org.bson.Document a = authorService.authorWitIndexes(id, years);
            return ResponseEntity.status(HttpStatus.OK)
                    .body(new ResponseWrapper<>("Author details:", a));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error getting author: " + e.getMessage(), null));
        }
    }

    // Return an author's collaborators:
    @GetMapping("/author/collaborators")
    public ResponseEntity<ResponseWrapper<Collection<Map<String, Object>>>> authorCollaborators(
        @RequestParam(name = "author", required = true) String author
    ) {
        try {
            Collection<Map<String, Object>> a = authorService.authorCollaborators(author);
            return ResponseEntity.status(HttpStatus.OK)
                    .body(new ResponseWrapper<>("Collaborators:", a));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error getting collaborators: " + e.getMessage(), null));
        }
    }

    // Paper suggestions
    @GetMapping("/suggestion/paper")
    public ResponseEntity<ResponseWrapper<Collection<Map<String, Object>>>> suggestPaper(
        @RequestParam(name = "paper", required = true) String paper
    ) {
        try {
            Collection<Map<String, Object>> a = paperService.suggestPaper(paper);
            return ResponseEntity.status(HttpStatus.OK)
                    .body(new ResponseWrapper<>("Suggested papers: ", a));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error computing suggestions: " + e.getMessage(), null));
        }
    }

    // Paper suggestions
    @GetMapping("/suggestion/author")
    public ResponseEntity<ResponseWrapper<Collection<Map<String, Object>>>> suggestAuthor(
        @RequestParam(name = "author", required = true) String author
    ) {
        try {
            Collection<Map<String, Object>> a = authorService.suggestAuthor(author);
            return ResponseEntity.status(HttpStatus.OK)
                    .body(new ResponseWrapper<>("Suggested authors: ", a));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error computing suggestions: " + e.getMessage(), null));
        }
    }

    // Number of collaborations of a given institution with other institutions
    @GetMapping("/institution/collaborations")
    public ResponseEntity<ResponseWrapper<Collection<Map<String, Object>>>> institutionCollaborations(
        @RequestParam(name = "institution", required = true) String institution
    ) {
        try {
            Collection<Map<String, Object>> a = institutionService.institutionCollaborations(institution);
            return ResponseEntity.status(HttpStatus.OK)
                    .body(new ResponseWrapper<>("Collaborations: ", a));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error computing collaborations: " + e.getMessage(), null));
        }
    }

    // Number of publications of a given institution on the various venues
    @GetMapping("/institution/venues")
    public ResponseEntity<ResponseWrapper<Collection<Map<String, Object>>>> institutionVenues(
        @RequestParam(name = "institution", required = true) String institution
    ) {
        try {
            Collection<Map<String, Object>> a = institutionService.institutionVenues(institution);
            return ResponseEntity.status(HttpStatus.OK)
                    .body(new ResponseWrapper<>("Venues: ", a));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error computing venues: " + e.getMessage(), null));
        }
    }

    // Number of publications on a given venue by the various institutions
    @GetMapping("/venue/institutions")
    public ResponseEntity<ResponseWrapper<Collection<Map<String, Object>>>> venueInstitutions(
        @RequestParam(name = "venue", required = true) String venue
    ) {
        try {
            Collection<Map<String, Object>> a = venueService.venueInstitutions(venue);
            return ResponseEntity.status(HttpStatus.OK)
                    .body(new ResponseWrapper<>("Institutions: ", a));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error computing institutions: " + e.getMessage(), null));
        }
    }

    // Collaboration distance between two authors
    @GetMapping("/author/distance")
    public ResponseEntity<ResponseWrapper<Collection<Map<String, Object>>>> venueInstitutions(
        @RequestParam(name = "start", required = true) String start,
        @RequestParam(name = "end", required = true) String end
    ) {
        try {
            Collection<Map<String, Object>> a = authorService.distance(start, end);
            return ResponseEntity.status(HttpStatus.OK)
                    .body(new ResponseWrapper<>("Collaboration distance: ", a));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error computing collaboration distance: " + e.getMessage(), null));
        }
    }

    // Simple search author (given a string)
    // searches text in name only
    @GetMapping("/search/author")
    public ResponseEntity<ResponseWrapper<org.bson.Document>> searchAuthor(
        @RequestParam(name = "query", required = true) String query
    ) {
        try {
            org.bson.Document a = authorService.searchAuthor(query);
            return ResponseEntity.status(HttpStatus.OK)
                    .body(new ResponseWrapper<>("Search results:", a));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error searching authors: " + e.getMessage(), null));
        }
    }

    ///////////////////////////
    ////  CRUD OPERATIONS  ////
    ///////////////////////////
    
    // READ Insitution
    @GetMapping("/institution/{id}")
    public ResponseEntity<ResponseWrapper<InstitutionDTO>> getInstitution(
        @PathVariable String id) {
        try {
            InstitutionDTO a = institutionService.getInstitutionById(id);
            return ResponseEntity.status(HttpStatus.OK)
                    .body(new ResponseWrapper<>("Institution details:", a));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error getting institution: " + e.getMessage(), null));
        }
    }

    // READ Venue
    @GetMapping("/venue/{id}")
    public ResponseEntity<ResponseWrapper<VenueDTO>> getVenue(
        @PathVariable String id) {
        try {
            VenueDTO a = venueService.getVenueById(id);
            return ResponseEntity.status(HttpStatus.OK)
                    .body(new ResponseWrapper<>("Venue details:", a));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error getting venue: " + e.getMessage(), null));
        }
    }

    // Add new User
    @PostMapping("/user")
    public ResponseEntity<ResponseWrapper<UserDTO>> addUser(@RequestBody UserDTO userDTO) {
        try {
            UserDTO addedUser = userService.addUser(userDTO);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ResponseWrapper<>("User added successfully.", addedUser));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error adding user: " + e.getMessage(), null));
        }
    }

    // GET Paper by id
    @GetMapping("/paper/{id}")
    public ResponseEntity<ResponseWrapper<PaperDTO>> getPaperById(
        @PathVariable String id) {
        try {
            PaperDTO paper = paperService.getPaperById(id);
            return ResponseEntity.status(HttpStatus.OK)
                    .body(new ResponseWrapper<>("Paper details:", paper));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error getting paper: " + e.getMessage(), null));
        }
    }

    // GET Author's affiliations by author id
    @GetMapping("/author/{id}/affiliations")
    public ResponseEntity<ResponseWrapper<List<EmbeddedInstitutionDTO>>> getAuthorAffiliations(
        @PathVariable String id
    ) {
        try {
            List<EmbeddedInstitutionDTO> affiliations = authorService.getAuthorAffiliations(id);
            return ResponseEntity.status(HttpStatus.OK)
                    .body(new ResponseWrapper<>("Author affiliations:", affiliations));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error getting author affiliations: " + e.getMessage(), null));
        }
    }

    // GET cited papers by paper id (List<PaperPreviewDTO>)
    @GetMapping("/paper/{id}/citations")
    public ResponseEntity<ResponseWrapper<List<PaperPreviewDTO>>> getPaperCitations(
        @PathVariable String id) {
        try {
            List<PaperPreviewDTO> citations = paperService.getPaperCitations(id);
            return ResponseEntity.status(HttpStatus.OK)
                    .body(new ResponseWrapper<>("Cited papers:", citations));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error getting paper citations: " + e.getMessage(), null));
        }
    }

    // GET Authors :WROTE Paper by paper id (List<AuthorPreviewDTO>)
    @GetMapping("/paper/{id}/authors")
    public ResponseEntity<ResponseWrapper<List<EmbeddedAuthorDTO>>> getPaperAuthors(
        @PathVariable String id) {
        try {
            List<EmbeddedAuthorDTO> authors = paperService.getPaperAuthors(id);
            return ResponseEntity.status(HttpStatus.OK)
                    .body(new ResponseWrapper<>("Authors of the paper:", authors));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error getting paper authors: " + e.getMessage(), null));
        }
    }

    // GET total number of entities: Papers, Authors, Institutions, Venues, Users
    @GetMapping("/count")
    public ResponseEntity<ResponseWrapper<Map<String, Long>>> getTotalCounts() {
        try {
            Map<String, Long> counts = paperService.getTotalCounts();
            return ResponseEntity.status(HttpStatus.OK)
                    .body(new ResponseWrapper<>("Total counts of entities:", counts));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error getting total counts: " + e.getMessage(), null));
        }
    }

    // GET Institution details by id
    @GetMapping("/institution/{id}/counts")
    public ResponseEntity<ResponseWrapper<org.bson.Document>> getInstitutionCounts(
        @PathVariable String id) {
        try {
            org.bson.Document counts = institutionService.getInstitutionCounts(id);
            return ResponseEntity.status(HttpStatus.OK)
                    .body(new ResponseWrapper<>("Institution counts:", counts));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error getting institution details: " + e.getMessage(), null));
        }
    }

    // GET Institution's currently affiliated authors
    @GetMapping("/institution/{id}/authors")
    public ResponseEntity<ResponseWrapper<List<EmbeddedAuthorDTO>>> getInstitutionAuthors(
        @PathVariable String id) {
        try {
            List<EmbeddedAuthorDTO> authors = institutionService.getInstitutionAuthors(id);
            return ResponseEntity.status(HttpStatus.OK)
                    .body(new ResponseWrapper<>("Currently affiliated authors:", authors));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error getting institution authors: " + e.getMessage(), null));
        }
    }

    // GET Venue's total papers, citatinos and authors
    @GetMapping("/venue/{id}/counts")
    public ResponseEntity<ResponseWrapper<org.bson.Document>> getVenueCounts(
        @PathVariable String id) {
        try {
            org.bson.Document counts = venueService.getVenueCounts(id);
            return ResponseEntity.status(HttpStatus.OK)
                    .body(new ResponseWrapper<>("Venue counts:", counts));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error getting venue details: " + e.getMessage(), null));
        }
    }

    // GET Venue's published papers ordered by publication date
    @GetMapping("/venue/{id}/papers")
    public ResponseEntity<ResponseWrapper<List<PaperPreviewDTO>>> getVenuePapers(
        @PathVariable String id) {
        try {
            List<PaperPreviewDTO> papers = venueService.getVenuePapers(id);
            return ResponseEntity.status(HttpStatus.OK)
                    .body(new ResponseWrapper<>("Papers published in the venue:", papers));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error getting venue papers: " + e.getMessage(), null));
        }
    }

}
