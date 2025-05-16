package it.unipi.lsmsdb.academix.DTO;

import com.fasterxml.jackson.annotation.JsonProperty;

import it.unipi.lsmsdb.academix.Model.MongoDB.EmbeddedVenue;
import lombok.Data;

@Data
public class EmbeddedVenueDTO extends BaseDTO {
    @JsonProperty("_id")
    private String id;
    private String name;
    public EmbeddedVenue toEmbeddedVenue() {
        return new EmbeddedVenue(id, name);
    }
}
