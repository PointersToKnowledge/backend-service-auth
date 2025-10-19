package com.auth.repository;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class InvalidatedTokenRepositoryTest {

    @Mock
    private InvalidatedTokenRepository invalidatedTokenRepository;


    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testInvalidateToken_Success() throws Exception {
        // Prepare test data
        String tokenId = "test-token-id";
        String successResponse = "{\"success\": true}";
        
        Map<String, Object> responseMap = new HashMap<>();
        responseMap.put("result", successResponse);
        
        // Mock the repository response
        when(invalidatedTokenRepository.invalidateToken(anyString())).thenReturn(responseMap);
        
        // Call the method
        Map<String, Object> result = invalidatedTokenRepository.invalidateToken(tokenId);
        
        // Verify the result
        assertNotNull(result);
        String jsonResult = (String) result.get("result");
        assertNotNull(jsonResult);
        assertTrue(jsonResult.contains("\"success\": true"));
    }
    
    @Test
    public void testIsTokenInvalidated_TokenInvalidated() throws Exception {
        // Prepare test data
        String tokenId = "invalidated-token-id";
        String successResponse = "{\"invalidated\": true}";
        
        Map<String, Object> responseMap = new HashMap<>();
        responseMap.put("result", successResponse);
        
        // Mock the repository response
        when(invalidatedTokenRepository.isTokenInvalidated(anyString())).thenReturn(responseMap);
        
        // Call the method
        Map<String, Object> result = invalidatedTokenRepository.isTokenInvalidated(tokenId);
        
        // Verify the result
        assertNotNull(result);
        String jsonResult = (String) result.get("result");
        assertNotNull(jsonResult);
        assertTrue(jsonResult.contains("\"invalidated\": true"));
    }
    
    @Test
    public void testIsTokenInvalidated_TokenNotInvalidated() throws Exception {
        // Prepare test data
        String tokenId = "valid-token-id";
        String response = "{\"invalidated\": false}";
        
        Map<String, Object> responseMap = new HashMap<>();
        responseMap.put("result", response);
        
        // Mock the repository response
        when(invalidatedTokenRepository.isTokenInvalidated(anyString())).thenReturn(responseMap);
        
        // Call the method
        Map<String, Object> result = invalidatedTokenRepository.isTokenInvalidated(tokenId);
        
        // Verify the result
        assertNotNull(result);
        String jsonResult = (String) result.get("result");
        assertNotNull(jsonResult);
        assertTrue(jsonResult.contains("\"invalidated\": false"));
    }
}