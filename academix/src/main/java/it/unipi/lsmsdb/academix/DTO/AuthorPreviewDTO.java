package it.unipi.lsmsdb.academix.DTO;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuthorPreviewDTO {
    @JsonProperty("_id")
    String id;
    String name;
}
