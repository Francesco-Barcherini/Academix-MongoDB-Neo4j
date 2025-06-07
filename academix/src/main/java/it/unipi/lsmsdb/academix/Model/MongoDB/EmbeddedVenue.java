package it.unipi.lsmsdb.academix.Model.MongoDB;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
@JsonInclude(JsonInclude.Include.NON_NULL)
@Data
@Document
@NoArgsConstructor
@AllArgsConstructor
public class EmbeddedVenue {
    @Id
    @JsonProperty("_id")
    private String id;
    private String name;
}
