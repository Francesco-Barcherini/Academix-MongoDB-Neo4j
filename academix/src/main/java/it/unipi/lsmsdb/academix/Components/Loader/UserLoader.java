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

import it.unipi.lsmsdb.academix.DTO.PaperDTO;
import it.unipi.lsmsdb.academix.DTO.UserDTO;
import it.unipi.lsmsdb.academix.Model.MongoDB.EmbeddedInstitution;
import it.unipi.lsmsdb.academix.Service.UserService;
import lombok.AllArgsConstructor;

@Profile("load")
@Component
@AllArgsConstructor
public class UserLoader implements CommandLineRunner {

    @Autowired
    private final UserService userService;

    @Autowired
    private final Neo4jClient neo4jClient;

    @Override
    public void run(String... args) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        InputStream inputStream = getClass().getResourceAsStream("/DataToLoad/users_mongo.json");

        if (inputStream == null) {
            System.err.println("users_mongo.json not found!");
            return;
        }

        List<UserDTO> users = mapper.readValue(inputStream, new TypeReference<>() {
        });
        System.out.println("Loaded " + users.size() + " users from JSON file.");

        int N = 1;
        for (UserDTO dto : users) {
            userService.addUser(dto);

            int M = 0;
            // if (dto.getFollows() != null) {
            // for (String authorId : dto.getFollows()) {
            // M += userService.addFollow(dto.getId(), authorId);
            // }
            // }
            System.out.println("Inserted user: " + N + ": " + dto.getUsername() + ", with " + M + " follows");

            N++;
        }

        inputStream = getClass().getResourceAsStream("/DataToLoad/users_mongo.json");

        if (inputStream == null) {
            System.err.println("users_mongo.json not found!");
            return;
        }

        List<Object> usersJson = mapper.readValue(inputStream, List.class);
        int batchSize = 50;
        for (int i = 0; i < usersJson.size(); i += batchSize) {
            List<Object> batch = usersJson.subList(i, Math.min(i + batchSize, usersJson.size()));
            // id, doi, title, pubDate
            String query = "UNWIND $users AS user "
                    + "MATCH (u:User {id: user._id}) "
                    + "WITH u, user.follows AS followedAuthors "
                    + "WHERE followedAuthors IS NOT NULL AND size(followedAuthors) > 0 "
                    + "UNWIND followedAuthors AS authorId "
                    + "MATCH (a:Author {id: authorId}) "
                    + "CREATE (u)-[:FOLLOWS]->(a) ";
            int rel = neo4jClient.query(query)
                    .bindAll(Map.of("users", batch))
                    .run()
                    .counters()
                    .relationshipsCreated();
            System.out.println("CREATE CITES relationship: " + rel + " relationships created");
            System.out.println("CREATE CITES relationship: " + (i + batch.size()) + "/" + usersJson.size());
        }

    }

}
