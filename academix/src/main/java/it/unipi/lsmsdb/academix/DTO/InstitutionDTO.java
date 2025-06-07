package it.unipi.lsmsdb.academix.DTO;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class InstitutionDTO extends BaseDTO {
    @JsonProperty("_id")
    private String id;
    private String name;
    private String description;
}
