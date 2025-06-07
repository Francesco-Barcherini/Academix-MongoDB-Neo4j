package it.unipi.lsmsdb.academix.Model.MongoDB;

import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
@JsonInclude(JsonInclude.Include.NON_NULL)
@Document
@AllArgsConstructor
@NoArgsConstructor
@Data
public class EmbeddedAuthor {
    @Id
    @JsonProperty("_id")
    private String id;
    private String name;

    List<EmbeddedInstitution> affiliations;

    public EmbeddedAuthor(Author author, List<Institution> affiliations) {
        this.id = author.getId();
        this.name = author.getName();
        this.affiliations = affiliations==null ? null : affiliations.stream()
                .map(institution -> new EmbeddedInstitution(institution.getId(), institution.getName()))
                .toList();
    }
}
