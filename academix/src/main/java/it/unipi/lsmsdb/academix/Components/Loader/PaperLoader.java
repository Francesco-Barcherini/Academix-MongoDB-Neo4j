package it.unipi.lsmsdb.academix.Components.Loader;

import java.io.InputStream;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import it.unipi.lsmsdb.academix.DTO.PaperDTO;
import it.unipi.lsmsdb.academix.Model.MongoDB.EmbeddedAuthor;
import it.unipi.lsmsdb.academix.Service.PaperService;
import lombok.AllArgsConstructor;

@Profile("load")
@Component
@AllArgsConstructor
public class PaperLoader implements CommandLineRunner {

    @Autowired
    private final PaperService paperService;
    @Autowired
    private final Neo4jClient neo4jClient;

    @Override
    public void run(String... args) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        InputStream inputStream = getClass().getResourceAsStream("/DataToLoad/papers_mongo_with_references.json");

        if (inputStream == null) {
            System.err.println("papers_mongo_with_references.json not found!");
            return;
        }

        List<PaperDTO> papers = mapper.readValue(inputStream, new TypeReference<>() {});
        System.out.println("Loaded " + papers.size() + " papers from JSON file.");

        // Insert papers in Neo4j











        int N = 1;
        for (PaperDTO dto : papers) {
            // paperService.addPaper(dto);
            // System.out.println("Inserted paper: " + dto.getTitle());

            // // Add the venue of the paper
            // if (dto.getVenue() != null) {
            //     paperService.addPaperVenue(dto.getId(), dto.getVenue().getId());
            //     System.out.println("Inserted paper-venue relationship: " + dto.getTitle() + " - " + dto.getVenue().getName());
            // }
            //System.out.println("Inserted paper: " + N + ": " + dto.getTitle());
            //N++;
            // Add the cited papers of the paper
            // if (dto.getReferences() != null) {
            //     for (String citedPaperId : dto.getReferences()) {
            //         paperService.addPaperCites(dto.getId(), citedPaperId);
            //         System.out.println(" Inserted paper-cited relationship: " + dto.getTitle() + " - " + citedPaperId);
            //     }
            // }

            // Add the authors of the paper
            if (dto.getAuthors() != null) {
                for (EmbeddedAuthor author : dto.getAuthors()) {
                    // List<String> from List<EmbeddedInstitution> affiliations
                    List<String> affiliations = author.getAffiliations().stream()
                            .map(a -> a.getId())
                            .toList();
                    paperService.addPaperAuthor(dto.getId(), author.getId(), affiliations);
                    System.out.println("Inserted paper-author relationship: " + dto.getTitle() + " - " + author.getName());
                }
            }
            System.out.println("Inserted paper: " + N++ + ": " + dto.getTitle());
        }
    
    // TODO load paper-authors
    }

}
