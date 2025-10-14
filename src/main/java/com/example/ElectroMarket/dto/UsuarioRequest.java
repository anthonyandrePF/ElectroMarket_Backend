package com.example.ElectroMarket.dto;

import lombok.Data;

@Data
public class UsuarioRequest {
    private String nombre;
    private String correo;
    private String contrasena;
}