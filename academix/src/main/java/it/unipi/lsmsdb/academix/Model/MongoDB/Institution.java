package it.unipi.lsmsdb.academix.Model.MongoDB;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Document(collection = "Institutions")
public class Institution {
    @Id
    private String id;
    private String name;
    private String description;
}
