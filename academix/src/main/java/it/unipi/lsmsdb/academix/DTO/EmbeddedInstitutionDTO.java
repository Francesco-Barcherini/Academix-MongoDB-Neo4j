package it.unipi.lsmsdb.academix.DTO;

import com.fasterxml.jackson.annotation.JsonIgnoreType;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import it.unipi.lsmsdb.academix.Model.MongoDB.EmbeddedInstitution;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class EmbeddedInstitutionDTO extends BaseDTO {
    @JsonProperty("_id")
    private String id;
    private String name;
    private Boolean isCurrent;

    public EmbeddedInstitutionDTO(EmbeddedInstitution institution) {
        this.id = institution.getId();
        this.name = institution.getName();
    }

    public EmbeddedInstitution toEmbeddedInstitution() {
        return new EmbeddedInstitution(id, name);
    }
}
