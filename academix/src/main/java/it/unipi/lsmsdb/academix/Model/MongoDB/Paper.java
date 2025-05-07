package it.unipi.lsmsdb.academix.Model.MongoDB;

import java.util.ArrayList;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;

@Data
@Document(collection = "papers333")
public class Paper {
    @Id
    private String id;

    private String title;

    private ArrayList<String> authors;

}
