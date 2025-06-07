package it.unipi.lsmsdb.academix.Model.MongoDB;

import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import it.unipi.lsmsdb.academix.DTO.AuthorDTO;
import lombok.Data;
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Document(collection = "Authors")
public class Author {
    @Id
    @JsonProperty("_id")
    private String id;
    private String orcid;
    private String name;

    private List<EmbeddedInstitution> currentAffiliations;
    private List<EmbeddedInstitution> pastAffiliations;
    private String biography;

    private List<EmbeddedPaper> papers;

    public void fromDTO(AuthorDTO authorDTO) {
        this.id = authorDTO.getId();
        this.orcid = authorDTO.getOrcid();
        this.name = authorDTO.getName();
        this.biography = authorDTO.getBiography();
    }
}
