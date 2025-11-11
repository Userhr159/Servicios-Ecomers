package com.carlos.pe.service_cliente.controller;

import com.carlos.pe.service_cliente.dto.ClienteDTO;
import com.carlos.pe.service_cliente.dto.ClienteRequestDTO;
import com.carlos.pe.service_cliente.dto.ClienteResponseDTO;
import com.carlos.pe.service_cliente.service.ClienteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clientes")
@RequiredArgsConstructor
public class ClienteController {

    private final ClienteService clienteService;
    @PostMapping("/register")
    public ResponseEntity<ClienteResponseDTO> crearCliente(
            @RequestHeader("X-User-Name") String username,
            @RequestBody ClienteRequestDTO dto) {
        return ResponseEntity.ok(clienteService.crearCliente(username, dto));
    }

    @GetMapping("/{username}")
    public ResponseEntity<ClienteDTO> obtenerCliente(@PathVariable String username) {
        return ResponseEntity.ok(clienteService.obtenerPorUsername(username));
    }

    @GetMapping
    public ResponseEntity<List<ClienteDTO>> listarClientes() {
        return ResponseEntity.ok(clienteService.listarClientes());
    }
}