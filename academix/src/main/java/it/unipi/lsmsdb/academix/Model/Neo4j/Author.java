package it.unipi.lsmsdb.academix.Model.Neo4j;

import java.util.Set;

import org.springframework.data.annotation.Id;
import org.springframework.data.neo4j.core.schema.GeneratedValue;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.schema.Relationship;

import lombok.Data;

@Data
@Node
public class Author {
    @Id @GeneratedValue private String Id;
    
    private String orcid;
    private String name;

    @Relationship(type = "WROTE", direction = Relationship.Direction.OUTGOING)
    private Set<Paper> papers;

    @Relationship(type = "AFFILIATED_TO", direction = Relationship.Direction.OUTGOING)
    private Set<Affiliation> affiliations;

    public void wrote(Paper paper) {
        this.papers.add(paper);
    }
    public void affiliatedTo(Affiliation affiliation) {
        this.affiliations.add(affiliation);
    }
}
