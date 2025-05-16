package it.unipi.lsmsdb.academix.Model.Neo4j;

import java.util.Set;

import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.schema.Relationship;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Node
@AllArgsConstructor
@NoArgsConstructor
public class Venue {
    @Id 
    private String id;
    
    private String name;

    @Relationship(type = "PUBLISHED", direction = Relationship.Direction.OUTGOING)
    private Set<Paper> papers;

    public void published(Paper paper) {
        this.papers.add(paper);
    }
}
