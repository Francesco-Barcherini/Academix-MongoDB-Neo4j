package it.unipi.lsmsdb.academix.DTO;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import it.unipi.lsmsdb.academix.Model.MongoDB.EmbeddedVenue;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class EmbeddedVenueDTO extends BaseDTO {
    @JsonProperty("_id")
    private String id;
    private String name;
    public EmbeddedVenue toEmbeddedVenue() {
        return new EmbeddedVenue(id, name);
    }
}
