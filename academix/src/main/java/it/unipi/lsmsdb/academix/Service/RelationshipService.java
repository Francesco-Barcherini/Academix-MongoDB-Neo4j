package it.unipi.lsmsdb.academix.Service;

import it.unipi.lsmsdb.academix.Service.exception.AcademixServiceException;

public interface RelationshipService {
    public Boolean addPaperVenue(String paperId, String venueId) throws AcademixServiceException;
}
