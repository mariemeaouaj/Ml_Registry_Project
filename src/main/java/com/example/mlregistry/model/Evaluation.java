package com.example.mlregistry.model;


import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "evaluations")
public class Evaluation {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    public UUID id;
    public String metric;
    @Column(name = "metric_value") // "value" est réservé dans H2
    public double value;
    public String datasetName;
    @Column(name = "comment_text", length = 500)
    public String comment;
    @ManyToOne(optional = false)
    public User author;
    @ManyToOne(optional = false)
    public MlModel model;
    public Instant publishDate;
}
