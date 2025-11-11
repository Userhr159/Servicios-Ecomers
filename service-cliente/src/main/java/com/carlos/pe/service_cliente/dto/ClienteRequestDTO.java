package com.carlos.pe.service_cliente.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClienteRequestDTO {
    private String nombre;
    private String apellido;
    private String email;
    private String telefono;
    private String direccion;
}