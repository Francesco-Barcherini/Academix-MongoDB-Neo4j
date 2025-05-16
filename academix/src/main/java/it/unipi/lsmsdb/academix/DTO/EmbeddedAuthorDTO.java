package it.unipi.lsmsdb.academix.DTO;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import it.unipi.lsmsdb.academix.Model.MongoDB.EmbeddedAuthor;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EmbeddedAuthorDTO extends BaseDTO {
    @JsonProperty("_id")
    private String id;
    private String name;

    List<EmbeddedInstitutionDTO> affiliations;

    public EmbeddedAuthor toEmbeddedAuthor() {
        return new EmbeddedAuthor(id, name, affiliations.stream().map(EmbeddedInstitutionDTO::toEmbeddedInstitution).toList());
    }


}
