package it.unipi.lsmsdb.academix.DAO.MongoDB;

import java.util.List;
import java.util.Optional;
import java.util.ArrayList;
import java.util.Arrays;
import java.time.Year;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.MongoExpression;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Repository;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationExpression;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.aggregation.ArithmeticOperators;
import org.springframework.data.mongodb.core.aggregation.ArrayOperators;
import org.springframework.data.mongodb.core.aggregation.ComparisonOperators;
import org.springframework.data.mongodb.core.aggregation.ObjectOperators;
import org.springframework.data.mongodb.core.aggregation.SetOperation;
import org.springframework.data.mongodb.core.aggregation.DateOperators;
import org.springframework.data.mongodb.core.aggregation.ConditionalOperators;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.query.TextCriteria;


import it.unipi.lsmsdb.academix.DAO.exception.DAOException;
import it.unipi.lsmsdb.academix.DTO.AuthorDTO;
import it.unipi.lsmsdb.academix.DTO.PaperDTO;
import it.unipi.lsmsdb.academix.Model.MongoDB.Author;
import it.unipi.lsmsdb.academix.Model.MongoDB.EmbeddedInstitution;
import it.unipi.lsmsdb.academix.Model.MongoDB.EmbeddedPaper;
import it.unipi.lsmsdb.academix.Model.MongoDB.Paper;
import it.unipi.lsmsdb.academix.Repository.MongoDB.AuthorMongoRepository;
import lombok.AllArgsConstructor;

@Repository
@AllArgsConstructor
public class AuthorMongoDAO {

    @Autowired
    private final AuthorMongoRepository repo;
    private final MongoTemplate mongoTemplate;

    @Autowired
    private final PaperMongoDAO paperMongoDAO;
    
    public Author addAuthor(Author author) throws DAOException {
        try {
            return repo.save(author);
        } catch (Exception e) {
            throw new DAOException("Error saving MongoDB author: " + e.getMessage(), e);
        }
    }

    public Author addAuthor(AuthorDTO authorDTO) throws DAOException {
        Author author = new Author();
        author.fromDTO(authorDTO);

        return addAuthor(author);
    }

    public Optional<Author> getAuthorById(String id) throws DAOException {
        try {
            return repo.findById(id);
        } catch (Exception e) {
            throw new DAOException("Error retrieving MongoDB author: " + e.getMessage(), e);
        }
    }

    public void addPaperToAuthor(String authorId, String paperId) throws DAOException {
        Author author = getAuthorById(authorId)
                .orElseThrow(() -> new DAOException("Author not found"));
        Paper paper = paperMongoDAO.getPaperById(paperId)
                .orElseThrow(() -> new DAOException("Paper not found"));

        try {
            addPaperToAuthor(author, paper);
        } catch (Exception e) {
            throw new DAOException("Error adding paper to author (id): " + e.getMessage(), e);
        }
    }

    public int addPaperToAuthor(Author author, Paper updatedPaper) throws DAOException {   
        EmbeddedPaper embeddedPaper = new EmbeddedPaper(updatedPaper.getId(), updatedPaper.getTitle(), updatedPaper.getPubDate(), updatedPaper.getNumCitations());
        if (author.getPapers() == null) {
            // Initialize the papers list if it's null
            author.setPapers(List.of(embeddedPaper));
        } else {
            // Check if the paper is already present in the author's list of papers
            boolean paperExists = author.getPapers().stream()
                    .anyMatch(existingPaper -> existingPaper.getId().equals(updatedPaper.getId()));

            if (paperExists) {
                // Remove the existing paper from the author's list and add the new one, in the same position in the list
                List<EmbeddedPaper> existingPapers = author.getPapers();
                int index = existingPapers.indexOf(existingPapers.stream()
                        .filter(existingPaper -> existingPaper.getId().equals(updatedPaper.getId()))
                        .findFirst()
                        .orElse(null));
                existingPapers.remove(index);
                existingPapers.add(index, embeddedPaper);
                author.setPapers(existingPapers);
            } else {
                // Add the new paper to the author's list
                List<EmbeddedPaper> existingPapers = author.getPapers();
                existingPapers.add(embeddedPaper);
                author.setPapers(existingPapers);
            }
        }


        try {
            // Save the updated author in MongoDB
            repo.save(author);
            return 1;
        } catch (Exception e) {
            throw new DAOException("Error saving MongoDB author: " + e.getMessage(), e);
        }
    }

    public long updateNumCitations(String paperId, Long numCitations) throws DAOException {
        try {
            Query query = new Query(Criteria.where("papers._id").is(paperId));
            Update update = new Update().set("papers.$.numCitations", numCitations);
            return  mongoTemplate.updateMulti(query, update, Author.class).getModifiedCount();
        } catch (Exception e) {
            throw new DAOException("Error updating number of citations: " + e.getMessage(), e);
        }
    }
    
    public org.bson.Document authorWitIndexes(String id, Integer years) throws DAOException {
        try {
            
            Aggregation aggregation = Aggregation.newAggregation(Author.class,
                Aggregation.match(
                    Criteria.where("_id").is(id)
                ),
                SetOperation
                    .set("citations.recent")
                    .toValueOf(
                        //ArrayOperators.SortArray
                        //    .sortArrayOf(
                        AggregationExpression.from( // Necessario in questa versione di spring
                            MongoExpression.create("$sortArray: { input: ?0, sortBy: -1}",
                                ArrayOperators.Reduce
                                    .arrayOf("papers")
                                    .withInitialValue(new ArrayList<>())
                                    .reduce(
                                        ArrayOperators.ConcatArrays
                                            .arrayOf("$$value")
                                            .concat(
                                                ConditionalOperators.Cond
                                                    .when(
                                                        ComparisonOperators.Gte
                                                            .valueOf(
                                                                DateOperators.Year.yearOf("$$this.pubDate")
                                                            )
                                                            .greaterThanEqualToValue( Year.now().getValue() - (years != null ? years : 5) )
                                                    )
                                                    .thenValueOf(
                                                        ObjectOperators.GetField
                                                            .getField("value")
                                                            .of(AggregationExpression.from(MongoExpression.create("value: [ \"$$this.numCitations\" ]")))
                                                    )
                                                    .otherwise(
                                                        new ArrayList<>()
                                                    )
                                            )
                                    )
                            )
                        //    )
                        //    .by( Sort.by("value").descending() )
                        )
                    )
                    .and()
                    .set("citations.allTime")
                    .toValueOf(
                        //ArrayOperators.SortArray 
                        //    .sortArrayOf(
                        AggregationExpression.from( // Necessario in questa versione di spring
                            MongoExpression.create("$sortArray: { input: ?0, sortBy: -1}",
                                ArrayOperators.Reduce
                                    .arrayOf("papers")
                                    .withInitialValue(new ArrayList<>())
                                    .reduce(
                                        ArrayOperators.ConcatArrays
                                            .arrayOf("$$value")
                                            .concat(
                                                ObjectOperators.GetField
                                                    .getField("value")
                                                    .of(AggregationExpression.from(MongoExpression.create("value: [ \"$$this.numCitations\" ]")))
                                            )
                                    )
                            )
                        //    )
                        //    .by( Sort.by("value").descending() )
                        )
                    ),
                SetOperation
                    .set("citations.recent")
                    .toValueOf(
                        ConditionalOperators.Cond
                            .when(
                                ComparisonOperators.Ne
                                    .valueOf("citations.recent")
                                    .notEqualToValue(new ArrayList<>())
                            )
                            .thenValueOf(
                                "citations.recent"
                            )
                            .otherwise(new ArrayList<>(Arrays.asList((Object)null)))
                    )
                    .and()
                    .set("citations.allTime")
                    .toValueOf(
                        ConditionalOperators.Cond
                            .when(
                                ComparisonOperators.Ne
                                    .valueOf("citations.allTime")
                                    .notEqualToValue(new ArrayList<>())
                            )
                            .thenValueOf(
                                "citations.allTime"
                            )
                            .otherwise(new ArrayList<>(Arrays.asList((Object)null)))
                    ),
                Aggregation.unwind(
                    "citations.allTime",
                    "index"
                ),
                Aggregation.group("_id")
                    .max(
                        ConditionalOperators.Cond
                            .when(
                                ComparisonOperators.Gte
                                    .valueOf("citations.allTime")
                                    .greaterThanEqualTo(
                                        ArithmeticOperators.Add
                                            .valueOf("index")
                                            .add(1)
                                    )
                            )
                            .thenValueOf(
                                ArithmeticOperators.Add
                                    .valueOf("index")
                                    .add(1)
                            )
                            .otherwise(0)
                    ).as("allTimehIndex")
                    .sum(
                        ConditionalOperators.Cond
                            .when(
                                ComparisonOperators.Gte
                                    .valueOf("citations.allTime")
                                    .greaterThanEqualToValue(10)
                            )
                            .then(
                                1
                            )
                            .otherwise(0)
                    ).as("allTimei10Index")
                    .sum("citations.allTime").as("allTimeTotalCitations")
                    .sum(
                        ConditionalOperators.Cond
                            .when(
                                AggregationExpression.from(MongoExpression.create("$ne: [ \"$citations.allTime\", null ]"))
                                //ComparisonOperators.Ne
                                //    .valueOf("citations.allTime")
                                //    .notEqualToValue(null)
                            )
                            .then(1)
                            .otherwise(0)
                    ).as("allTimeTotalPublications")
                    .first("$$ROOT").as("authorInfo")
                    .first("citations").as("citations"),
                SetOperation
                    .set("authorInfo.indexes.allTime.i10Index")
                    .toValueOf(ObjectOperators.getValueOf("allTimei10Index"))
                    .and()
                    .set("authorInfo.indexes.allTime.hIndex")
                    .toValueOf(ObjectOperators.getValueOf("allTimehIndex"))
                    .and()
                    .set("authorInfo.indexes.allTime.totalCitations")
                    .toValueOf(ObjectOperators.getValueOf("allTimeTotalCitations"))
                    .and()
                    .set("authorInfo.indexes.allTime.totalPublications")
                    .toValueOf(ObjectOperators.getValueOf("allTimeTotalPublications")),
                Aggregation.unwind(
                    "citations.recent",
                    "index"
                ),
                Aggregation.group("_id")
                    .max(
                        ConditionalOperators.Cond
                            .when(
                                ComparisonOperators.Gte
                                    .valueOf("citations.recent")
                                    .greaterThanEqualTo(
                                        ArithmeticOperators.Add
                                            .valueOf("index")
                                            .add(1)
                                    )
                            )
                            .thenValueOf(
                                ArithmeticOperators.Add
                                    .valueOf("index")
                                    .add(1)
                            )
                            .otherwise(0)
                    ).as("recenthIndex")
                    .sum(
                        ConditionalOperators.Cond
                            .when(
                                ComparisonOperators.Gte
                                    .valueOf("citations.recent")
                                    .greaterThanEqualToValue(10)
                            )
                            .then(
                                1
                            )
                            .otherwise(0)
                    ).as("recenti10Index")
                    .sum("citations.recent").as("recentTotalCitations")
                    .sum(
                        ConditionalOperators.Cond
                            .when(
                                AggregationExpression.from(MongoExpression.create("$ne: [ \"$citations.recent\", null ]"))
                                //ComparisonOperators.Ne
                                //    .valueOf("citations.recent")
                                //    .notEqualToValue((Object)"null")
                            )
                            .then(1)
                            .otherwise(0)
                    ).as("recentTotalPublications")
                    .first("authorInfo").as("authorInfo"),
                SetOperation
                    .set("authorInfo.indexes.recent.i10Index")
                    .toValueOf(ObjectOperators.getValueOf("recenti10Index"))
                    .and()
                    .set("authorInfo.indexes.recent.hIndex")
                    .toValueOf(ObjectOperators.getValueOf("recenthIndex"))
                    .and()
                    .set("authorInfo.indexes.recent.totalCitations")
                    .toValueOf(ObjectOperators.getValueOf("recentTotalCitations"))
                    .and()
                    .set("authorInfo.indexes.recent.totalPublications")
                    .toValueOf(ObjectOperators.getValueOf("recentTotalPublications")),
                Aggregation.replaceRoot("authorInfo"),
                Aggregation.project()
                    .andExclude("citations", "index")
            );

            AggregationResults results = mongoTemplate.aggregate(aggregation, Author.class, Author.class);
            //return results.getMappedResults();
            return results.getRawResults();

        } catch (Exception e) {
            throw new DAOException("Error running query: " + e.getMessage(), e);
        }
    }

    public org.bson.Document searchAuthor(String query) throws DAOException {
        try {
            
            Aggregation aggregation = Aggregation.newAggregation(Author.class,
                Aggregation.match(
                    TextCriteria
                        .forLanguage("en")
                        .caseSensitive(false)
                        .diacriticSensitive(false)
                        .matching(query)
                ),
                SetOperation
                    .set("textScore")
                    .toValueOf(AggregationExpression.from(MongoExpression.create("$meta: \"textScore\""))),
                //Aggregation.project(
                //    "name",
                //    "textScore"
                //),
                Aggregation.sort(
                    Sort.Direction.DESC,
                    "textScore"
                )
            );

            AggregationResults results = mongoTemplate.aggregate(aggregation, Author.class, Author.class);
            //return results.getMappedResults();
            return results.getRawResults();

        } catch (Exception e) {
            throw new DAOException("Error running query: " + e.getMessage(), e);
        }
    }

    public void updateAffiliations(String id, String name) throws DAOException {
        // The id of the institution could be the _id field in currentAffiliations or pastAffiliations arrays
        // in Authors collection

        // Update the currentAffiliations array
        Query queryCurrent = new Query(Criteria.where("currentAffiliations._id").is(id));
        Update updateCurrent = new Update()
                .set("currentAffiliations.$.name", name);  

        // Update the pastAffiliations array
        Query queryPast = new Query(Criteria.where("pastAffiliations._id").is(id));
        Update updatePast = new Update()
                .set("pastAffiliations.$.name", name);

        try {
            // Update the currentAffiliations array
            mongoTemplate.updateMulti(queryCurrent, updateCurrent, Author.class);
            // Update the pastAffiliations array
            mongoTemplate.updateMulti(queryPast, updatePast, Author.class);
        } catch (Exception e) {
            throw new DAOException("Error updating affiliations: " + e.getMessage(), e);
        }
    }

    public void removeAffiliations(String id) throws DAOException {
        // The id of the institution could be the _id field in currentAffiliations or pastAffiliations arrays
        // in Authors collection

        // Update the currentAffiliations array
        Query queryCurrent = new Query(Criteria.where("currentAffiliations._id").is(id));
        Update updateCurrent = new Update().pull("currentAffiliations", new Query(Criteria.where("_id").is(id)));

        // Update the pastAffiliations array
        Query queryPast = new Query(Criteria.where("pastAffiliations._id").is(id));
        Update updatePast = new Update().pull("pastAffiliations", new Query(Criteria.where("_id").is(id)));
        try {
            // Update the currentAffiliations array
            mongoTemplate.updateMulti(queryCurrent, updateCurrent, Author.class);
            // Update the pastAffiliations array
            mongoTemplate.updateMulti(queryPast, updatePast, Author.class);
        } catch (Exception e) {
            throw new DAOException("Error removing affiliations: " + e.getMessage(), e);
        }
    }

    public void updatePapers(String id, PaperDTO updatedPaperDTO) throws DAOException {
        // Update the title, pubDate of the papers whose id in the array Authors.papers 
        // is equal to the id passed as parameter
        Query query = new Query(Criteria.where("papers._id").is(id));
        Update update = new Update()
                .set("papers.$.title", updatedPaperDTO.getTitle())
                .set("papers.$.pubDate", updatedPaperDTO.getPubDate());
        try {
            mongoTemplate.updateMulti(query, update, Author.class);
        } catch (Exception e) {
            throw new DAOException("Error updating papers: " + e.getMessage(), e);
        }
    }

    public void removePapers(String id) throws DAOException {
        // Remove the paper whose id in the array Authors.papers is equal to the id passed as parameter
        Query query = new Query(Criteria.where("papers._id").is(id));
        Update update = new Update().pull("papers", new Query(Criteria.where("_id").is(id)));
        try {
            mongoTemplate.updateMulti(query, update, Author.class);
        } catch (Exception e) {
            throw new DAOException("Error removing papers: " + e.getMessage(), e);
        }
    }

    public Author updateAuthor(String id, AuthorDTO authorDTO) throws DAOException {
        try {
            Author author = getAuthorById(id)
                    .orElseThrow(() -> new DAOException("Author not found"));

            // Update orcid, name, biography
            author.setOrcid(authorDTO.getOrcid());
            author.setName(authorDTO.getName());
            author.setBiography(authorDTO.getBiography());

            return repo.save(author);
        } catch (Exception e) {
            throw new DAOException("Error updating author: " + e.getMessage(), e);
        }
    }

    public void deleteAuthor(String id) throws DAOException {
        try {
            repo.deleteById(id);
        } catch (Exception e) {
            throw new DAOException("Error deleting author: " + e.getMessage(), e);
        }
    }

    public void updateAuthorAffiliation(String authorId, String institutionId, Boolean isCurrent) throws DAOException {
        // if isCurrent and institution not in currentAffiliations: set institution in currentAffiliations and unset in PastAffiliations
        // if !isCurent and institution not in pastAffiliations: set institution in pastAffiliations and unset in PastAffiliations
        try {
            Author author = getAuthorById(authorId)
                    .orElseThrow(() -> new DAOException("Author not found"));
            if (author.getCurrentAffiliations() == null) {
                author.setCurrentAffiliations(new ArrayList<>());
            }

            if (author.getPastAffiliations() == null) {
                author.setPastAffiliations(new ArrayList<>());
            }
            // Check if the institution is already in currentAffiliations
            boolean existsInCurrent = author.getCurrentAffiliations().stream()
                    .anyMatch(affiliation -> affiliation.getId().equals(institutionId));
            // Check if the institution is already in pastAffiliations
            boolean existsInPast = author.getPastAffiliations().stream()
                    .anyMatch(affiliation -> affiliation.getId().equals(institutionId));

            if (isCurrent) {
                // if not exists in past exception
                if (!existsInPast) {
                    throw new DAOException("Institution not found in past affiliations");
                }

                // unset from past
                // and add to current if not already present
                // get the pastAffiliation entry
                EmbeddedInstitution pastAffiliation = author.getPastAffiliations().stream()
                        .filter(affiliation -> affiliation.getId().equals(institutionId))
                        .findFirst()
                        .orElseThrow(() -> new DAOException("Institution not found in past affiliations"));
                // remove from pastAffiliations
                author.getPastAffiliations().remove(pastAffiliation);
                // add to currentAffiliations if not already present
                if (!existsInCurrent) {
                    author.getCurrentAffiliations().add(pastAffiliation);
                }
            } else {
                // if not exists in current exception
                if (!existsInCurrent) {
                    throw new DAOException("Institution not found in current affiliations");
                }

                // unset from current
                // and add to past if not already present
                // get the currentAffiliation entry
                EmbeddedInstitution currentAffiliation = author.getCurrentAffiliations().stream()
                        .filter(affiliation -> affiliation.getId().equals(institutionId))
                        .findFirst()
                        .orElseThrow(() -> new DAOException("Institution not found in current affiliations"));
                // remove from currentAffiliations
                author.getCurrentAffiliations().remove(currentAffiliation);
                // add to pastAffiliations if not already present
                if (!existsInPast) {
                    author.getPastAffiliations().add(currentAffiliation);
                }
            }
            // Save the updated author in MongoDB
            repo.save(author);
        } catch (Exception e) {
            throw new DAOException("Error updating author affiliation: " + e.getMessage(), e);
        }
    }

	public void deleteAuthorAffiliation(String authorId, String institutionId) throws DAOException {
		// remove either from currentAffiliations or pastAffiliations of author with id = authorId
        Query queryCurrent = new Query(Criteria.where("currentAffiliations._id").is(institutionId).and("_id").is(authorId));
        Update updateCurrent = new Update().pull("currentAffiliations", new Query(Criteria.where("_id").is(institutionId)));
        Query queryPast = new Query(Criteria.where("pastAffiliations._id").is(institutionId).and("_id").is(authorId));
        Update updatePast = new Update().pull("pastAffiliations", new Query(Criteria.where("_id").is(institutionId)));
        try {
            // Update the currentAffiliations array
            mongoTemplate.updateFirst(queryCurrent, updateCurrent, Author.class);
            // Update the pastAffiliations array
            mongoTemplate.updateFirst(queryPast, updatePast, Author.class);
        } catch (Exception e) {
            throw new DAOException("Error deleting author affiliation: " + e.getMessage(), e);
        }
	}
}
