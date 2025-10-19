package com.auth.service;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.auth.dto.request.LoginRequestDto;
import com.auth.dto.request.RegisterRequestDto;
import com.auth.dto.response.AuthResponse;
import com.auth.dto.response.IdResponse;
import com.auth.dto.response.ValidationResponse;
import com.auth.exception.AuthException;
import com.auth.repository.PlayerRepository;
import com.auth.repository.InvalidatedTokenRepository;

@Service
@Transactional
public class AuthService {
    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    private final PlayerRepository playerRepository;
    private final InvalidatedTokenRepository invalidatedTokenRepository;
    private final JwtService jwtService;
    private final ObjectMapper objectMapper;

    public AuthService(
            PlayerRepository playerRepository,
            InvalidatedTokenRepository invalidatedTokenRepository,
            JwtService jwtService,
            ObjectMapper objectMapper) {
        this.playerRepository = playerRepository;
        this.invalidatedTokenRepository = invalidatedTokenRepository;
        this.jwtService = jwtService;
        this.objectMapper = objectMapper;
    }

    public IdResponse register(RegisterRequestDto dto) {
        try {
            logger.debug("Attempting to register new player: {}", dto.username);
            
            Map<String, Object> result = playerRepository.createPlayer(dto.username, dto.password);
            
            String jsonString = (String) result.get("result");
            JsonNode node = objectMapper.readTree(jsonString);
            
            if (node.has("success") && node.get("success").asBoolean()) {
                Long playerId = node.get("id").asLong();
                logger.info("Player registered successfully: {}", dto.username);
                return new IdResponse(playerId);
            } else {
                String errorMessage = node.has("error") ? 
                    node.get("error").asText() : "Failed to register player";
                logger.warn("Registration failed: {}", errorMessage);
                throw new AuthException(errorMessage);
            }
        } catch (AuthException e) {
            throw e;
        } catch (Exception e) {
            logger.error("Failed to register player", e);
            throw new AuthException("Failed to register player", e);
        }
    }

    public AuthResponse login(LoginRequestDto dto) {
        try {
            logger.debug("Attempting login for user: {}", dto.username);
            
            Map<String, Object> result = playerRepository.verifyPassword(dto.username, dto.password);
            
            String jsonString = (String) result.get("result");
            JsonNode node = objectMapper.readTree(jsonString);
            
            if (node.has("authenticated") && node.get("authenticated").asBoolean()) {
                Long playerId = node.get("player_id").asLong();
                
                String token = jwtService.generateToken(dto.username, playerId);
                logger.info("Login successful for player: {}", dto.username);
                
                return new AuthResponse(token, dto.username, playerId);
            } else {
                String reason = node.has("reason") ? 
                    node.get("reason").asText() : "Invalid username or password";
                logger.warn("Login failed: {}", reason);
                throw new AuthException("Invalid username or password");
            }
        } catch (AuthException e) {
            throw e;
        } catch (Exception e) {
            logger.error("Failed to process login", e);
            throw new AuthException("Failed to process login", e);
        }
    }

    public boolean logout(String token) {
        try {
            String tokenId = jwtService.extractTokenId(token);
            logger.debug("Attempting to invalidate token: {}", tokenId);
            
            Map<String, Object> result = invalidatedTokenRepository.invalidateToken(tokenId);
            
            String jsonString = (String) result.get("result");
            JsonNode node = objectMapper.readTree(jsonString);
            
            boolean success = node.has("success") && node.get("success").asBoolean();
            if (success) {
                logger.info("Token invalidated successfully: {}", tokenId);
            } else {
                logger.warn("Failed to invalidate token: {}", tokenId);
            }
            
            return success;
        } catch (Exception e) {
            logger.error("Failed to logout", e);
            throw new AuthException("Failed to logout", e);
        }
    }

    public ValidationResponse validateToken(String token) {
        try {
            if (!jwtService.validateToken(token)) {
                logger.warn("Invalid or expired token");
                return new ValidationResponse(false, null, null);
            }
            
            String tokenId = jwtService.extractTokenId(token);
            logger.debug("Validating token: {}", tokenId);
            
            Map<String, Object> result = invalidatedTokenRepository.isTokenInvalidated(tokenId);
            
            String jsonString = (String) result.get("result");
            JsonNode node = objectMapper.readTree(jsonString);
            
            boolean isInvalidated = node.has("invalidated") && node.get("invalidated").asBoolean();
            
            if (isInvalidated) {
                logger.warn("Token has been invalidated (logged out): {}", tokenId);
                return new ValidationResponse(false, null, null);
            }
            
            String username = jwtService.extractUsername(token);
            Long playerId = jwtService.extractPlayerId(token);
            
            logger.debug("Token validated successfully for user: {}", username);
            return new ValidationResponse(true, username, playerId);
        } catch (Exception e) {
            logger.error("Error validating token", e);
            return new ValidationResponse(false, null, null);
        }
    }
}