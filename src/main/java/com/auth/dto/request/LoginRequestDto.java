package com.auth.dto.request; 

import jakarta.validation.constraints.NotNull; 

public class LoginRequestDto {
    @NotNull
    public String username; 

    @NotNull
    public String password;
    
    public LoginRequestDto() {}
    
    public LoginRequestDto(String username, String password) {
        this.username = username;
        this.password = password;
    }
}