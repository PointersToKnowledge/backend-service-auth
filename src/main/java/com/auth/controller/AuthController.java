package com.auth.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.auth.dto.request.LoginRequestDto;
import com.auth.dto.request.RegisterRequestDto;
import com.auth.dto.response.AuthResponse;
import com.auth.dto.response.IdResponse;
import com.auth.dto.response.SuccessResponse;
import com.auth.dto.response.ValidationResponse;
import com.auth.service.AuthService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);
    
    private final AuthService authService;
    
    public AuthController(AuthService authService) {
        this.authService = authService;
    }
    
    @PostMapping("/register")
    public ResponseEntity<IdResponse> register(@Valid @RequestBody RegisterRequestDto dto) {
        logger.debug("Register request received for username: {}", dto.username);
        IdResponse response = authService.register(dto);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequestDto dto) {
        logger.debug("Login request received for username: {}", dto.username);
        AuthResponse response = authService.login(dto);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/logout")
    public ResponseEntity<SuccessResponse> logout(@RequestHeader("Authorization") String authHeader) {
        logger.debug("Logout request received with Authorization header");
        String token = authHeader.replace("Bearer ", "");
        boolean success = authService.logout(token);
        return ResponseEntity.ok(new SuccessResponse(success));
    }
    
    @PostMapping("/validate")
    public ResponseEntity<ValidationResponse> validateToken(@RequestHeader("Authorization") String authHeader) {
        logger.debug("Token validation request received");
        String token = authHeader.replace("Bearer ", "");
        ValidationResponse response = authService.validateToken(token);
        return ResponseEntity.ok(response);
    }
}