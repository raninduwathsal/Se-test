package com.tourmanagement.controller;

import com.tourmanagement.dto.LoginRequest;
import com.tourmanagement.dto.LoginResponse;
import com.tourmanagement.model.User;
import com.tourmanagement.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/register")
    public ResponseEntity<Void> register(@RequestBody User user) {
        authService.register(user);
        return ResponseEntity.ok().build();
    }
}