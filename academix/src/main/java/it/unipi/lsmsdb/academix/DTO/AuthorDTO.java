package it.unipi.lsmsdb.academix.DTO;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import it.unipi.lsmsdb.academix.Model.MongoDB.EmbeddedInstitution;
import it.unipi.lsmsdb.academix.Model.MongoDB.EmbeddedPaper;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AuthorDTO extends BaseDTO {
    @JsonProperty("_id")
    private String id;
    private String orcid;
    private String name;
    private String biography;

    private List<EmbeddedInstitutionDTO> currentAffiliations;
    private List<EmbeddedInstitutionDTO> pastAffiliations;
    private List<EmbeddedPaperDTO> papers;

    public List<EmbeddedInstitution> getCurrentAffiliations() {
        return currentAffiliations == null ? null : currentAffiliations.stream().map(EmbeddedInstitutionDTO::toEmbeddedInstitution).toList();
    }

    public List<EmbeddedInstitution> getPastAffiliations() {
        return pastAffiliations == null ? null : pastAffiliations.stream().map(EmbeddedInstitutionDTO::toEmbeddedInstitution).toList();
    }

    public List<EmbeddedPaper> getPapers() {
        return papers == null ? null : papers.stream().map(EmbeddedPaperDTO::toEmbeddedPaper).toList();
    }
}
