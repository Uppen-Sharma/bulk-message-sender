package com.bulkmessage.controller;

import com.bulkmessage.model.MessageRequest;
import com.bulkmessage.service.DatabaseService;
import com.bulkmessage.service.MessageService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
public class MessageController {

    @Autowired
    private DatabaseService databaseService;

    @Autowired
    private MessageService messageService;

    @GetMapping("/")
    public String index(Model model) {
        List<Map<String, Object>> tables = databaseService.getAllTables();
        model.addAttribute("tables", tables);
        return "index";
    }

    @PostMapping("/api/preview")
    @ResponseBody
    public ResponseEntity<?> previewMessages(@Valid @RequestBody MessageRequest request, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            List<String> errors = bindingResult.getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.toList());
            return ResponseEntity.badRequest().body(Map.of("errors", errors));
        }
        try {
            List<Map<String, Object>> preview = messageService.generatePreview(request);
            return ResponseEntity.ok(preview);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/api/send")
    @ResponseBody
    public ResponseEntity<?> sendMessages(@Valid @RequestBody MessageRequest request, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            List<String> errors = bindingResult.getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.toList());
            return ResponseEntity.badRequest().body(Map.of("errors", errors));
        }
        try {
            messageService.sendBulkMessages(request);
            return ResponseEntity.ok(Map.of("message", "Messages queued for sending"));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("error", e.getMessage()));
        }
    }
}
