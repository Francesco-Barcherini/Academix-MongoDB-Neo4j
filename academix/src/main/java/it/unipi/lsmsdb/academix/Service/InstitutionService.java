package it.unipi.lsmsdb.academix.Service;

import it.unipi.lsmsdb.academix.DTO.InstitutionDTO;
import it.unipi.lsmsdb.academix.Service.exception.AcademixServiceException;

public interface InstitutionService {
    InstitutionDTO addInstitution(InstitutionDTO institutionDTO) throws AcademixServiceException;

    InstitutionDTO getInstitutionById(String id) throws AcademixServiceException;

    InstitutionDTO updateInstitution(String id, InstitutionDTO institutionDTO) throws AcademixServiceException;

    void deleteInstitution(String id) throws AcademixServiceException;
}
