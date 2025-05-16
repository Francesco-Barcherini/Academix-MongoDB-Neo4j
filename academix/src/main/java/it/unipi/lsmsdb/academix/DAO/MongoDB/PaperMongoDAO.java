package it.unipi.lsmsdb.academix.DAO.MongoDB;

import java.util.Optional;

import org.springframework.stereotype.Repository;

import it.unipi.lsmsdb.academix.DAO.exception.DAOException;
import it.unipi.lsmsdb.academix.DTO.PaperDTO;
import it.unipi.lsmsdb.academix.Model.MongoDB.Paper;
import it.unipi.lsmsdb.academix.Repository.MongoDB.PaperMongoRepository;
import lombok.AllArgsConstructor;

@Repository
@AllArgsConstructor
public class PaperMongoDAO {

    private final PaperMongoRepository repo;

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

}
