package com.carlos.pe.service_cliente.service;

import com.carlos.pe.service_cliente.dto.ClienteDTO;
import com.carlos.pe.service_cliente.dto.ClienteRequestDTO;
import com.carlos.pe.service_cliente.dto.ClienteResponseDTO;
import com.carlos.pe.service_cliente.entity.Cliente;
import com.carlos.pe.service_cliente.repository.ClienteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ClienteServiceImpl implements ClienteService {

    private final ClienteRepository clienteRepository;

    @Override
    public ClienteResponseDTO crearCliente(String username, ClienteRequestDTO dto) {
        Cliente cliente = Cliente.builder()
                .username(username)
                .nombre(dto.getNombre())
                .apellido(dto.getApellido())
                .email(dto.getEmail())
                .telefono(dto.getTelefono())
                .direccion(dto.getDireccion())
                .fechaRegistro(LocalDateTime.now())
                .build();

        clienteRepository.save(cliente);

        return ClienteResponseDTO.builder()
                .id(cliente.getId())
                .username(username)
                .mensaje("Cliente registrado correctamente")
                .build();
    }

    @Override
    public ClienteDTO obtenerPorUsername(String username) {
        Cliente cliente = clienteRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));
        return mapToDTO(cliente);
    }

    @Override
    public List<ClienteDTO> listarClientes() {
        return clienteRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    private ClienteDTO mapToDTO(Cliente cliente) {
        return ClienteDTO.builder()
                .id(cliente.getId())
                .username(cliente.getUsername())
                .nombre(cliente.getNombre())
                .apellido(cliente.getApellido())
                .email(cliente.getEmail())
                .telefono(cliente.getTelefono())
                .direccion(cliente.getDireccion())
                .fechaRegistro(cliente.getFechaRegistro()) // 🔹 agregada
                .build();
    }

}