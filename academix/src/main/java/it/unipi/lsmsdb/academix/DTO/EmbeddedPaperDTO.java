package it.unipi.lsmsdb.academix.DTO;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import it.unipi.lsmsdb.academix.Model.MongoDB.EmbeddedPaper;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class EmbeddedPaperDTO extends BaseDTO {
    @JsonProperty("_id")
    private String id;
    private String title;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate pubDate;
    private Long numCitations;

    public EmbeddedPaper toEmbeddedPaper() {
        return new EmbeddedPaper(id, title, pubDate, numCitations);
    }
}
