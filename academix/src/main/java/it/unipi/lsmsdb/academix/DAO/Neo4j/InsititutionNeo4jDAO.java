package it.unipi.lsmsdb.academix.DAO.Neo4j;

import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.stereotype.Repository;

import it.unipi.lsmsdb.academix.DAO.exception.DAOException;
import it.unipi.lsmsdb.academix.DTO.InstitutionDTO;
import it.unipi.lsmsdb.academix.Model.Neo4j.Institution;
import it.unipi.lsmsdb.academix.Repository.Neo4j.InstitutionNeo4jRepository;
import lombok.AllArgsConstructor;

@Repository
@AllArgsConstructor
public class InsititutionNeo4jDAO {

    InstitutionNeo4jRepository repo;
    Neo4jClient neo4jClient;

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

    public void updateInstitution(InstitutionDTO institutionUpdatedDTO) throws DAOException {
        String query = "MATCH (i:Institution {id: $id}) " +
                "SET i.name = $name";
        try {
            neo4jClient.query(query)
                    .bind(institutionUpdatedDTO.getId()).to("id")
                    .bind(institutionUpdatedDTO.getName()).to("name")
                    .run();
        } catch (Exception e) {
            throw new DAOException("Error updating Neo4j institution: " + e.getMessage(), e);
        }
    }

    public void deleteInstitution(String id) throws DAOException {
        String query = "MATCH (i:Institution {id: $id}) " +
                "DETACH DELETE i";
        try {
            neo4jClient.query(query)
                    .bind(id).to("id")
                    .run();
        } catch (Exception e) {
            throw new DAOException("Error deleting Neo4j institution: " + e.getMessage(), e);
        }
    }
}
