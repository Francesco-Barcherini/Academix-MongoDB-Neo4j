package it.unipi.lsmsdb.academix.DAO.Neo4j;

import java.util.Collection;
import java.util.Map;

import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.stereotype.Repository;

import it.unipi.lsmsdb.academix.DAO.exception.DAOException;
import it.unipi.lsmsdb.academix.DTO.VenueDTO;
import it.unipi.lsmsdb.academix.Model.Neo4j.Venue;
import it.unipi.lsmsdb.academix.Repository.Neo4j.VenueNeo4jRepository;
import lombok.AllArgsConstructor;

@Repository
@AllArgsConstructor
public class VenueNeo4jDAO {

    VenueNeo4jRepository repo;
    Neo4jClient neo4jClient;

    public Venue addVenue(VenueDTO venueDTO) throws DAOException {
        Venue venue = new Venue();
        venue.setId(venueDTO.getId());
        venue.setName(venueDTO.getName());
        try {
            return repo.save(venue);
        } catch (Exception e) {
            e.printStackTrace();
            throw new DAOException("Error saving Neo4j venue: " + e.getMessage(), e);
        }
    }

    public void updateVenue(VenueDTO venueUpdatedDTO) throws DAOException {
        // id, name
        String query = "MATCH (v:Venue {id: $id}) " +
                "SET v.name = $name";
        try {
            neo4jClient.query(query)
                    .bind(venueUpdatedDTO.getId()).to("id")
                    .bind(venueUpdatedDTO.getName()).to("name")
                    .run();
        } catch (Exception e) {
            throw new DAOException("Error updating Neo4j venue: " + e.getMessage(), e);
        }
    }

    public void deleteVenue(String id) {
        String query = "MATCH (v:Venue {id: $id}) " +
                "DETACH DELETE v";
        try {
            neo4jClient.query(query)
                    .bind(id).to("id")
                    .run();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public Collection<Map<String, Object>> venueInstitutions(String venue) throws DAOException {
        String cypherQuery = 
            "MATCH (:Venue {id: $venue})-[:PUBLISHED]->(p:Paper)<-[:WROTE]-(:Author)-[:AFFILIATED_TO {isCurrent: true}]->(i:Institution) " +
            "WITH DISTINCT p, i " +
            "RETURN i.name AS name, i.id AS id, count(*) AS publications " +
            "ORDER BY publications DESC";

        try {
            return neo4jClient.query(cypherQuery)
                    .bind(venue).to("venue")
                    .fetch()
                    .all();

        } catch (Exception e) {
            e.printStackTrace();
            throw new DAOException("Error computing institutions: " + e.getMessage(), e);
        }
    }
}
