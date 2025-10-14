package com.example.ElectroMarket.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
public class HealthCheckController {
    
    @Autowired
    private DataSource dataSource;
    
    @GetMapping("/health")
    public Map<String, String> healthCheck() {
        Map<String, String> status = new HashMap<>();
        
        try {
            // Probar conexión
            Connection connection = dataSource.getConnection();
            status.put("database", "✅ CONNECTED");
            connection.close();
            
            status.put("application", "✅ RUNNING");
            status.put("timestamp", LocalDateTime.now().toString());
            
        } catch (Exception e) {
            status.put("database", "❌ ERROR: " + e.getMessage());
        }
        
        return status;
    }
}