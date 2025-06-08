package it.unipi.lsmsdb.academix.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import org.bson.Document;

import it.unipi.lsmsdb.academix.DTO.EmbeddedAuthorDTO;
import it.unipi.lsmsdb.academix.DTO.InstitutionDTO;
import it.unipi.lsmsdb.academix.Service.exception.AcademixServiceException;

public interface InstitutionService {
    InstitutionDTO addInstitution(InstitutionDTO institutionDTO) throws AcademixServiceException;

    InstitutionDTO getInstitutionById(String id) throws AcademixServiceException;

    InstitutionDTO updateInstitution(String id, InstitutionDTO institutionDTO) throws AcademixServiceException;

    void deleteInstitution(String id) throws AcademixServiceException;
    
    Collection<Map<String, Object>> institutionCollaborations(String institution) throws AcademixServiceException;
    
    Collection<Map<String, Object>> institutionVenues(String institution) throws AcademixServiceException;

    //Document getInstitutionDetails(String id);

    Document getInstitutionCounts(String id) throws AcademixServiceException;

    List<EmbeddedAuthorDTO> getInstitutionAuthors(String id) throws AcademixServiceException;
}
