package it.unipi.lsmsdb.academix.DAO.MongoDB;

import java.util.Optional;

import org.springframework.stereotype.Repository;

import it.unipi.lsmsdb.academix.DAO.exception.DAOException;
import it.unipi.lsmsdb.academix.DTO.InstitutionDTO;
import it.unipi.lsmsdb.academix.Model.MongoDB.Institution;
import it.unipi.lsmsdb.academix.Repository.MongoDB.InstitutionMongoRepository;

@Repository
public class InstitutionMongoDAO {
    InstitutionMongoRepository repo;
    public InstitutionMongoDAO(InstitutionMongoRepository repo) {
        this.repo = repo;
    }

    public Institution addInstitution(InstitutionDTO institutionDTO) throws DAOException {
        Institution institution = new Institution();
        institution.setId(institutionDTO.getId());
        institution.setName(institutionDTO.getName());
        institution.setDescription(institutionDTO.getDescription());
        try {
            return repo.save(institution);
        } catch (Exception e) {
            throw new DAOException("Error saving Mongo institution: " + e.getMessage(), e);
        }
    }

    public Optional<Institution> getInstitutionById(String id) throws DAOException {
        try {
            return repo.findById(id);
        } catch (Exception e) {
            throw new DAOException("Error retrieving Mongo institution: " + e.getMessage(), e);
        }
    }

    public Institution updateInstitution(String id, InstitutionDTO institutionDTO) throws DAOException {
        try {
            Institution institution = repo.findById(id)
                    .orElseThrow(() -> new DAOException("Institution not found"));
            institution.setName(institutionDTO.getName());
            institution.setDescription(institutionDTO.getDescription());
            return repo.save(institution);
        } catch (Exception e) {
            throw new DAOException("Error updating Mongo institution: " + e.getMessage(), e);
        }
    }

    public void deleteInstitution(String id) throws DAOException {
        try {
            repo.deleteById(id);
        } catch (Exception e) {
            throw new DAOException("Error deleting Mongo institution: " + e.getMessage(), e);
        }
    }
}
