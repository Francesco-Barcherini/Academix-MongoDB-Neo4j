package it.unipi.lsmsdb.academix.Components.Loader;

import java.io.InputStream;
import java.util.List;
import java.util.Map;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import lombok.AllArgsConstructor;

@Profile("load")
@Component
@AllArgsConstructor
public class PaperAuthorLoader implements CommandLineRunner {
    private final Neo4jClient neo4jClient;

    @Override
    public void run(String... args) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        InputStream inputStreamPapers = getClass().getResourceAsStream("/DataToLoad/papers_mongo_with_references.json");
        InputStream inputStreamAuthors = getClass().getResourceAsStream("/DataToLoad/authors_mongo.json");
        if (inputStreamPapers == null || inputStreamAuthors == null) {
            System.err.println("papers_mongo_with_references.json or authors_mongo.json not found!");
            return;
        }

        List<Object> papers = mapper.readValue(inputStreamPapers, List.class);
        List<Object> authors = mapper.readValue(inputStreamAuthors, List.class);
        System.out.println("Loaded " + papers.size() + " papers and " + authors.size() + " authors from JSON files.");

        // Insert papers in Neo4j
        int batchSize = 500;
        for (int i = 0; i < papers.size(); i += batchSize) {
            List<Object> batch = papers.subList(i, Math.min(i + batchSize, papers.size()));
            // id, doi, title, pubDate
            String query = "UNWIND $papers AS paper "
                    + "CREATE (p:Paper {id: paper._id}) " +
                    "SET p.doi = paper.doi, p.title = paper.title, p.pubDate = date(paper.pubDate)";

            neo4jClient.query(query)
                    .bindAll(Map.of("papers", batch))
                    .run();

            System.out.println("CREATE papers: " + (i + batch.size()) + "/" + papers.size());
        }

        // Insert authors in Neo4j
        for (int i = 0; i < authors.size(); i += batchSize) {
            List<Object> batch = authors.subList(i, Math.min(i + batchSize, authors.size()));
            // id, name, orcid
            String query = "UNWIND $authors AS author "
                    + "CREATE (a:Author {id: author._id}) "
                    + "SET a.name = author.name, a.orcid = author.orcid";

            neo4jClient.query(query)
                    .bindAll(Map.of("authors", batch))
                    .run();

            System.out.println("CREATE authors: " + (i + batch.size()) + "/" + authors.size());
        }

        // Insert paper :CITES paper relationship
        for (int i = 0; i < papers.size(); i += batchSize) {
            List<Object> batch = papers.subList(i, Math.min(i + batchSize, papers.size()));
            String query = "UNWIND $papers AS paper "
                    + "MATCH (p:Paper {id: paper._id}) "
                    + "WITH p, paper.references AS refs "
                    + "WHERE refs IS NOT NULL AND size(refs) > 0 "
                    + "UNWIND refs AS citedPaperId "
                    + "MATCH (cited:Paper {id: citedPaperId}) "
                    + "CREATE (p)-[:CITES]->(cited)";
            int rel = neo4jClient.query(query)
                    .bindAll(Map.of("papers", batch))
                    .run()
                    .counters()
                    .relationshipsCreated();
            System.out.println("CREATE CITES relationship: " + rel + " relationships created");
            System.out.println("CREATE CITES relationship: " + (i + batch.size()) + "/" + papers.size());
        }

        // Insert Author :WROTE Paper relationship
        for (int i = 0; i < papers.size(); i += batchSize) {
            List<Object> batch = papers.subList(i, Math.min(i + batchSize, papers.size()));
            String query = "UNWIND $papers AS paper "
                    + "MATCH (p:Paper {id: paper._id}) "
                    + "WITH p, paper.authors AS authors "
                    + "WHERE authors IS NOT NULL AND size(authors) > 0 "
                    + "UNWIND authors AS author "
                    + "MATCH (a:Author {id: author._id}) "
                    + "CREATE (a)-[:WROTE]->(p)";
            int rel = neo4jClient.query(query)
                    .bindAll(Map.of("papers", batch))
                    .run().counters()
                    .relationshipsCreated();
            System.out.println("CREATE WROTE relationship: " + rel + " relationships created");
            System.out.println("CREATE WROTE relationship: " + (i + batch.size()) + "/" + papers.size());
        }

        // Insert Author :AFFILIATED_TO Institution relationship
        for (int i = 0; i < authors.size(); i += batchSize) {
            List<Object> batch = authors.subList(i, Math.min(i + batchSize, authors.size()));
            // current affiliations
            String queryCurrent = "UNWIND $authors AS author "
                    + "MATCH (a:Author {id: author._id}) "
                    + "WITH a, author.currentAffiliations AS currentAffiliations "
                    + "WHERE currentAffiliations IS NOT NULL AND size(currentAffiliations) > 0 "
                    + "UNWIND currentAffiliations AS institution "
                    + "MATCH (curr_i:Institution {id: institution._id}) "
                    + "CREATE (a)-[:AFFILIATED_TO {isCurrent: true}]->(curr_i)";

            int rel = neo4jClient.query(queryCurrent)
            .bindAll(Map.of("authors", batch))
            .run().counters().relationshipsCreated();

            // past affiliations
            String queryPast = "UNWIND $authors AS author "
                    + "MATCH (a:Author {id: author._id}) "
                    + "WITH a, author.pastAffiliations AS pastAffiliations "
                    + "WHERE pastAffiliations IS NOT NULL AND size(pastAffiliations) > 0 "
                    + "UNWIND pastAffiliations AS institution "
                    + "MATCH (past_i:Institution {id: institution._id}) "
                    + "CREATE (a)-[:AFFILIATED_TO {isCurrent: false}]->(past_i)";

            rel = neo4jClient.query(queryPast)
            .bindAll(Map.of("authors", batch))
            .run().counters().relationshipsCreated();

            System.out.println("CREATE AFFILIATED_TO relationship: " + rel + " relationships created");
            System.out.println("CREATE AFFILIATED_TO relationship: " + (i + batch.size()) + "/" + authors.size());
        }
            

        // Insert Venue :PUBLISHED Paper
        for (int i = 0; i < papers.size(); i += batchSize) {
            List<Object> batch = papers.subList(i, Math.min(i + batchSize, papers.size()));
            String query = "UNWIND $papers AS paper "
                    + "MATCH (p:Paper {id: paper._id}) "
                    + "WITH p, paper.venue AS venue "
                    + "WHERE venue IS NOT NULL "
                    + "MATCH (v:Venue {id: venue._id}) "
                    + "CREATE (v)-[:PUBLISHED]->(p)";
            int rel = neo4jClient.query(query)
                    .bindAll(Map.of("papers", batch))
                    .run().counters().relationshipsCreated();
            System.out.println("CREATE PUBLISHED relationship: " + rel + " relationships created");
            System.out.println("CREATE PUBLISHED relationship: " + (i + batch.size()) + "/" + papers.size());
        }

    }
}
