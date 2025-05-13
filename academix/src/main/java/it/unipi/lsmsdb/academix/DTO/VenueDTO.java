package it.unipi.lsmsdb.academix.DTO;

import com.fasterxml.jackson.annotation.JsonProperty;

public class VenueDTO extends BaseDTO {
    @JsonProperty("_id")
    private String id;
    private String name;
    private String type;
    private String issn;
    private String publisher;

    public VenueDTO() {
    }

    public VenueDTO(String id, String name, String type, String issn, String publisher) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.issn = issn;
        this.publisher = publisher;
    }

    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public String getType() {
        return type;
    }
    public void setType(String type) {
        this.type = type;
    }
    public String getIssn() {
        return issn;
    }
    public void setIssn(String issn) {
        this.issn = issn;
    }
    public String getPublisher() {
        return publisher;
    }
    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }

    @Override
    public String toString() {
        return "VenueDTO{" +
                ", idd='" + id + '\'' +
                ", name='" + name + '\'' +
                ", type='" + type + '\'' +
                ", issn='" + issn + '\'' +
                ", publisher='" + publisher + '\'' +
                '}';
    }
}
