package it.unipi.lsmsdb.academix.DTO;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

import it.unipi.lsmsdb.academix.Model.MongoDB.EmbeddedPaper;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EmbeddedPaperDTO extends BaseDTO {
    @JsonProperty("_id")
    private String id;
    private String title;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate pubDate;
    private Integer numCitations;

    public EmbeddedPaper toEmbeddedPaper() {
        return new EmbeddedPaper(id, title, pubDate, numCitations);
    }
}
