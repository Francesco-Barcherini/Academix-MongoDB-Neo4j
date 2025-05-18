package it.unipi.lsmsdb.academix.Service.impl;

import java.util.List;
import java.util.Map;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import it.unipi.lsmsdb.academix.DAO.MongoDB.AuthorMongoDAO;
import it.unipi.lsmsdb.academix.DAO.MongoDB.PaperMongoDAO;
import it.unipi.lsmsdb.academix.DAO.Neo4j.PaperNeo4jDAO;
import it.unipi.lsmsdb.academix.Service.RedundancyService;
import it.unipi.lsmsdb.academix.Service.exception.AcademixServiceException;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class RedundancyServiceImpl implements RedundancyService {

    @Autowired
    private final AuthorMongoDAO authorMongoDAO;
    @Autowired
    private final PaperMongoDAO paperMongoDAO;
    @Autowired
    private final PaperNeo4jDAO paperNeo4jDAO;

    @Override
    public void updateNumCitations() throws AcademixServiceException {
        try {
            Map<String, Long> citations = paperNeo4jDAO.getPapersCitations();
            int N = 1;
            for (Map.Entry<String, Long> entry : citations.entrySet()) {
                String paperId = entry.getKey();
                Long numCitations = entry.getValue();
                paperMongoDAO.updateNumCitations(paperId, numCitations);
                System.out.println("Updated paper " + N + ": " + paperId + " with " + numCitations + " citations");
                authorMongoDAO.updateNumCitations(paperId, numCitations);
                System.out.println("Updated Author");
                N++;
            }
        } catch (Exception e) {
            throw new AcademixServiceException("Error updating number of citations", e);
        }
    }

    void updatePaperAuthors() throws AcademixServiceException {
        try {
            List<Map<String,String>> paperAuthors = paperNeo4jDAO.getPapersAuthors();
            int N = 1;
            for (Map<String,String> entry : paperAuthors) {
                String paperId = entry.get("paperId");
                String authorId = entry.get("authorId");
                authorMongoDAO.addPaperToAuthor(authorId, paperId);
                System.out.println("Updated paper " + N + ": " + paperId + " with author " + authorId);
                N++;
            }
        } catch (Exception e) {
            throw new AcademixServiceException("Error updating authors", e);
        }
    }
}
