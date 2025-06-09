package it.unipi.lsmsdb.academix.DAO.MongoDB;

import java.util.Optional;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.time.Year;

import org.springframework.data.mongodb.MongoExpression;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationExpression;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.aggregation.ArithmeticOperators;
import org.springframework.data.mongodb.core.aggregation.ArrayOperators;
import org.springframework.data.mongodb.core.aggregation.BooleanOperators;
import org.springframework.data.mongodb.core.aggregation.ComparisonOperators;
import org.springframework.data.mongodb.core.aggregation.ObjectOperators;
import org.springframework.data.mongodb.core.aggregation.SetOperation;
import org.springframework.data.mongodb.core.aggregation.SetOperators;
import org.springframework.data.mongodb.core.aggregation.StringOperators;
import org.springframework.data.mongodb.core.aggregation.DateOperators;
import org.springframework.data.mongodb.core.aggregation.VariableOperators;
import org.springframework.data.mongodb.core.aggregation.ConditionalOperators;
import org.bson.Document;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.TextCriteria;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.data.mongodb.util.aggregation.TestAggregationContext;
import org.springframework.stereotype.Repository;

import com.mongodb.BasicDBObject;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.UpdateOptions;
import com.mongodb.client.model.Updates;

import it.unipi.lsmsdb.academix.DAO.exception.DAOException;
import it.unipi.lsmsdb.academix.DTO.AuthorDTO;
import it.unipi.lsmsdb.academix.DTO.PaperDTO;
import it.unipi.lsmsdb.academix.Model.MongoDB.Paper;
import it.unipi.lsmsdb.academix.Repository.MongoDB.PaperMongoRepository;
import lombok.AllArgsConstructor;

@Repository
@AllArgsConstructor
public class PaperMongoDAO {

    private final PaperMongoRepository repo;
    private final MongoTemplate mongoTemplate;

    public Paper addPaper(Paper paper) throws DAOException {
        try {
            return repo.save(paper);
        } catch (Exception e) {
            throw new DAOException("Error saving MongoDB paper: " + e.getMessage(), e);
        }
    }

    public Paper addPaper(PaperDTO paperDTO) throws DAOException {
        Paper paper = new Paper();
        paper.fromDTO(paperDTO);

        return addPaper(paper);
    }

    public Optional<Paper> getPaperById(String id) throws DAOException {
        try {
            return repo.findById(id);
        } catch (Exception e) {
            throw new DAOException("Error retrieving paper: " + e.getMessage(), e);
        }
    }

    public long updateNumCitations(String paperId, Long numCitations) throws DAOException {
        try {
            Query query = new Query(Criteria.where("id").is(paperId));
            Update update = new Update().set("numCitations", numCitations);
            return mongoTemplate.updateFirst(query, update, Paper.class).getModifiedCount();
        } catch (Exception e) {
            throw new DAOException("Error updating number of citations: " + e.getMessage(), e);
        }
    }

    public org.bson.Document rankInstitutions(String topic, Integer years) throws DAOException {
        try {
            List<Criteria> filter = new ArrayList<Criteria>(); 

            if (topic != null) {
                filter.add(Criteria.where("topics").in(topic));
            }

            if (years != null) {
                filter.add(Criteria.expr(
                    ComparisonOperators.Gte
                        .valueOf(
                            DateOperators.Year.yearOf("pubDate")
                        )
                        .greaterThanEqualToValue( Year.now().getValue() - years )
                        //.greaterThanEqualTo(
                        //    ArithmeticOperators.Subtract
                        //        .valueOf(
                        //            DateOperators.Year.yearOf(
                        //                AggregationExpression.from(MongoExpression.create("$$NOW"))
                        //            )
                        //        )
                        //        .subtract(years)
                        //)
                ));
            }

            Aggregation aggregation = Aggregation.newAggregation(Paper.class,
                Aggregation.match(
                    filter.isEmpty() ? new Criteria() : new Criteria().andOperator(filter)
                ),
                SetOperation.set("institutions")
                    .toValueOf(
                        ArrayOperators.Reduce
                            .arrayOf(
                                VariableOperators.Map
                                    .itemsOf("authors")
                                    .as("author")
                                    .andApply(
                                        ObjectOperators.GetField.getField("affiliations").of("author")
                                    )
                            )
                            .withInitialValue(new ArrayList<>())
                            .reduce(
                                SetOperators.SetUnion
                                    .arrayAsSet("$$value")
                                    .union("$$this")
                            )
                    )
                    .and()
                    .set("numCitations")
                    .toValueOf(
                        ConditionalOperators
                            .ifNull("numCitations")
                            .then(0)
                    ),
                Aggregation.unwind(
                    "institutions", 
                    false
                ),
                Aggregation.group("institutions._id")
                    .first("institutions.name").as("name")
                    .sum("numCitations").as("totalCitations")
                    .avg("numCitations").as("avgCitations")
                    .count().as("publications")
                    .sum(
                        ConditionalOperators.Cond
                            .when(
                                ComparisonOperators.Gte
                                    .valueOf("numCitations")
                                    .greaterThanEqualToValue(1)
                            )
                            .then(1)
                            .otherwise(0)
                    ).as("citedPublications")
                    .sum(
                        ConditionalOperators.Cond
                            .when(
                                ComparisonOperators.Gte
                                    .valueOf("numCitations")
                                    .greaterThanEqualToValue(15)
                            )
                            .then(1)
                            .otherwise(0)
                    ).as("bigPublications")
                    .sum(
                        ConditionalOperators.Cond
                            .when(
                                ComparisonOperators.Gte
                                    .valueOf("numCitations")
                                    .greaterThanEqualToValue(100)
                            )
                            .then(1)
                            .otherwise(0)
                    ).as("hugePublications"),
                //Aggregation.match(
                //    Criteria.where("totalCitations").gte(1)
                //),
                Aggregation.project(
                    "_id",
                    "name",
                    "totalCitations",
                    "avgCitations",
                    "publications"
                )
                .and(
                    ArithmeticOperators.Add
                        .valueOf("citedPublications")
                        .add(
                            ArithmeticOperators.Multiply
                                .valueOf("bigPublications")
                                .multiplyBy(2)
                        )
                        .add(
                            ArithmeticOperators.Multiply
                                .valueOf("hugePublications")
                                .multiplyBy(7)
                        )
                ).as("score"),
                Aggregation.sort(
                    Sort.Direction.DESC,
                    "score",
                    "totalCitations",
                    "publications"
                )
            );

            AggregationResults results = mongoTemplate.aggregate(aggregation, Paper.class, Paper.class);
            //return results.getMappedResults();
            return results.getRawResults();

        } catch (Exception e) {
            throw new DAOException("Error running query: " + e.getMessage(), e);
        }
    }

    public org.bson.Document rankTopics(String topic, Integer years) throws DAOException {
        try {
            List<Criteria> filter = new ArrayList<Criteria>(); 

            if (years != null) {
                filter.add(
                    Criteria.expr(
                        ComparisonOperators.Gte
                            .valueOf(
                                DateOperators.Year.yearOf("pubDate")
                            )
                            .greaterThanEqualToValue( Year.now().getValue() - years )
                    )
                );
            }

            filter.add(
                Criteria.expr(
                    ArrayOperators.In
                        .arrayOf(
                            ConditionalOperators.IfNull
                                .ifNull(
                                    VariableOperators.Map
                                        .itemsOf(
                                            ArrayOperators.Reduce
                                                .arrayOf(
                                                    VariableOperators.Map
                                                        .itemsOf("authors")
                                                        .as("author")
                                                        .andApply(
                                                            ObjectOperators.GetField.getField("affiliations").of("author")
                                                        )
                                                )
                                                .withInitialValue(new ArrayList<>())
                                                .reduce(
                                                    SetOperators.SetUnion
                                                        .arrayAsSet("$$value")
                                                        .union("$$this")
                                                )
                                        )
                                        .as("affiliation")
                                        .andApply(
                                            ObjectOperators.GetField.getField("_id").of("affiliation")
                                        )
                                )
                                .then(new ArrayList<>())
                        )
                        .containsValue(topic)
                )
            );

            Aggregation aggregation = Aggregation.newAggregation(Paper.class,
                Aggregation.match(
                    filter.isEmpty() ? new Criteria() : new Criteria().andOperator(filter)
                ),
                Aggregation.project(
                    "_id",
                    "topics"
                ),
                Aggregation.unwind(
                    "topics", 
                    false
                ),
                Aggregation.group("topics")
                    .count().as("publications"),
                Aggregation.sort(
                    Sort.Direction.DESC,
                    "publications"
                )
            );

            AggregationResults results = mongoTemplate.aggregate(aggregation, Paper.class, Paper.class);
            //return results.getMappedResults();
            return results.getRawResults();

        } catch (Exception e) {
            throw new DAOException("Error running query: " + e.getMessage(), e);
        }
    }

    public org.bson.Document searchPaper(String query, String topic, String startDate, String endDate) throws DAOException {
        try {
            org.bson.Document filter = new org.bson.Document(); 

            if (topic != null) {
                filter.append("topics", Criteria.where("topics").in(topic).getCriteriaObject().get("topics"));
            }

            if (startDate != null && endDate != null) {
                filter.append(
                    "$expr",
                    BooleanOperators.And.and(
                        ComparisonOperators.Gte
                            .valueOf("pubDate")
                            .greaterThanEqualTo( DateOperators.DateFromString.fromString(startDate) ),
                        ComparisonOperators.Lte
                            .valueOf("pubDate")
                            .lessThanEqualTo( DateOperators.DateFromString.fromString(endDate) )
                    ).toDocument(TestAggregationContext.contextFor(Paper.class))
                );
            } else {
                if (startDate != null) {
                    filter.append(
                        "$expr",
                        ComparisonOperators.Gte
                            .valueOf("pubDate")
                            .greaterThanEqualTo( DateOperators.DateFromString.fromString(startDate) )
                            .toDocument(TestAggregationContext.contextFor(Paper.class))
                    );
                }
                if (endDate != null) {
                    filter.append(
                        "$expr",
                        ComparisonOperators.Lte
                            .valueOf("pubDate")
                            .lessThanEqualTo( DateOperators.DateFromString.fromString(endDate) )
                            .toDocument(TestAggregationContext.contextFor(Paper.class))
                    );
                }
            }

            filter.append(
                "$text",
                TextCriteria
                    .forLanguage("en")
                    .caseSensitive(false)
                    .diacriticSensitive(false)
                    .matching(query)
                    .getCriteriaObject().get("$text")
            );

            org.bson.Document match = new Document("$match", filter);
            
            Aggregation aggregation = Aggregation.newAggregation(Paper.class,
                Aggregation.stage(
                    match
                ),
                SetOperation
                    .set("textScore")
                    //.withValueOfExpression("$meta", "textScore")
                    .toValueOf(AggregationExpression.from(MongoExpression.create("$meta: \"textScore\"")))
                    .and()
                    .set("inTitle")
                    .toValueOf(
                        StringOperators.RegexMatch
                            .valueOf("title")
                            .regex(query)
                            .options("i")
                    ),
                //Aggregation.project(
                //    "title",
                //    "inTitle",
                //    "textScore"
                //),
                Aggregation.sort(
                    Sort.Direction.DESC,
                    "inTitle",
                    "textScore"
                )
            );

            AggregationResults results = mongoTemplate.aggregate(aggregation, Paper.class, Paper.class);
            //return results.getMappedResults();
            return results.getRawResults();

        } catch (Exception e) {
            throw new DAOException("Error running query: " + e.getMessage(), e);
        }
    }

    public void updateAuthorsAffiliations(String id, String name) throws DAOException {
        // Update the name of the institution whose id in the array Papers.authors.affiliations
        // is equal to the id passed as parameter

     try {
        UpdateOptions options = new UpdateOptions().arrayFilters(List.of(
            new Document("aff._id", id)
        ));

        mongoTemplate.getCollection("Papers")
            .updateMany(
                Filters.elemMatch("authors.affiliations", Filters.eq("_id", id)),
                Updates.set("authors.$[].affiliations.$[aff].name", name),
                options
            );
        } catch (Exception e) {
            throw new DAOException("Error updating authors affiliations: " + e.getMessage(), e);
        }
    }
    //

    public void removeAuthorsAffiliations(String id) throws DAOException {
        try {
            mongoTemplate.getCollection("Papers")
                .updateMany(
                    Filters.elemMatch("authors.affiliations", Filters.eq("_id", id)),
                    Updates.pull("authors.$[].affiliations", new Document("_id", id))
                );
        } catch (Exception e) {
            throw new DAOException("Error removing authors affiliations: " + e.getMessage(), e);
        }
    }

    public Paper updatePaper(String id, PaperDTO paperDTO) throws DAOException {
        try {
            Paper paper = repo.findById(id)
                .orElseThrow(() -> new DAOException("Paper not found"));

            paper.setDoi(paperDTO.getDoi());
            paper.setTitle(paperDTO.getTitle());
            paper.setAbstractText(paperDTO.getAbstractText());
            paper.setPubDate(paperDTO.getPubDate());
            paper.setNumPages(paperDTO.getNumPages());
            paper.setKeyWords(paperDTO.getKeyWords());
            paper.setTopics(paperDTO.getTopics());
            paper.setLink(paperDTO.getLink());
            return repo.save(paper);
        } catch (Exception e) {
            throw new DAOException("Error updating paper: " + e.getMessage(), e);
        }
    }

    public void updateVenues(String id, String name) throws DAOException {
        // Update the name of the venue whose id in the field Paper.venue
        // is equal to the id passed as parameter
        Query query = new Query(Criteria.where("venue._id").is(id));
        Update update = new Update().set("venue.name", name);
        try {
            mongoTemplate.updateMulti(query, update, Paper.class);
        } catch (Exception e) {
            throw new DAOException("Error updating venues: " + e.getMessage(), e);
        }
    }

    public void removeVenues(String id) throws DAOException {
        // Remove the venue whose id in the field Paper.venue
        // is equal to the id passed as parameter
        Query query = new Query(Criteria.where("venue._id").is(id));
        Update update = new Update().unset("venue");
        try {
            mongoTemplate.updateMulti(query, update, Paper.class);
        } catch (Exception e) {
            throw new DAOException("Error removing venues: " + e.getMessage(), e);
        }
    }

    public void deletePaper(String id) throws DAOException {
        try {
            repo.deleteById(id);
        } catch (Exception e) {
            throw new DAOException("Error deleting paper: " + e.getMessage(), e);
        }
    }

    public void updateAuthors(String id, AuthorDTO updatedAuthorDTO) throws DAOException {
        // update author.name in Papers.authors array
        Query query = new Query(Criteria.where("authors._id").is(id));
        Update update = new Update().set("authors.$.name", updatedAuthorDTO.getName());
        try {
            mongoTemplate.updateMulti(query, update, Paper.class);
        } catch (Exception e) {
            throw new DAOException("Error updating authors: " + e.getMessage(), e);
        }
    }

    public void removeAuthors(String id) throws DAOException {
        // Remove the author whose id in the field Paper.authors
        // is equal to the id passed as parameter
        Query query = new Query(Criteria.where("authors._id").is(id));
        Update update = new Update().pull("authors", new Query(Criteria.where("_id").is(id)));
        try {
            mongoTemplate.updateMulti(query, update, Paper.class);
        } catch (Exception e) {
            throw new DAOException("Error removing authors: " + e.getMessage(), e);
        }
    }

    public void removeAuthorAffiliation(String authorId, String institutionId) throws DAOException {
        // Remove the affiliation of the author whose id in the field Paper.authors.affiliations
        // is equal to the institutionId passed as parameter
        Query query = new Query(Criteria.where("authors._id").is(authorId)
            .and("authors.affiliations._id").is(institutionId));
        Update update = new Update().pull("authors.$.affiliations", new Query(Criteria.where("_id").is(institutionId)));
        try {
            mongoTemplate.updateMulti(query, update, Paper.class);
        } catch (Exception e) {
            throw new DAOException("Error removing author affiliation: " + e.getMessage(), e);
        }
    }

    public Map<String, Long> getTotalCounts() throws DAOException {
        // Get the total number of papers, authors, institutions, venues and users
        try {
            long papersCount = mongoTemplate.getCollection("Papers").countDocuments();
            long authorsCount = mongoTemplate.getCollection("Authors").countDocuments();
            long institutionsCount = mongoTemplate.getCollection("Institutions").countDocuments();
            long venuesCount = mongoTemplate.getCollection("Venues").countDocuments();
            long usersCount = mongoTemplate.getCollection("Users").countDocuments();

            return Map.of(
                "papers", papersCount,
                "authors", authorsCount,
                "institutions", institutionsCount,
                "venues", venuesCount,
                "users", usersCount
            );
        } catch (Exception e) {
            throw new DAOException("Error getting total counts: " + e.getMessage(), e);
        }
    }
}
