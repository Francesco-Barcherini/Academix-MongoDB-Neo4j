package it.unipi.lsmsdb.academix.Model.Neo4j;

import java.time.LocalDateTime;
import java.util.Set;

import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.schema.Property;
import org.springframework.data.neo4j.core.schema.Relationship;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

@Data
@Node
public class User {
    @Id private String id;
    
    private String username;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lastNewsCheckTime;

    @Relationship(type = "FOLLOWS", direction = Relationship.Direction.OUTGOING)
    private Set<Author> followedAuthors;

    public void follows(Author author) {
        this.followedAuthors.add(author);
    }
}
