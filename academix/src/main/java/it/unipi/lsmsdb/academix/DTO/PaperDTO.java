package it.unipi.lsmsdb.academix.DTO;

import java.util.ArrayList;

import com.fasterxml.jackson.annotation.JsonProperty;

public class PaperDTO extends BaseDTO {
    @JsonProperty("_id")
    private String id;
    private String name;
    private ArrayList<String> authors;

    @Override
    public String toString() {
        return "PaperDTO{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                '}';
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return name;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setTitle(String name) {
        this.name = name;
    }

    public ArrayList<String> getAuthors() {
        return authors;
    }
    public void setAuthors(ArrayList<String> authors) {
        this.authors = authors;
    }


    

}
