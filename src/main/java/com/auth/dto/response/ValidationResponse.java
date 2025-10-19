package com.auth.dto.response;

public class ValidationResponse {
    public boolean valid;
    public String username;
    public Long playerId;
    
    public ValidationResponse() {}
    
    public ValidationResponse(boolean valid, String username, Long playerId) {
        this.valid = valid;
        this.username = username;
        this.playerId = playerId;
    }
}