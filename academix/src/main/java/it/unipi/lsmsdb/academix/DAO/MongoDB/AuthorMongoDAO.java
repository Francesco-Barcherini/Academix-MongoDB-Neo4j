package it.unipi.lsmsdb.academix.DAO.MongoDB;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Repository;


import it.unipi.lsmsdb.academix.DAO.exception.DAOException;
import it.unipi.lsmsdb.academix.DTO.AuthorDTO;
import it.unipi.lsmsdb.academix.Model.MongoDB.Author;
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
}
