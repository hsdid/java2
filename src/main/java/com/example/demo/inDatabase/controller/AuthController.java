package com.example.demo.inDatabase.controller;

import com.example.demo.inDatabase.dto.auth.LoginRequest;
import com.example.demo.inDatabase.dto.auth.RegisterRequest;
import com.example.demo.inDatabase.dto.auth.TokenResponse;
import com.example.demo.inDatabase.service.AuthService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/auth")
@AllArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest req) {

        return new TokenResponse(authService.authenticate(req.email(), req.password()));
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<UUID> register(@Valid @RequestBody RegisterRequest registerRequest) {
        return ResponseEntity.ok(authService.register(registerRequest.email(), registerRequest.password()));
    }
}
