package it.unipi.lsmsdb.academix.DTO;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.annotation.Id;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import it.unipi.lsmsdb.academix.Model.MongoDB.Settings; // ? 

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserDTO extends BaseDTO {
    @JsonProperty("_id")
    private String id;
    private String username;
    private String passwordHash;
    private String email;
    private String authorId;
    private Boolean isAdmin;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate registrationDate;
    private Settings settings;
    private List<String> follows;
    
    @JsonIgnore
    public String getRole() {
        if (isAdmin == null) {
            return "ROLE_USER";
        }
        return isAdmin ? "ROLE_ADMIN" : "ROLE_USER";
    }

}
