package it.unipi.lsmsdb.academix.DTO;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import it.unipi.lsmsdb.academix.Model.MongoDB.EmbeddedAuthor;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class EmbeddedAuthorDTO extends BaseDTO {
    @JsonProperty("_id")
    private String id;
    private String name;

    List<EmbeddedInstitutionDTO> affiliations;

    public EmbeddedAuthor toEmbeddedAuthor() {
        return new EmbeddedAuthor(id, name, affiliations.stream().map(EmbeddedInstitutionDTO::toEmbeddedInstitution).toList());
    }

    public EmbeddedAuthorDTO(EmbeddedAuthor author) {
        this.id = author.getId();
        this.name = author.getName();
        this.affiliations = author.getAffiliations().stream()
                .map(EmbeddedInstitutionDTO::new)
                .toList();
    }

}
