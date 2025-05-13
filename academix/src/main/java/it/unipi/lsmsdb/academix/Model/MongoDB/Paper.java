package it.unipi.lsmsdb.academix.Model.MongoDB;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

@Data
@Document(collection = "Papers")
public class Paper {
    @Id
    private String id;

    private String doi;
    private String title;
    private String abstractText;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate pubDate;

    private Integer numPages;
    private List<String> keywords;
    private List<String> topics;

    private List<EmbeddedAuthor> authors;
    private Integer numCitations;
    private EmbeddedVenue venue;
    private String link;
}
