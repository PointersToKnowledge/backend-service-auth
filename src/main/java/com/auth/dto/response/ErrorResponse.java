package com.auth.dto.response;

public class ErrorResponse {
    public String message; 

    public ErrorResponse() {}

    public ErrorResponse(String message){
        this.message = message; 
    }
}