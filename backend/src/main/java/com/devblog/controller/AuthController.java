package com.devblog.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class AuthController {
    
    @Value("${admin.password}")
    private String adminPassword;
    
    @Value("${gitalk.client-id:}")
    private String gitalkClientId;
    
    @Value("${gitalk.repo:}")
    private String gitalkRepo;
    
    @Value("${gitalk.owner:}")
    private String gitalkOwner;
    
    @Value("${gitalk.admin:}")
    private String gitalkAdmin;
    
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> request) {
        String password = request.get("password");
        
        Map<String, Object> response = new HashMap<>();
        if (adminPassword.equals(password)) {
            response.put("token", "admin-token");
            response.put("success", true);
            return ResponseEntity.ok(response);
        }
        
        response.put("error", "Invalid password");
        return ResponseEntity.status(401).body(response);
    }
    
    @GetMapping("/config/gitalk")
    public ResponseEntity<Map<String, Object>> getGitalkConfig() {
        Map<String, Object> config = new HashMap<>();
        config.put("clientID", gitalkClientId);
        config.put("repo", gitalkRepo);
        config.put("owner", gitalkOwner);
        config.put("admin", gitalkAdmin.isEmpty() ? new String[]{} : gitalkAdmin.split(","));
        return ResponseEntity.ok(config);
    }
}