package com.example.ElectroMarket.dto;

import lombok.Data;

@Data
public class UsuarioRequest {
    private String nombre;
    private String correo;
    private String contrasena;
    private Long idRol; // opcional: permite asignar rol desde el frontend
    private String activo; // 'S' o 'N' opcional desde frontend
}