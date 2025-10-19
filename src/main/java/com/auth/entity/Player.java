package com.auth.entity; 

import java.time.LocalDate;
 
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "players")
public class Player {
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id; 

    @Column(nullable = false, unique = true)
    public String username; 

    @Column(nullable = false)
    public String password; 

    @Column(nullable = false)
    public LocalDate createdAt; 

    @Column(nullable = false) 
    public LocalDate lastModified; 

    public Player() {}
}