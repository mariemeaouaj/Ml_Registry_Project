package com.example.mlregistry.model;


import jakarta.persistence.*;
import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

// "MlModel" et non "Model" : Spring possède déjà une interface Model
@Entity
@Table(name = "models")
public class MlModel {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    public UUID id;
    public String name;
    @Column(length = 1000)
    public String description;
    public String framework;
    public String version;
    public String artifactUrl;
    public long downloads;
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "model_tags", joinColumns = @JoinColumn(name = "model_id"))
    @Column(name = "tag")
    public Set<String> tags = new LinkedHashSet<>();
    public Instant publishDate;
    @ManyToOne(optional = false)
    public User owner;
}
