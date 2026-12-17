package com.example.mlregistry.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "users") // "user" est un mot réservé en SQL
public class User {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    public UUID id;
    public String title;
    public String firstName;
    public String lastName;
    @Column(unique = true, nullable = false)
    public String email;
    public String organization;
    public LocalDate dateOfBirth;
    public Instant registerDate;
    public String phone;
    public String picture;
    @Embedded
    public Location location;
}

