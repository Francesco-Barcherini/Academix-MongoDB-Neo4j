package it.unipi.lsmsdb.academix.Model.Neo4j;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

import org.springframework.data.neo4j.core.schema.GeneratedValue;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.schema.Relationship;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

@Data
@Node
public class Paper {
    @Id @GeneratedValue private String id;
    
    private String doi;
    private String name;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate pubDate;

    @Relationship(type = "CITES", direction = Relationship.Direction.OUTGOING)
    private Set<Paper> citedPapers = new HashSet<>();

    public void cites(Paper paper) {
        this.citedPapers.add(paper);
    }
}
