package it.unipi.lsmsdb.academix.Components.Loader;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import it.unipi.lsmsdb.academix.DTO.AuthorDTO;
import it.unipi.lsmsdb.academix.Model.MongoDB.EmbeddedInstitution;
import it.unipi.lsmsdb.academix.Service.AuthorService;
import lombok.AllArgsConstructor;

@Profile("load")
@Component
@AllArgsConstructor
public class AuthorsLoader implements CommandLineRunner {

    @Autowired
    private final AuthorService authorService;

    @Autowired
    private final Neo4jClient neo4jClient;

    @Override
    public void run(String... args) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        InputStream inputStream = getClass().getResourceAsStream("/DataToLoad/authors_mongo_with_redundancies.json");

        if (inputStream == null) {
            System.err.println("authors_mongo_with_redundancies.json not found!");
            return;
        }

        // List<AuthorDTO> authors = mapper.readValue(inputStream, new TypeReference<>() {});
        // System.out.println("Loaded " + authors.size() + " authors from JSON file.");
        // int N = 1;
        // for (AuthorDTO dto : authors) {
        //     authorService.addAuthor(dto);
        //     System.out.println("Inserted author: " + N + ": " + dto.getName());
        //     N++;
        // }

        // JSON is [{"_id": "1", "name": "author 1"}, {...}]
        List<AuthorDTO> authors = mapper.readValue(inputStream, new TypeReference<>() {});
        // // save 1000 authors at a time
        // System.out.println("Start load Authors in Neo4j: " + authors.size());

        // List<Object> authorsToSave = new ArrayList<>();
        // int N = 1000;
        // long totalTime = 0;
        // System.out.println("Start load authors in Neo4j");
        // System.out.println(authors.size()/N);

        // for (int i = 0; i <= authors.size()/N; i++) {
        //     // Save time of start
        //     System.out.println("Slot: " + i);
        //     long startTime = System.currentTimeMillis();
        //     authorsToSave = authors.subList(i * N, Math.min((i + 1) * N, authors.size()));
        //     String cypherQuery = "UNWIND $authors AS author " +
        //         "CREATE (a:Author {id: author._id})" +
        //         "SET a.orcid = author.orcid, a.name = author.name";
        //     int rows = neo4jClient.query(cypherQuery)
        //             .bindAll(Map.of("authors", authorsToSave))
        //             .run().counters()
        //             .nodesCreated();
        //     System.out.println("Inserted " + rows + " authors");
        //     // Save time of end
        //     long endTime = System.currentTimeMillis();
        //     long elapsedTime = endTime - startTime;
        //     totalTime += (endTime - startTime);
        //     System.out.println("Saved " + (i+1)*N + " authors. Slot: " + elapsedTime/1000 + "s, Total: " + totalTime/1000 + "s, RemainingTime: " + (authors.size() - (i+1)*N)*elapsedTime/N/1000 + "s");
        // }
        // System.out.println("Finished loading authors in Neo4j");

        // Save affiliations
        int N = 1;
        System.out.println("Start load affiliations");
        for (AuthorDTO dto : authors) {
            System.out.println(dto);

            if (dto.getCurrentAffiliations() != null) {
                for (EmbeddedInstitution institution : dto.getCurrentAffiliations()) {
                    authorService.addAuthorAffiliation(dto.getId(), institution.getId(), true);
                    System.out.println("Inserted affiliation: " + ": " + dto.getName() + "/" + dto.getId() + " - " + institution.getName() + "/" + institution.getId());
                }
            }

            if (dto.getPastAffiliations() != null) {
                for (EmbeddedInstitution institution : dto.getPastAffiliations()) {
                    authorService.addAuthorAffiliation(dto.getId(), institution.getId(), false);
                    System.out.println("Inserted affiliation: " + ": " + dto.getName() + "/" + dto.getId() + " - " + institution.getName() + "/" + institution.getId());
                }
            }

            System.out.println("Inserted author: " + N++);
        }
    }

}
