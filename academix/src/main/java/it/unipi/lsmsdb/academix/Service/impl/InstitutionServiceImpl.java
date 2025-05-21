package it.unipi.lsmsdb.academix.Service.impl;

import org.springframework.stereotype.Service;

import it.unipi.lsmsdb.academix.DAO.MongoDB.AuthorMongoDAO;
import it.unipi.lsmsdb.academix.DAO.MongoDB.InstitutionMongoDAO;
import it.unipi.lsmsdb.academix.DAO.MongoDB.PaperMongoDAO;
import it.unipi.lsmsdb.academix.DAO.Neo4j.InsititutionNeo4jDAO;
import it.unipi.lsmsdb.academix.DAO.exception.DAOException;
import it.unipi.lsmsdb.academix.DTO.InstitutionDTO;
import it.unipi.lsmsdb.academix.Model.MongoDB.Institution;
import it.unipi.lsmsdb.academix.Service.InstitutionService;
import it.unipi.lsmsdb.academix.Service.exception.AcademixServiceException;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class InstitutionServiceImpl implements InstitutionService {

    private final InstitutionMongoDAO institutionMongoDAO;
    private final InsititutionNeo4jDAO institutionNeo4jDAO;
    
    private final PaperMongoDAO paperMongoDAO;
    private final AuthorMongoDAO authorMongoDAO;

    private InstitutionDTO toInstitutionDTO(Institution institution) {
        InstitutionDTO institutionDTO = new InstitutionDTO();
        institutionDTO.setId(institution.getId());
        institutionDTO.setName(institution.getName());
        institutionDTO.setDescription(institution.getDescription());
        return institutionDTO;
    }

    @Override
    public InstitutionDTO addInstitution(InstitutionDTO institutionDTO) throws AcademixServiceException {
        try {
            Institution institution = institutionMongoDAO.addInstitution(institutionDTO);
            
            InstitutionDTO institutionCreatedDTO = toInstitutionDTO(institution);
            institutionNeo4jDAO.addInstitution(institutionCreatedDTO);
            return institutionCreatedDTO;
        } catch (DAOException e) {
            throw new AcademixServiceException("Error adding institution: " + e.getMessage(), e);
        }
    }

    @Override
    public InstitutionDTO getInstitutionById(String id) throws AcademixServiceException {
        try {
            Institution institution = institutionMongoDAO.getInstitutionById(id)
                    .orElseThrow(() -> new AcademixServiceException("Institution not found"));
            return toInstitutionDTO(institution);
        } catch (DAOException e) {
            throw new AcademixServiceException("Error retrieving institution: " + e.getMessage(), e);
        }
    }

    @Override
    public InstitutionDTO updateInstitution(String id, InstitutionDTO institutionDTO) throws AcademixServiceException {
        try {
            Institution institution = institutionMongoDAO.updateInstitution(id, institutionDTO);
            InstitutionDTO institutionUpdatedDTO = toInstitutionDTO(institution);
            institutionNeo4jDAO.updateInstitution(institutionUpdatedDTO);
            
            // Update Papers.authors.affiliations in MongoDB
            paperMongoDAO.updateAuthorsAffiliations(id, institutionDTO.getName());

            // Update Authors.affiliations in MongoDB
            authorMongoDAO.updateAffiliations(id, institutionDTO.getName());

            return institutionUpdatedDTO;
        } catch (DAOException e) {
            throw new AcademixServiceException("Error updating institution: " + e.getMessage(), e);
        }
    }

    @Override
    public void deleteInstitution(String id) throws AcademixServiceException {
        try {
            institutionMongoDAO.deleteInstitution(id);
            institutionNeo4jDAO.deleteInstitution(id);

            // Remove institution from Papers.authors.affiliations in MongoDB
            paperMongoDAO.removeAuthorsAffiliations(id);

            // Remove institution from Authors.affiliations in MongoDB
            authorMongoDAO.removeAffiliations(id);


        } catch (DAOException e) {
            throw new AcademixServiceException("Error deleting institution: " + e.getMessage(), e);
        }
    }
}
