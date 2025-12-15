package com.example.data_permission.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestParam String username, 
                                                     @RequestParam String password) {
        // 简化的登录逻辑，实际项目中应该使用Spring Security
        Map<String, Object> response = new HashMap<>();
        
        if (("admin".equals(username) && "admin123".equals(password)) ||
            ("merchant1".equals(username) && "merchant123".equals(password)) ||
            ("operator1".equals(username) && "operator123".equals(password))) {
            
            response.put("success", true);
            response.put("message", "登录成功");
            response.put("token", "mock-token-" + username);
            response.put("userId", getUserIdByUsername(username));
        } else {
            response.put("success", false);
            response.put("message", "用户名或密码错误");
        }
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/current")
    public ResponseEntity<Map<String, Object>> getCurrentUser() {
        // 模拟获取当前用户信息
        Map<String, Object> user = new HashMap<>();
        user.put("id", 1L);
        user.put("username", "admin");
        user.put("roles", Arrays.asList("PLATFORM_ADMIN"));
        
        return ResponseEntity.ok(user);
    }
    
    private Long getUserIdByUsername(String username) {
        return switch (username) {
            case "admin" -> 1L;
            case "merchant1" -> 2L;
            case "operator1" -> 3L;
            default -> 1L;
        };
    }
}