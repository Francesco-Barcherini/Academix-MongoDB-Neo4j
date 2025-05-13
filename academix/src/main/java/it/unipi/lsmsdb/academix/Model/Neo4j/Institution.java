package it.unipi.lsmsdb.academix.Model.Neo4j;

import org.springframework.data.neo4j.core.schema.GeneratedValue;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;

import lombok.Data;

@Data
@Node
public class Institution {
    @Id @GeneratedValue private String Id;
    
    private String name;
}
