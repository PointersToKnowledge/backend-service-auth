package com.auth.repository;

import java.util.Map;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.auth.entity.InvalidatedToken;

@Repository
public interface InvalidatedTokenRepository extends JpaRepository<InvalidatedToken, Long> {
    @Query(value = "SELECT invalidate_token(:tokenId) as result", nativeQuery = true)
    Map<String, Object> invalidateToken(@Param("tokenId") String tokenId);
    
    @Query(value = "SELECT token_invalidated(:tokenId) as result", nativeQuery = true)
    Map<String, Object> isTokenInvalidated(@Param("tokenId") String tokenId);
}