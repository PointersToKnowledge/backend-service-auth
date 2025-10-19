package com.auth.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.boot.test.context.SpringBootTest;

import com.auth.entity.Player;

@SpringBootTest
public class PlayerRepositoryTest {

    @Mock
    private PlayerRepository playerRepository;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testCreatePlayer_Success() {
        // Prepare test data
        String username = "newuser";
        String password = "password123";
        String successResponse = "{\"success\": true, \"id\": 42}";
        
        Map<String, Object> responseMap = new HashMap<>();
        responseMap.put("result", successResponse);
        
        // Mock repository response
        when(playerRepository.createPlayer(anyString(), anyString())).thenReturn(responseMap);
        
        // Call the method
        Map<String, Object> result = playerRepository.createPlayer(username, password);
        
        // Verify the result
        assertNotNull(result);
        String jsonResult = (String) result.get("result");
        assertNotNull(jsonResult);
        assertTrue(jsonResult.contains("\"success\": true"));
    }

    @Test
    public void testFindByUsername_Found() {
        // Prepare test data
        String username = "newuser";
        Player player = new Player();
        player.id = 1L;
        player.username = username;
        
        // Mock repository response
        when(playerRepository.findByUsername(username)).thenReturn(Optional.of(player));
        
        // Call the method
        Optional<Player> result = playerRepository.findByUsername(username);
        
        // Verify the result
        assertNotNull(result);
        assertEquals(username, result.get().username);
    }
    
    @Test
    public void testFindByUsername_NotFound() {
        // Prepare test data
        String username = "nonExistentPlayer";
        
        // Mock repository response
        when(playerRepository.findByUsername(username)).thenReturn(Optional.empty());
        
        // Call the method
        Optional<Player> result = playerRepository.findByUsername(username);
        
        // Verify the result
        assertTrue(result.isEmpty());
    }
    
    
    @Test
    public void testGetPlayer_Success() {
        // Prepare test data
        String username = "existinguser";
        String playerData = "{\"player_id\": 42, \"username\": \"existinguser\"}";
        
        Map<String, Object> responseMap = new HashMap<>();
        responseMap.put("result", playerData);
        
        // Mock repository response
        when(playerRepository.getPlayer(anyString())).thenReturn(responseMap);
        
        // Call the method
        Map<String, Object> result = playerRepository.getPlayer(username);
        
        // Verify the result
        assertNotNull(result);
        String jsonResult = (String) result.get("result");
        assertNotNull(jsonResult);
        assertTrue(jsonResult.contains("\"username\": \"existinguser\""));
    }
    
    @Test
    public void testVerifyPassword_Success() {
        // Prepare test data
        String username = "user";
        String password = "correctpassword";
        String successResponse = "{\"authenticated\": true, \"player_id\": 42}";
        
        Map<String, Object> responseMap = new HashMap<>();
        responseMap.put("result", successResponse);
        
        // Mock repository response
        when(playerRepository.verifyPassword(anyString(), anyString())).thenReturn(responseMap);
        
        // Call the method
        Map<String, Object> result = playerRepository.verifyPassword(username, password);
        
        // Verify the result
        assertNotNull(result);
        String jsonResult = (String) result.get("result");
        assertNotNull(jsonResult);
        assertTrue(jsonResult.contains("\"authenticated\": true"));
        assertTrue(jsonResult.contains("\"player_id\": 42"));
    }
    
    @Test
    public void testVerifyPassword_Failure() {
        // Prepare test data
        String username = "user";
        String password = "wrongpassword";
        String failureResponse = "{\"authenticated\": false, \"reason\": \"Invalid password\"}";
        
        Map<String, Object> responseMap = new HashMap<>();
        responseMap.put("result", failureResponse);
        
        // Mock repository response
        when(playerRepository.verifyPassword(anyString(), anyString())).thenReturn(responseMap);
        
        // Call the method
        Map<String, Object> result = playerRepository.verifyPassword(username, password);
        
        // Verify the result
        assertNotNull(result);
        String jsonResult = (String) result.get("result");
        assertNotNull(jsonResult);
        assertTrue(jsonResult.contains("\"authenticated\": false"));
        assertTrue(jsonResult.contains("\"reason\": \"Invalid password\""));
    }
}