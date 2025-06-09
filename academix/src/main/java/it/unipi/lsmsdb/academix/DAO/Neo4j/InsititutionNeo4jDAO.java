package it.unipi.lsmsdb.academix.DAO.Neo4j;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import org.bson.Document;
import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.stereotype.Repository;

import it.unipi.lsmsdb.academix.DAO.exception.DAOException;
import it.unipi.lsmsdb.academix.DTO.EmbeddedAuthorDTO;
import it.unipi.lsmsdb.academix.DTO.EmbeddedInstitutionDTO;
import it.unipi.lsmsdb.academix.DTO.InstitutionDTO;
import it.unipi.lsmsdb.academix.Model.Neo4j.Institution;
import it.unipi.lsmsdb.academix.Repository.Neo4j.InstitutionNeo4jRepository;
import lombok.AllArgsConstructor;

@Repository
@AllArgsConstructor
public class InsititutionNeo4jDAO {

    InstitutionNeo4jRepository repo;
    Neo4jClient neo4jClient;

    public Institution addInstitution(InstitutionDTO institutionDTO) throws DAOException {
        Institution institution = new Institution();
        institution.setId(institutionDTO.getId());
        institution.setName(institutionDTO.getName());
        try {
            return repo.save(institution);
        } catch (Exception e) {
            throw new DAOException("Error saving Neo4j institution: " + e.getMessage(), e);
        }
    }

    public void updateInstitution(InstitutionDTO institutionUpdatedDTO) throws DAOException {
        String query = "MATCH (i:Institution {id: $id}) " +
                "SET i.name = $name";
        try {
            neo4jClient.query(query)
                    .bind(institutionUpdatedDTO.getId()).to("id")
                    .bind(institutionUpdatedDTO.getName()).to("name")
                    .run();
        } catch (Exception e) {
            throw new DAOException("Error updating Neo4j institution: " + e.getMessage(), e);
        }
    }

    public void deleteInstitution(String id) throws DAOException {
        String query = "MATCH (i:Institution {id: $id}) " +
                "DETACH DELETE i";
        try {
            neo4jClient.query(query)
                    .bind(id).to("id")
                    .run();
        } catch (Exception e) {
            throw new DAOException("Error deleting Neo4j institution: " + e.getMessage(), e);
        }
    }

    public Collection<Map<String, Object>> institutionCollaborations(String institution) throws DAOException {
        String cypherQuery = 
            "MATCH (:Institution {id: $institution})<-[:AFFILIATED_TO {isCurrent: true}]-(:Author)-[:WROTE]->(p:Paper)<-[:WROTE]-(:Author)-[:AFFILIATED_TO {isCurrent: true}]->(i:Institution) " +
            "WHERE i.id <> $institution " +
            "WITH DISTINCT p, i " +
            "RETURN i.name AS name, i.id AS id, count(*) AS publications " +
            "ORDER BY publications DESC";

        try {
            return neo4jClient.query(cypherQuery)
                    .bind(institution).to("institution")
                    .fetch()
                    .all();

        } catch (Exception e) {
            e.printStackTrace();
            throw new DAOException("Error computing collaborations: " + e.getMessage(), e);
        }
    }

    public Collection<Map<String, Object>> institutionVenues(String institution) throws DAOException {
        String cypherQuery = 
            "MATCH (:Institution {id: $institution})<-[:AFFILIATED_TO {isCurrent: true}]-(:Author)-[:WROTE]->(p:Paper) " +
            "WITH DISTINCT p AS paper " +
            "MATCH (paper)<-[:PUBLISHED]-(v:Venue) " +
            "RETURN v.name AS name, v.id AS id, count(*) AS publications " +
            "ORDER BY publications DESC";

        try {
            return neo4jClient.query(cypherQuery)
                    .bind(institution).to("institution")
                    .fetch()
                    .all();

        } catch (Exception e) {
            e.printStackTrace();
            throw new DAOException("Error computing venues: " + e.getMessage(), e);
        }
    }

    public Document getInstitutionCounts(String id) throws DAOException {
        String query = "MATCH (i:Institution {id: $id}) " +
                "OPTIONAL MATCH (i)<-[:AFFILIATED_TO {isCurrent: true}]-(a:Author) " +
                "WITH i, count(a) AS currentAffiliations " +
                "OPTIONAL MATCH (i)<-[:AFFILIATED_TO]-(a2:Author)-[:WROTE]->(p:Paper) " +
                "WITH i, currentAffiliations, count(DISTINCT p) AS publications " +
                "OPTIONAL MATCH (i)<-[:AFFILIATED_TO]-(:Author)-[:WROTE]->(p2:Paper)<-[:CITES]-(c:Paper) " +
                "WITH i, currentAffiliations, publications, count(DISTINCT c) AS totalCitations " +
                "RETURN i.id AS id, i.name AS name, currentAffiliations, publications, totalCitations AS totalAffiliations";

        try {
            return neo4jClient.query(query)
                    .bind(id).to("id")
                    .fetchAs(Document.class)
                    .mappedBy((typeSystem, record) -> {
                        Document doc = new Document();
                        doc.put("id", record.get("id").asString());
                        doc.put("name", record.get("name").asString());
                        if (record.get("currentAffiliations") != null) {
                            doc.put("currentAffiliations", record.get("currentAffiliations").asInt());
                        } else {
                            doc.put("currentAffiliations", 0);
                        }
                        if (record.get("publications") != null) {
                            doc.put("publications", record.get("publications").asInt());
                        } else {
                            doc.put("publications", 0);
                        }
                        if (record.get("totalAffiliations") != null) {
                            doc.put("totalCitations", record.get("totalAffiliations").asInt());
                        } else {
                            doc.put("totalCitations", 0);
                        }
                        return doc;
                    })
                    .one()
                    .orElseThrow(() -> new DAOException("Institution not found with id: " + id));
        } catch (Exception e) {
            throw new DAOException("Error fetching institution counts: " + e.getMessage(), e);
        }
    }

    public List<EmbeddedAuthorDTO> getInstitutionAuthors(String id) throws DAOException {
        String query = "MATCH (i:Institution {id: $id})<-[:AFFILIATED_TO {isCurrent: true}]-(a:Author) " +
                "OPTIONAL MATCH (a)-[:AFFILIATED_TO {isCurrent: true}]->(otherInstitution:Institution) " +
                "RETURN a.id AS id, a.name AS name, COLLECT({id: otherInstitution.id, name: otherInstitution.name, isCurrent: true}) AS otherInstitutions";

        try {
            return neo4jClient.query(query)
                    .bind(id).to("id")
                    .fetchAs(EmbeddedAuthorDTO.class)
                    .mappedBy((typeSystem, record) -> {
                        EmbeddedAuthorDTO author = new EmbeddedAuthorDTO();
                        author.setId(record.get("id").asString());
                        author.setName(record.get("name").asString());
                        List<EmbeddedInstitutionDTO> otherInstitutions = record.get("otherInstitutions").asList(value -> {
                            return new EmbeddedInstitutionDTO(
                                    value.get("id").asString(),
                                    value.get("name").asString(),
                                    value.get("isCurrent") != null ? value.get("isCurrent").asBoolean() : true
                            );
                        });
                        author.setAffiliations(otherInstitutions);
                        return author;
                    })
                    .all()
                    .stream()
                    .toList();
        } catch (Exception e) {
            throw new DAOException("Error fetching institution authors: " + e.getMessage(), e);
        }
    }
}
        // For institution id get:
        // - id, name
        // - number of citations and publications and authors affiliated currently (aff.isCurrent = true)
        // - list of venues with number of publications
        // - list of currently affiliated authors (and thei other current affiliations)
        // - list of past author affiliations (and thei other current affiliations)
        // - list of published papers (id, title, pubDate, venue,)
        

