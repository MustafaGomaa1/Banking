package com.example.tutorial.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpCookie;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.tutorial.dto.user.AuthRequest;
import com.example.tutorial.dto.user.AuthResponse;
import com.example.tutorial.dto.user.RegisterRequest;
import com.example.tutorial.dto.user.RegisterResponse;
import com.example.tutorial.service.AuthService;

import lombok.RequiredArgsConstructor;

import java.time.Duration;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> authentication(@Valid @RequestBody AuthRequest request) {
        AuthResponse response = authService.login(request);

        //return ResponseEntity.ok().header(HttpHeaders.AUTHORIZATION,"Bearer "+response.getMessage()).body(response);
        ResponseCookie cookie = ResponseCookie.from("access-token",response.getMessage())
                .httpOnly(true)
                .secure(true)
                .sameSite("Strict")
                .maxAge(Duration.ofMinutes(15))
                .build();
        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE,cookie.toString()).body(response);
    }

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(@Valid @RequestBody RegisterRequest request) {
        RegisterResponse response = authService.register(request);
        ResponseCookie cookie =ResponseCookie.from("access-token",response.getMessage())
                .httpOnly(true)
                .maxAge(Duration.ofMinutes(15))
                .secure(true)
                .sameSite("Strict")
                .build();
        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE,cookie.toString()).body(response);
    }

}
