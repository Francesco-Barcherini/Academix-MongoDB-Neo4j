package it.unipi.lsmsdb.academix.Model.Neo4j;

import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
@Node
@JsonIgnoreProperties(ignoreUnknown = true)
public class Institution {
    @Id 
    @JsonProperty("_id")
    private String Id;
    
    private String name;
}
