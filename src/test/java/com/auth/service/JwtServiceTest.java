package com.auth.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Date;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.util.ReflectionTestUtils;

@SpringBootTest
public class JwtServiceTest {

    private JwtService jwtService;
    
    @BeforeEach
    public void setup() {
        jwtService = new JwtService();
        // Set required properties using reflection
        ReflectionTestUtils.setField(jwtService, "secret", "testsecretkeythatisatleastthirtytwocharacterslongtomeetminimumrequirements");
        ReflectionTestUtils.setField(jwtService, "expiration", 3600000L); // 1 hour in milliseconds
    }
    
    @Test
    public void testGenerateToken() {
        // Prepare test data
        String username = "testuser";
        Long playerId = 42L;
        
        // Call the method
        String token = jwtService.generateToken(username, playerId);
        
        // Verify token is not null and extractable
        assertNotNull(token);
        assertEquals(username, jwtService.extractUsername(token));
        assertEquals(playerId, jwtService.extractPlayerId(token));
        assertNotNull(jwtService.extractTokenId(token));
    }
    
    @Test
    public void testExtractClaims() {
        // Prepare test data
        String username = "testuser";
        Long playerId = 42L;
        
        // Generate token
        String token = jwtService.generateToken(username, playerId);
        
        // Extract and verify claims
        assertEquals(username, jwtService.extractUsername(token));
        assertEquals(playerId, jwtService.extractPlayerId(token));
        assertNotNull(jwtService.extractTokenId(token));
        
        // Verify expiration is in the future
        Date expiration = jwtService.extractExpiration(token);
        assertTrue(expiration.after(new Date()));
    }
    
    @Test
    public void testValidateToken_Valid() {
        // Prepare test data
        String username = "testuser";
        Long playerId = 42L;
        
        // Generate token
        String token = jwtService.generateToken(username, playerId);
        
        // Validate token
        Boolean isValid = jwtService.validateToken(token);
        
        // Verify token is valid
        assertTrue(isValid);
    }
    
    @Test
    public void testValidateToken_Expired() throws Exception {
        // Prepare test data
        String username = "testuser";
        Long playerId = 42L;
        
        // Set expiration to a negative value to create an expired token
        ReflectionTestUtils.setField(jwtService, "expiration", -3600000L); // -1 hour
        
        // Generate token
        String token = jwtService.generateToken(username, playerId);
        
        // Validate token
        Boolean isValid = jwtService.validateToken(token);
        
        // Verify token is invalid
        assertFalse(isValid);
    }
    
    @Test
    public void testValidateToken_Invalid() {
        // Prepare invalid token
        String invalidToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxMjM0NTY3ODkwIiwibmFtZSI6IkpvaG4gRG9lIiwiaWF0IjoxNTE2MjM5MDIyfQ.SflKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c";
        
        // Validate token
        Boolean isValid = jwtService.validateToken(invalidToken);
        
        // Verify token is invalid
        assertFalse(isValid);
    }
}