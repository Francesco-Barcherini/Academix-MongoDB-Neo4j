package it.unipi.lsmsdb.academix.Model.Neo4j;

import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;

import lombok.Data;

@Data
@Node
public class Paper {
    @Id
    private String id;

    private String title;

}
