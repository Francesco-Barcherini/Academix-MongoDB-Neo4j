package it.unipi.lsmsdb.academix.Model.MongoDB;

import java.time.LocalDate;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Document
@AllArgsConstructor
@NoArgsConstructor
public class EmbeddedPaper {
    @Id
    private String id;
    private String title;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate pubDate;
    private Integer numCitations;
}
