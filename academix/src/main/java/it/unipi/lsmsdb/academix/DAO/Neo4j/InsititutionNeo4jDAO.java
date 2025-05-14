package it.unipi.lsmsdb.academix.DAO.Neo4j;

import org.springframework.stereotype.Repository;

import it.unipi.lsmsdb.academix.DAO.exception.DAOException;
import it.unipi.lsmsdb.academix.DTO.InstitutionDTO;
import it.unipi.lsmsdb.academix.Model.Neo4j.Institution;
import it.unipi.lsmsdb.academix.Repository.Neo4j.InstitutionNeo4jRepository;

@Repository
public class InsititutionNeo4jDAO {

    InstitutionNeo4jRepository repo;
    public InsititutionNeo4jDAO(InstitutionNeo4jRepository repo) {
        this.repo = repo;
    }

    public Institution addInstitution(InstitutionDTO institutionDTO) throws DAOException {
        Institution institution = new Institution();
        institution.setId(institutionDTO.getId());
        institution.setName(institutionDTO.getName());
        try {
            return repo.save(institution);
        } catch (Exception e) {
            throw new DAOException("Error saving Neo4j institution: " + e.getMessage(), e);
        }
    }
}
