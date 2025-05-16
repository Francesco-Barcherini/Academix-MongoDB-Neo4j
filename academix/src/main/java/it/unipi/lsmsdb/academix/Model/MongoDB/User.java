package it.unipi.lsmsdb.academix.Model.MongoDB;

import java.time.LocalDate;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Document(collection = "Users")
public class User {
    @Id
    private String id;
    private String username;
    private String passwordHash;
    private String email;
    private String authorId;
    private Boolean isAdmin;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate registrationDate;
    private Settings settings;
}
