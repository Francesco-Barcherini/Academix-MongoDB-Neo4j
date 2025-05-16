package it.unipi.lsmsdb.academix.Service;

import java.util.List;

import it.unipi.lsmsdb.academix.DTO.PaperDTO;
import it.unipi.lsmsdb.academix.Service.exception.AcademixServiceException;

public interface PaperService {
    PaperDTO addPaper(PaperDTO paperDTO) throws AcademixServiceException;
    Integer addPaperVenue(String paperId, String venueId) throws AcademixServiceException;
    Integer addPaperCites(String paperId, String citedPaperId) throws AcademixServiceException;
    Integer addPaperAuthor(String paperId, String authorId, List<String> affiliations) throws AcademixServiceException;
}
