package com.auth.dto.request;

import jakarta.validation.constraints.NotNull;

public class RegisterRequestDto {
    @NotNull
    public String username;
    
    @NotNull
    public String password;
    
    public RegisterRequestDto() {}
    
    public RegisterRequestDto(String username, String password) {
        this.username = username;
        this.password = password;
    }
}