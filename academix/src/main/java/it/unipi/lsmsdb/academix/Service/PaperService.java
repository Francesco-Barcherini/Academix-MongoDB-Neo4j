package it.unipi.lsmsdb.academix.Service;

import org.springframework.stereotype.Service;

import it.unipi.lsmsdb.academix.DAO.MongoDB.PaperMongoDAO;
import it.unipi.lsmsdb.academix.DTO.PaperDTO;

@Service
public class PaperService {

    private final PaperMongoDAO paperMongoDAO;

    public PaperService(PaperMongoDAO paperMongoDAO) {
        this.paperMongoDAO = paperMongoDAO;
    }

    public void createPaper(PaperDTO paperDTO) {
        // Convert PaperDTO to Paper entity
        it.unipi.lsmsdb.academix.Model.MongoDB.Paper paper = new it.unipi.lsmsdb.academix.Model.MongoDB.Paper();
        paper.setId(paperDTO.getId());
        paper.setTitle(paperDTO.getTitle());
        // Save the paper using the DAO
        paperMongoDAO.savePaper(paper);
    }

}
