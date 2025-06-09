package it.unipi.lsmsdb.academix.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import it.unipi.lsmsdb.academix.DTO.EmbeddedAuthorDTO;
import it.unipi.lsmsdb.academix.DTO.PaperDTO;
import it.unipi.lsmsdb.academix.DTO.PaperPreviewDTO;
import it.unipi.lsmsdb.academix.Service.exception.AcademixServiceException;

public interface PaperService {
    PaperDTO addPaper(PaperDTO paperDTO) throws AcademixServiceException;
    int addPaperVenue(String paperId, String venueId) throws AcademixServiceException;
    int addPaperCites(String paperId, String citedPaperId) throws AcademixServiceException;
    int addPaperAuthor(String paperId, String authorId, List<String> affiliations) throws AcademixServiceException;
    public org.bson.Document rankInstitutions(String topic, Integer years) throws AcademixServiceException;
    public org.bson.Document rankTopics(String institution, Integer years) throws AcademixServiceException;
    public org.bson.Document searchPaper(String query, String topic, String startDate, String endDate) throws AcademixServiceException;
    PaperDTO getPaperById(String id) throws AcademixServiceException;
    PaperDTO updatePaper(String id, PaperDTO paperDTO) throws AcademixServiceException;
    void deletePaper(String id) throws AcademixServiceException;
    void deletePaperVenue(String paperId, String venueId) throws AcademixServiceException;
    List<PaperPreviewDTO> getPaperCitations(String id) throws AcademixServiceException;
    void deletePaperCites(String paperId, String citedPaperId) throws AcademixServiceException;
    List<EmbeddedAuthorDTO> getPaperAuthors(String id) throws AcademixServiceException;
    void deletePaperAuthor(String paperId, String authorId) throws AcademixServiceException;
    public Collection<Map<String, Object>> suggestPaper(String paper) throws AcademixServiceException;
    public Collection<Map<String, Object>> suggestPaperPersonalized(String paper, String user) throws AcademixServiceException;
    public Collection<Map<String, Object>> news(String user, String since) throws AcademixServiceException;
    Map<String, Long> getTotalCounts() throws AcademixServiceException;
}
