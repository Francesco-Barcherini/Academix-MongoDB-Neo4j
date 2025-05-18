package it.unipi.lsmsdb.academix.Controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import it.unipi.lsmsdb.academix.DTO.AuthorDTO;
import it.unipi.lsmsdb.academix.DTO.PaperDTO;
import it.unipi.lsmsdb.academix.DTO.ResponseWrapper;
import it.unipi.lsmsdb.academix.Model.MongoDB.Paper;
import it.unipi.lsmsdb.academix.Service.AuthorService;
import it.unipi.lsmsdb.academix.Service.PaperService;
import it.unipi.lsmsdb.academix.Service.exception.AcademixServiceException;
import lombok.AllArgsConstructor;

@RestController
@RequestMapping("/api/guest")
@AllArgsConstructor
public class GuestController {
    private final PaperService paperService;
    private final AuthorService authorService;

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
        @RequestParam(name = "years", required = false) Integer years
    ) {
        try {
            org.bson.Document a = paperService.rankTopics(years);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ResponseWrapper<>("Ranked topics:", a));
        } catch (AcademixServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseWrapper<>("Error computing rankings: " + e.getMessage(), null));
        }
    }

}
