package it.unipi.lsmsdb.academix.Model.MongoDB;

import java.time.LocalDate;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

@Data
@Document
public class EmbeddedPaper {
    @Id
    private String id;
    private String name;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate pubDate;
    private Integer numCitations;
}
