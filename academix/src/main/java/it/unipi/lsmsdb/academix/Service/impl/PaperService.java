package it.unipi.lsmsdb.academix.Service.impl;

import java.lang.StackWalker.Option;
import java.util.ArrayList;
import java.util.Optional;

import org.springframework.stereotype.Service;

import it.unipi.lsmsdb.academix.DAO.MongoDB.PaperMongoDAO;
import it.unipi.lsmsdb.academix.DTO.PaperDTO;
import it.unipi.lsmsdb.academix.Model.MongoDB.Paper;

@Service
public class PaperService {

    private final PaperMongoDAO paperMongoDAO;

    public PaperService(PaperMongoDAO paperMongoDAO) {
        this.paperMongoDAO = paperMongoDAO;
    }

    public PaperDTO createPaper(PaperDTO paperDTO) {
        // Convert PaperDTO to Paper entity
        Paper paper = new Paper();
        paper.setId(paperDTO.getId());
        paper.setTitle(paperDTO.getTitle());
        //paper.setAuthors(paperDTO.getAuthors());
        // Save the paper using the DAO
        paperMongoDAO.savePaper(paper);
        // Return the saved paper as a DTO
        PaperDTO savedPaperDTO = new PaperDTO();
        savedPaperDTO.setId(paper.getId());
        savedPaperDTO.setTitle(paper.getTitle());
        //savedPaperDTO.setAuthors(paper.getAuthors());
        return savedPaperDTO;
    }

    public Optional<ArrayList<String>> getPaperAuthors(String id) {
        // Retrieve the paper by ID
        return paperMongoDAO.getPaperAuthorsById(id);
    }

}
