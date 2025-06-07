package it.unipi.lsmsdb.academix.Model.MongoDB;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Data
@Document(collection = "Venues")
public class Venue {
    @Id
    @JsonProperty("_id")
    private String id;
    private String name;
    private String type;
    private String issn;
    private String publisher;
}
