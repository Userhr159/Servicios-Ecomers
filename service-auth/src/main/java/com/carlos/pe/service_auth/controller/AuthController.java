package com.carlos.pe.service_auth.controller;

import com.carlos.pe.service_auth.dto.*;
import com.carlos.pe.service_auth.model.Usuario;
import com.carlos.pe.service_auth.service.AuthService;
import com.carlos.pe.service_auth.service.UsuarioServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<UsuarioDTO> register(@RequestBody RegisterRequestDTO request) {
        UsuarioDTO usuario = authService.register(request);
        return ResponseEntity.ok(usuario);
    }

    @PostMapping("/register-cliente")
    public ResponseEntity<UsuarioDTO> registerCliente(@RequestBody RegisterClienteRequestDTO request) {
        UsuarioDTO usuario = authService.registerCliente(request);
        return ResponseEntity.ok(usuario);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@RequestBody LoginRequestDTO request) {
        LoginResponseDTO response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/usuario/{username}")
    public ResponseEntity<UsuarioDTO> obtenerUsuario(@PathVariable String username) {
        UsuarioDTO usuario = authService.obtenerPorUsername(username);
        return ResponseEntity.ok(usuario);
    }

}