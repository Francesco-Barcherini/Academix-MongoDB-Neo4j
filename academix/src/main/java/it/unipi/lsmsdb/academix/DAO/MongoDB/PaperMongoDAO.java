package it.unipi.lsmsdb.academix.DAO.MongoDB;

import java.util.ArrayList;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import it.unipi.lsmsdb.academix.Model.MongoDB.Paper;
import it.unipi.lsmsdb.academix.Repository.MongoDB.PaperMongoRepository;

@Repository
public class PaperMongoDAO {

    private final PaperMongoRepository repo;

    public PaperMongoDAO(PaperMongoRepository repo) {
        this.repo = repo;
    }

    public void savePaper(Paper paper) {
        repo.save(paper);
    }

    public Paper getPaperById(String id) {
        return repo.findById(id).orElse(null);
    }

    public Optional<ArrayList<String>> getPaperAuthorsById(String id) {
        Paper paper = repo.findById(id).orElse(null);
        if (paper != null) {
            return Optional.empty();// Optional.of(paper.getAuthors());
        } else {
            return Optional.empty();
        }
    }

}
