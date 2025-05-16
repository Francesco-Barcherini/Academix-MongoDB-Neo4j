package it.unipi.lsmsdb.academix.Model.MongoDB;

import org.springframework.data.mongodb.core.mapping.Document;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Document
public class Settings {
    private String bgColor;
    private String textColor;
    private String fontFamily;
}
