package com.carlos.pe.service_auth.service;


import com.carlos.pe.service_auth.dto.*;
import com.carlos.pe.service_auth.dto.Cliente.ClienteRequestDTO;
import com.carlos.pe.service_auth.mapper.UsuarioMapper;
import com.carlos.pe.service_auth.model.Usuario;
import com.carlos.pe.service_auth.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
@RequiredArgsConstructor
public class UsuarioServiceImpl implements AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UsuarioMapper usuarioMapper;
    private final WebClient.Builder webClientBuilder;

    @Value("${urls.service-cliente}")
    private String clienteServiceUrl;

    @Override
    public UsuarioDTO register(RegisterRequestDTO request) {
        if (usuarioRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("El nombre de usuario ya está en uso");
        }

        Usuario usuario = Usuario.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .rol(request.getRol())
                .estado(true)
                .build();

        Usuario nuevoUsuario = usuarioRepository.save(usuario);

        return usuarioMapper.toDTO(nuevoUsuario);
    }
    @Override
    public UsuarioDTO registerCliente(RegisterClienteRequestDTO request) {
        if (usuarioRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("El nombre de usuario ya está en uso");
        }

        // Crear usuario
        Usuario usuario = Usuario.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .rol("CLIENTE")
                .estado(true)
                .build();

        Usuario nuevoUsuario = usuarioRepository.save(usuario);

        // Crear cliente (en service-cliente)
        ClienteRequestDTO clienteDto = new ClienteRequestDTO(
                request.getNombre(),
                request.getApellido(),
                request.getEmail(),
                request.getTelefono(),
                request.getDireccion()
        );

        try {
            webClientBuilder.build()
                    .post()
                    .uri(clienteServiceUrl + "/register")
                    .header("X-User-Name", request.getUsername())
                    .bodyValue(clienteDto)
                    .retrieve()
                    .bodyToMono(Void.class)
                    .block();

        } catch (Exception e) {
            System.err.println("⚠️ Error al registrar cliente en service-cliente: " + e.getMessage());
        }

        return usuarioMapper.toDTO(nuevoUsuario);
    }


    @Override
    public LoginResponseDTO login(LoginRequestDTO request) {
        Usuario usuario = usuarioRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        if (!passwordEncoder.matches(request.getPassword(), usuario.getPassword())) {
            throw new RuntimeException("Contraseña incorrecta");
        }

        String token = jwtService.generateToken(usuario.getUsername(), usuario.getRol());
        return new LoginResponseDTO(token, "Bearer");
    }

    @Override
    public UsuarioDTO obtenerPorUsername(String username) {
        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        return usuarioMapper.toDTO(usuario);
    }
}
