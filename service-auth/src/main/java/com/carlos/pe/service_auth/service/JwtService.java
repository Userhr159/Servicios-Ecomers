package com.carlos.pe.service_auth.service;

public interface JwtService {
    String generateToken(String username, String rol);
    boolean validateToken(String token);
    String extractUsername(String token);
    Long extractUserId(String token); // si incluyes id como claim opcional
}