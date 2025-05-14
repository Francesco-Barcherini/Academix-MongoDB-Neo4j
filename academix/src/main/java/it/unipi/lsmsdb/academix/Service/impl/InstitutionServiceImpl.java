package it.unipi.lsmsdb.academix.Service.impl;

import org.springframework.stereotype.Service;

import it.unipi.lsmsdb.academix.DAO.MongoDB.InstitutionMongoDAO;
import it.unipi.lsmsdb.academix.DAO.Neo4j.InsititutionNeo4jDAO;
import it.unipi.lsmsdb.academix.DAO.exception.DAOException;
import it.unipi.lsmsdb.academix.DTO.InstitutionDTO;
import it.unipi.lsmsdb.academix.Model.MongoDB.Institution;
import it.unipi.lsmsdb.academix.Service.InstitutionService;
import it.unipi.lsmsdb.academix.Service.exception.AcademixServiceException;

@Service
public class InstitutionServiceImpl implements InstitutionService {

    private final InstitutionMongoDAO institutionMongoDAO;
    private final InsititutionNeo4jDAO institutionNeo4jDAO;
    public InstitutionServiceImpl(InstitutionMongoDAO institutionMongoDAO, InsititutionNeo4jDAO institutionNeo4jDAO) {
        this.institutionMongoDAO = institutionMongoDAO;
        this.institutionNeo4jDAO = institutionNeo4jDAO;
    }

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

}
