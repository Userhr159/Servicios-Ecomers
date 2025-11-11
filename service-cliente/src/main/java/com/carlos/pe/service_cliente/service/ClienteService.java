package com.carlos.pe.service_cliente.service;

import com.carlos.pe.service_cliente.dto.ClienteDTO;
import com.carlos.pe.service_cliente.dto.ClienteRequestDTO;
import com.carlos.pe.service_cliente.dto.ClienteResponseDTO;

import java.util.List;

public interface ClienteService {
    ClienteResponseDTO crearCliente(String username, ClienteRequestDTO dto);
    ClienteDTO obtenerPorUsername(String username);
    List<ClienteDTO> listarClientes();
}