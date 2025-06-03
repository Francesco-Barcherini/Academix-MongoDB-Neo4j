package it.unipi.lsmsdb.academix.Service;

import java.util.List;

import it.unipi.lsmsdb.academix.DTO.PaperDTO;
import it.unipi.lsmsdb.academix.Service.exception.AcademixServiceException;

public interface PaperService {
    PaperDTO addPaper(PaperDTO paperDTO) throws AcademixServiceException;
    int addPaperVenue(String paperId, String venueId) throws AcademixServiceException;
    int addPaperCites(String paperId, String citedPaperId) throws AcademixServiceException;
    int addPaperAuthor(String paperId, String authorId, List<String> affiliations) throws AcademixServiceException;
    public org.bson.Document rankInstitutions(String topic, Integer years) throws AcademixServiceException;
    public org.bson.Document rankTopics(Integer years) throws AcademixServiceException;
    public org.bson.Document searchPaper(String query, String topic, String startDate, String endDate) throws AcademixServiceException;
    PaperDTO getPaperById(String id) throws AcademixServiceException;
    PaperDTO updatePaper(String id, PaperDTO paperDTO) throws AcademixServiceException;
    void deletePaper(String id) throws AcademixServiceException;
}
