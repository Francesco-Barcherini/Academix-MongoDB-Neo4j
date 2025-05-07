package it.unipi.lsmsdb.academix.DTO;

import java.util.ArrayList;

import org.springframework.data.mongodb.core.mapping.Document;

@Document
public class PaperDTO extends BaseDTO {
    private String id;
    private String title;
    private ArrayList<String> authors;

    @Override
    public String toString() {
        return "PaperDTO{" +
                "id='" + id + '\'' +
                ", title='" + title + '\'' +
                '}';
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public ArrayList<String> getAuthors() {
        return authors;
    }
    public void setAuthors(ArrayList<String> authors) {
        this.authors = authors;
    }


    

}
