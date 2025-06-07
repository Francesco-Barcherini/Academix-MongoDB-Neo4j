package it.unipi.lsmsdb.academix.Model.MongoDB;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonFormat;

import it.unipi.lsmsdb.academix.DTO.PaperDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Document(collection = "Papers")
@AllArgsConstructor
@NoArgsConstructor
public class Paper {
    @Id
    @JsonProperty("_id")
    private String id;

    private String doi;
    private String title;
    private String abstractText;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate pubDate;

    private Long numPages;
    private List<String> keyWords;
    private List<String> topics;

    private List<EmbeddedAuthor> authors;
    private Long numCitations;
    private EmbeddedVenue venue;
    private String link;

    public Paper fromDTO(PaperDTO paperDTO) {
        this.id = paperDTO.getId();
        this.doi = paperDTO.getDoi();
        this.title = paperDTO.getTitle();
        this.abstractText = paperDTO.getAbstractText();
        this.pubDate = paperDTO.getPubDate();
        this.numPages = paperDTO.getNumPages();
        this.keyWords = paperDTO.getKeyWords();
        this.topics = paperDTO.getTopics();
        this.authors = paperDTO.getAuthors();
        this.venue = paperDTO.getVenue();
        this.link = paperDTO.getLink();
        return this;
    }
}
