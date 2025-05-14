package it.unipi.lsmsdb.academix.Loader;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.unipi.lsmsdb.academix.Model.Neo4j.Institution;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Profile("load")
@Component
public class InstitutionJsonLoader implements CommandLineRunner {

    private final Neo4jClient neo4jClient;

    public InstitutionJsonLoader(Neo4jClient neo4jClient) {
        this.neo4jClient = neo4jClient;
    }

    @Override
    public void run(String... args) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        InputStream inputStream = getClass().getResourceAsStream("/DataToLoad/institutions_mongo.json");

        if (inputStream == null) {
            System.err.println("institutions_mongo.json not found!");
            return;
        }
        // JSON is [{"_id": "1", "name": "Institution 1"}, {...}]
        List<Object> institutions = mapper.readValue(inputStream, List.class);
        // save 1000 institutions at a time
        List<Object> institutionsToSave = new ArrayList<>();
        Integer N = 500;
        long totalTime = 0;
        System.out.println("Start load Institutions in Neo4j");

        for (int i = 0; i <= institutions.size()/N; i++) {
            // Save time of start
            long startTime = System.currentTimeMillis();
            institutionsToSave = institutions.subList(i * N, Math.min((i + 1) * N, institutions.size()));
            String cypherQuery = "UNWIND $institutions AS institution " +
                    "CREATE (i:Institution {id: institution._id, name: institution.name})";
            neo4jClient.query(cypherQuery)
                    .bindAll(Map.of("institutions", institutionsToSave))
                    .run();
            // Save time of end
            long endTime = System.currentTimeMillis();
            long elapsedTime = endTime - startTime;
            totalTime += (endTime - startTime);
            System.out.println("Saved " + (i+1)*N + " institutions. Slot: " + elapsedTime/1000 + "s, Total: " + totalTime/1000 + "s, RemainingTime: " + (institutions.size() - (i+1)*N)*elapsedTime/N/1000 + "s");
        }
        System.out.println("Finished loading institutions in Neo4j");
    }
}
