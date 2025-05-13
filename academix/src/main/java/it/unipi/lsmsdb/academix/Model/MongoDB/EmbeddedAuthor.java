package it.unipi.lsmsdb.academix.Model.MongoDB;

import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;

@Data
@Document
public class EmbeddedAuthor {
    @Id
    private String id;
    private String name;

    List<EmbeddedInstitution> affiliations;
}
