package it.unipi.lsmsdb.academix.Model.Neo4j;

import java.util.Set;

import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.schema.Relationship;

import lombok.Data;

@Data
@Node
public class Venue {
    @Id
    private String id;
    
    private String name;

    @Relationship(type = "PUBLISHED", direction = Relationship.Direction.OUTGOING)
    private Set<Paper> papers;

    public void published(Paper paper) {
        this.papers.add(paper);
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
}
