package com.auth.repository;

import java.util.Map;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.auth.entity.Player;

@Repository
public interface PlayerRepository extends JpaRepository<Player, Long> {
    Optional<Player> findByUsername(String username);
    
    @Query(value = "SELECT create_player(:username, :password) as result", nativeQuery = true)
    Map<String, Object> createPlayer(
        @Param("username") String username,
        @Param("password") String password
    );
    
    @Query(value = "SELECT get_player(:username) as result", nativeQuery = true)
    Map<String, Object> getPlayer(
        @Param("username") String username
    );
    
    @Query(value = "SELECT verify_password(:username, :password) as result", nativeQuery = true)
    Map<String, Object> verifyPassword(
        @Param("username") String username,
        @Param("password") String password
    );
}