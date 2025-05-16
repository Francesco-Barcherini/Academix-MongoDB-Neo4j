package it.unipi.lsmsdb.academix.Model.Neo4j;

import org.springframework.data.neo4j.core.schema.GeneratedValue;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Property;
import org.springframework.data.neo4j.core.schema.RelationshipProperties;
import org.springframework.data.neo4j.core.schema.TargetNode;

import lombok.Data;

@RelationshipProperties
@Data
public class Affiliation {
    @Id @GeneratedValue String id;

    @TargetNode
    private Institution institution;

    private Boolean isCurrent;
}
