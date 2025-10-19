package com.auth.dto.response;

public class AuthResponse {
    public String token;
    public String username;
    public Long playerId;
    
    public AuthResponse() {}
    
    public AuthResponse(String token, String username, Long playerId) {
        this.token = token;
        this.username = username;
        this.playerId = playerId;
    }
}