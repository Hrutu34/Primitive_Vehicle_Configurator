package com.primitive.configurator.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "roles")
public class Role {
    @Id
    @Column(columnDefinition = "uuid")
    private String id = UUID.randomUUID().toString();

    @Column(unique = true, nullable = false)
    private String name;

    public Role() {}

    public Role(String name) { this.name = name; }

    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
