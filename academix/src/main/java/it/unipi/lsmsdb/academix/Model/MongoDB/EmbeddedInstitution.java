package it.unipi.lsmsdb.academix.Model.MongoDB;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
@JsonInclude(JsonInclude.Include.NON_NULL)
@Document
@AllArgsConstructor
@Data
public class EmbeddedInstitution {
    @Id
    private String id;
    private String name;
}
