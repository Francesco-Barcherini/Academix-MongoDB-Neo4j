package it.unipi.lsmsdb.academix.Repository.Neo4j;

import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.stereotype.Repository;

import it.unipi.lsmsdb.academix.Model.Neo4j.Venue;

@Repository
public interface VenueNeo4jRepository extends Neo4jRepository<Venue, String> {
}
