package it.unipi.lsmsdb.academix.DTO;

import java.time.LocalDate;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PaperPreviewDTO {
    @JsonProperty("_id")
    private String id;
    private String title;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate pubDate;
    private Long numCitations;
    private Boolean isCited;

    private List<AuthorPreviewDTO> authors;

    private EmbeddedVenueDTO venue;
}
