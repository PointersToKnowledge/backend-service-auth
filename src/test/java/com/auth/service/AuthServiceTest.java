package com.auth.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.boot.test.context.SpringBootTest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.auth.dto.request.LoginRequestDto;
import com.auth.dto.request.RegisterRequestDto;
import com.auth.dto.response.AuthResponse;
import com.auth.dto.response.IdResponse;
import com.auth.dto.response.ValidationResponse;
import com.auth.exception.AuthException;
import com.auth.repository.InvalidatedTokenRepository;
import com.auth.repository.PlayerRepository;

@SpringBootTest
public class AuthServiceTest {

    @Mock
    private PlayerRepository playerRepository;
    
    @Mock
    private InvalidatedTokenRepository invalidatedTokenRepository;
    
    @Mock
    private JwtService jwtService;
    
    private AuthService authService;
    private ObjectMapper objectMapper;
    
    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
        objectMapper = new ObjectMapper();
        authService = new AuthService(playerRepository, invalidatedTokenRepository, jwtService, objectMapper);
    }
    
    
    @Test
    public void testRegister_Success() throws Exception {
        // Prepare test data
        RegisterRequestDto dto = new RegisterRequestDto("newuser", "password123");
        String successResponse = "{\"success\": true, \"id\": 42}";
        
        Map<String, Object> responseMap = new HashMap<>();
        responseMap.put("result", successResponse);
        
        // Mock repository response
        when(playerRepository.createPlayer(anyString(), anyString())).thenReturn(responseMap);
        
        // Call the method
        IdResponse response = authService.register(dto);
        
        // Verify response
        assertNotNull(response);
        assertEquals(42L, response.id);
    }
    
    @Test
    public void testRegister_Failure() throws Exception {
        // Prepare test data
        RegisterRequestDto dto = new RegisterRequestDto("existinguser", "password123");
        String failureResponse = "{\"success\": false, \"error\": \"Username already exists\"}";
        
        Map<String, Object> responseMap = new HashMap<>();
        responseMap.put("result", failureResponse);
        
        // Mock repository response
        when(playerRepository.createPlayer(anyString(), anyString())).thenReturn(responseMap);
        
        // Verify that AuthException is thrown
        AuthException exception = assertThrows(AuthException.class, () -> {
            authService.register(dto);
        });
        
        // Verify exception message
        assertEquals("Username already exists", exception.getMessage());
    }
    
    @Test
    public void testRegister_Exception() throws Exception {
        // Prepare test data
        RegisterRequestDto dto = new RegisterRequestDto("erroruser", "password123");
        
        // Mock repository to throw exception
        when(playerRepository.createPlayer(anyString(), anyString())).thenThrow(new RuntimeException("Database error"));
        
        // Verify that AuthException is thrown
        AuthException exception = assertThrows(AuthException.class, () -> {
            authService.register(dto);
        });
        
        // Verify exception message
        assertEquals("Failed to register player", exception.getMessage());
    }
    
    @Test
    public void testLogin_Success() throws Exception {
        // Prepare test data
        LoginRequestDto dto = new LoginRequestDto("validuser", "correctpassword");
        String successResponse = "{\"authenticated\": true, \"player_id\": 42}";
        
        Map<String, Object> responseMap = new HashMap<>();
        responseMap.put("result", successResponse);
        
        // Mock repository and service responses
        when(playerRepository.verifyPassword(anyString(), anyString())).thenReturn(responseMap);
        when(jwtService.generateToken(anyString(), any(Long.class))).thenReturn("fake.jwt.token");
        
        // Call the method
        AuthResponse response = authService.login(dto);
        
        // Verify response
        assertNotNull(response);
        assertEquals("fake.jwt.token", response.token);
        assertEquals("validuser", response.username);
        assertEquals(42L, response.playerId);
    }
    
    @Test
    public void testLogin_Failure() throws Exception {
        // Prepare test data
        LoginRequestDto dto = new LoginRequestDto("validuser", "wrongpassword");
        String failureResponse = "{\"authenticated\": false, \"reason\": \"Invalid password\"}";
        
        Map<String, Object> responseMap = new HashMap<>();
        responseMap.put("result", failureResponse);
        
        // Mock repository response
        when(playerRepository.verifyPassword(anyString(), anyString())).thenReturn(responseMap);
        
        // Verify that AuthException is thrown
        AuthException exception = assertThrows(AuthException.class, () -> {
            authService.login(dto);
        });
        
        // Verify exception message
        assertEquals("Invalid username or password", exception.getMessage());
    }
    
    @Test
    public void testLogin_Exception() throws Exception {
        // Prepare test data
        LoginRequestDto dto = new LoginRequestDto("erroruser", "password");
        
        // Mock repository to throw exception
        when(playerRepository.verifyPassword(anyString(), anyString())).thenThrow(new RuntimeException("Database error"));
        
        // Verify that AuthException is thrown
        AuthException exception = assertThrows(AuthException.class, () -> {
            authService.login(dto);
        });
        
        // Verify exception message
        assertEquals("Failed to process login", exception.getMessage());
    }
    
    @Test
    public void testLogout_Success() throws Exception {
        // Prepare test data
        String token = "valid.jwt.token";
        String tokenId = "token-id-123";
        String successResponse = "{\"success\": true}";
        
        Map<String, Object> responseMap = new HashMap<>();
        responseMap.put("result", successResponse);
        
        // Mock service and repository responses
        when(jwtService.extractTokenId(anyString())).thenReturn(tokenId);
        when(invalidatedTokenRepository.invalidateToken(anyString())).thenReturn(responseMap);
        
        // Call the method
        boolean result = authService.logout(token);
        
        // Verify result
        assertTrue(result);
    }
    
    @Test
    public void testLogout_Failure() throws Exception {
        // Prepare test data
        String token = "valid.jwt.token";
        String tokenId = "token-id-123";
        String failureResponse = "{\"success\": false}";
        
        Map<String, Object> responseMap = new HashMap<>();
        responseMap.put("result", failureResponse);
        
        // Mock service and repository responses
        when(jwtService.extractTokenId(anyString())).thenReturn(tokenId);
        when(invalidatedTokenRepository.invalidateToken(anyString())).thenReturn(responseMap);
        
        // Call the method
        boolean result = authService.logout(token);
        
        // Verify result
        assertFalse(result);
    }
    
    @Test
    public void testLogout_Exception() throws Exception {
        // Prepare test data
        String token = "error.jwt.token";
        
        // Mock service to throw exception
        when(jwtService.extractTokenId(anyString())).thenThrow(new RuntimeException("Token parsing error"));
        
        // Verify that AuthException is thrown
        AuthException exception = assertThrows(AuthException.class, () -> {
            authService.logout(token);
        });
        
        // Verify exception message
        assertEquals("Failed to logout", exception.getMessage());
    }
    
    @Test
    public void testValidateToken_Success() throws Exception {
        // Prepare test data
        String token = "valid.jwt.token";
        String tokenId = "token-id-123";
        String username = "validuser";
        Long playerId = 42L;
        String notInvalidatedResponse = "{\"invalidated\": false}";
        
        Map<String, Object> responseMap = new HashMap<>();
        responseMap.put("result", notInvalidatedResponse);
        
        // Mock service and repository responses
        when(jwtService.validateToken(anyString())).thenReturn(true);
        when(jwtService.extractTokenId(anyString())).thenReturn(tokenId);
        when(invalidatedTokenRepository.isTokenInvalidated(anyString())).thenReturn(responseMap);
        when(jwtService.extractUsername(anyString())).thenReturn(username);
        when(jwtService.extractPlayerId(anyString())).thenReturn(playerId);
        
        // Call the method
        ValidationResponse response = authService.validateToken(token);
        
        // Verify response
        assertNotNull(response);
        assertTrue(response.valid);
        assertEquals(username, response.username);
        assertEquals(playerId, response.playerId);
    }
    
    @Test
    public void testValidateToken_InvalidToken() throws Exception {
        // Prepare test data
        String token = "invalid.jwt.token";
        
        // Mock service response
        when(jwtService.validateToken(anyString())).thenReturn(false);
        
        // Call the method
        ValidationResponse response = authService.validateToken(token);
        
        // Verify response
        assertNotNull(response);
        assertFalse(response.valid);
        assertEquals(null, response.username);
        assertEquals(null, response.playerId);
    }
    
    @Test
    public void testValidateToken_TokenInvalidated() throws Exception {
        // Prepare test data
        String token = "valid.but.invalidated.token";
        String tokenId = "token-id-123";
        String invalidatedResponse = "{\"invalidated\": true}";
        
        Map<String, Object> responseMap = new HashMap<>();
        responseMap.put("result", invalidatedResponse);
        
        // Mock service and repository responses
        when(jwtService.validateToken(anyString())).thenReturn(true);
        when(jwtService.extractTokenId(anyString())).thenReturn(tokenId);
        when(invalidatedTokenRepository.isTokenInvalidated(anyString())).thenReturn(responseMap);
        
        // Call the method
        ValidationResponse response = authService.validateToken(token);
        
        // Verify response
        assertNotNull(response);
        assertFalse(response.valid);
        assertEquals(null, response.username);
        assertEquals(null, response.playerId);
    }
    
    @Test
    public void testValidateToken_Exception() throws Exception {
        // Prepare test data
        String token = "error.jwt.token";
        
        // Mock service to throw exception
        when(jwtService.validateToken(anyString())).thenThrow(new RuntimeException("Token parsing error"));
        
        // Call the method
        ValidationResponse response = authService.validateToken(token);
        
        // Verify response
        assertNotNull(response);
        assertFalse(response.valid);
        assertEquals(null, response.username);
        assertEquals(null, response.playerId);
    }
}