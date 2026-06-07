package com.example.ss20_bai1.controller;

import com.example.ss20_bai1.dto.AuthResponse;
import com.example.ss20_bai1.dto.LoginRequest;
import com.example.ss20_bai1.dto.RefreshTokenRequest;
import com.example.ss20_bai1.service.AuthenticationService;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationService authenticationService;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(authenticationService.login(request));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refreshToken(@RequestBody RefreshTokenRequest request) {
        return ResponseEntity.ok(authenticationService.refreshToken(request));
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(Authentication authentication) {
        authenticationService.logout(authentication.getName());
        return ResponseEntity.ok("Đăng xuất thành công");
    }
}