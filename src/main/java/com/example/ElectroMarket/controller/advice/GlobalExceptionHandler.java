package com.example.ElectroMarket.controller.advice;

import com.example.ElectroMarket.exception.BadRequestException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<Map<String, Object>> handleBadRequest(BadRequestException ex) {
        Map<String, Object> body = new HashMap<>();
        body.put("error", "bad_request");
        body.put("message", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> handleDataIntegrityViolation(DataIntegrityViolationException ex) {
        Map<String, Object> body = new HashMap<>();
        body.put("error", "data_integrity_violation");
        
        String errorMessage = ex.getMessage();
        String userMessage = "Error de integridad de datos";
        
        // Detectar violación de restricción única
        if (errorMessage != null) {
            if (errorMessage.contains("unique constraint") || errorMessage.contains("ORA-00001")) {
                if (errorMessage.toLowerCase().contains("correo") || errorMessage.toLowerCase().contains("email")) {
                    userMessage = "El correo electrónico ya está registrado por otro usuario o cliente";
                } else if (errorMessage.toLowerCase().contains("dni")) {
                    userMessage = "El DNI ya está registrado por otro cliente";
                } else {
                    userMessage = "Ya existe un registro con estos datos únicos";
                }
            } else if (errorMessage.contains("foreign key constraint")) {
                userMessage = "No se puede realizar esta operación debido a referencias en otras tablas";
            }
        }
        
        body.put("message", userMessage);
        body.put("details", errorMessage);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, Object>> handleRuntime(RuntimeException ex) {
        Map<String, Object> body = new HashMap<>();
        body.put("error", "server_error");
        body.put("message", ex.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }
}
