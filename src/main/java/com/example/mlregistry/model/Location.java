package com.example.mlregistry.model;


import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Embeddable
public class Location {
    @Size(min = 5, max = 100) public String street;
    @Size(min = 2, max = 30) public String city;
    @Size(min = 2, max = 30) public String state;
    @Size(min = 2, max = 30) public String country;
    // accepte par exemple +7:00, -1:00, +05:30
    @Pattern(regexp = "[+-]((0?\\d|1[0-3]):[0-5]\\d|14:00)")
    public String timezone;
}
