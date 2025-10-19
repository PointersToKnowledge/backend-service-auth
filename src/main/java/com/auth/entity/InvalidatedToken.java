package com.auth.entity; 

import java.time.LocalDate;
 
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "invalidated_tokens")
public class InvalidatedToken {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, unique = true)
    public String tokenId;

    @Column(nullable = false)
    public LocalDate invalidatedAt;

    public InvalidatedToken() {}

    public InvalidatedToken(String tokenId) {
        this.tokenId = tokenId;
        this.invalidatedAt = LocalDate.now();
    }
}