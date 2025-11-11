package com.carlos.pe.api_gateway.repository;

public interface JwtService {
    boolean validateToken(String token);
    String extractUsername(String token);
    String extractRole(String token);
}