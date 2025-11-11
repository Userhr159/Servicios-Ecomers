package com.carlos.pe.service_auth.dto;

import lombok.Data;

@Data
public class UsuarioDTO {
    private Integer id;
    private String username;
    private String rol;
    private Boolean estado;
}