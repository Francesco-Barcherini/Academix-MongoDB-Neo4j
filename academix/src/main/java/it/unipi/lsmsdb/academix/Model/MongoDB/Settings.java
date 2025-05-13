package it.unipi.lsmsdb.academix.Model.MongoDB;

import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;

@Data
@Document
public class Settings {
    private String bgColor;
    private String textColor;
    private String fontFamily;
}
