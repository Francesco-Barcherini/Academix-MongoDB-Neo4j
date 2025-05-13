package it.unipi.lsmsdb.academix.Repository.MongoDB;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import it.unipi.lsmsdb.academix.Model.MongoDB.Venue;

@Repository
public interface VenueMongoRepository extends MongoRepository<Venue, String> {
}