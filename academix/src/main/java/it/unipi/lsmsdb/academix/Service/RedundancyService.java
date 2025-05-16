package it.unipi.lsmsdb.academix.Service;

import it.unipi.lsmsdb.academix.Service.exception.AcademixServiceException;

public interface RedundancyService {
    void updateNumCitations() throws AcademixServiceException;
}
