package com.bulkmessage.controller;

import com.bulkmessage.service.DatabaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api")
public class DatabaseController {

    @Autowired
    private DatabaseService databaseService;

    @GetMapping("/tables")
    public ResponseEntity<?> getAllTables() {
        try {
            return ResponseEntity.ok(databaseService.getAllTables());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/tables/{tableName}/columns")
    public ResponseEntity<?> getTableColumns(@PathVariable String tableName) {
        try {
            return ResponseEntity.ok(databaseService.getTableColumns(tableName));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/employees/numbers")
    public ResponseEntity<?> getEmployeeNumbers() {
        try {
            return ResponseEntity.ok(databaseService.getEmployeeNumbers());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/employees/{id}")
    public ResponseEntity<?> getEmployeeDetails(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(databaseService.getEmployeeDetails(id));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/employees/preview")
    public ResponseEntity<?> previewMessages(@RequestBody Map<String, Object> request) {
        try {
            @SuppressWarnings("unchecked")
            List<Long> employeeIds = (List<Long>) request.get("employeeIds");
            String messageTemplate = (String) request.get("messageTemplate");
            
            if (employeeIds == null || messageTemplate == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "employeeIds and messageTemplate are required"));
            }
            
            return ResponseEntity.ok(databaseService.previewMessages(employeeIds, messageTemplate));
        } catch (ClassCastException e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid request format"));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("error", e.getMessage()));
        }
    }
}
