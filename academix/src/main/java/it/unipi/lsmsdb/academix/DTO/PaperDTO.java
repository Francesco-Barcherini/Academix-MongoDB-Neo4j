package it.unipi.lsmsdb.academix.DTO;

import java.time.LocalDate;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import it.unipi.lsmsdb.academix.Model.MongoDB.EmbeddedAuthor;
import it.unipi.lsmsdb.academix.Model.MongoDB.EmbeddedVenue;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PaperDTO extends BaseDTO {
    @JsonProperty("_id")
    private String id;

    private String doi;
    private String title;
    @JsonProperty("abstract")
    private String abstractText;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate pubDate;

    private Long numPages;
    private List<String> keyWords;
    private List<String> topics;

    private List<EmbeddedAuthorDTO> authors;
    private Long numCitations;
    private EmbeddedVenueDTO venue;
    private String link;

    private List<String> references;

    public List<EmbeddedAuthor> getAuthors() {
        return authors==null ? null : authors.stream().map(EmbeddedAuthorDTO::toEmbeddedAuthor).toList();
    }

    public EmbeddedVenue getVenue() {
        return venue==null ? null : venue.toEmbeddedVenue();
    }
}
