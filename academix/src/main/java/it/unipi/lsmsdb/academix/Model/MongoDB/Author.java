package it.unipi.lsmsdb.academix.Model.MongoDB;

import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;

@Data
@Document(collection = "Authors")
public class Author {
    @Id
    private String id;
    private String orcid;
    private String name;

    private List<EmbeddedInstitution> currentAffiliations;
    private List<EmbeddedInstitution> pastAffiliations;
    private String biography;

    private List<EmbeddedPaper> papers;
}
