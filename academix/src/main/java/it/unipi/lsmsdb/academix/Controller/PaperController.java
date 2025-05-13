package it.unipi.lsmsdb.academix.Controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import it.unipi.lsmsdb.academix.DTO.PaperDTO;
import it.unipi.lsmsdb.academix.Service.impl.PaperService;
import lombok.RequiredArgsConstructor;

import java.util.ArrayList;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;



@RestController
@RequestMapping("/api/paper")
@RequiredArgsConstructor
public class PaperController {
    private final PaperService paperService;

    @GetMapping("/{id}/authors")
    public ResponseEntity<ArrayList<String>> getPaperAuthors(@PathVariable String id) {
        
        return paperService.getPaperAuthors(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }  

    // Post to create a Paper
    @PostMapping("/createPaper")
    public PaperDTO createPaper(@RequestBody PaperDTO paperDTO) {
        PaperDTO createdPaper = paperService.createPaper(paperDTO);
        return createdPaper;
    }
}
