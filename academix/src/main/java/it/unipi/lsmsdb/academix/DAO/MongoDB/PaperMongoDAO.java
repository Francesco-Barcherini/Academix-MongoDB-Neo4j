package it.unipi.lsmsdb.academix.DAO.MongoDB;

import org.springframework.stereotype.Component;

import it.unipi.lsmsdb.academix.Model.MongoDB.Paper;
import it.unipi.lsmsdb.academix.Repository.MongoDB.PaperMongoRepository;

@Component
public class PaperMongoDAO {

    private final PaperMongoRepository repo;

    public PaperMongoDAO(PaperMongoRepository repo) {
        this.repo = repo;
    }

    public void savePaper(Paper paper) {
        repo.save(paper);
    }
}
