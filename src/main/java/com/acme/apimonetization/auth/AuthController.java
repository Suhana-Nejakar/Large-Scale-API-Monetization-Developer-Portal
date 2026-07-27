package com.acme.apimonetization.auth;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/v1/auth") @RequiredArgsConstructor
public class AuthController {
    private final AuthService service;
    @PostMapping("/register") ResponseEntity<AuthDtos.AuthResponse> register(@Valid @RequestBody AuthDtos.RegisterRequest r) { return ResponseEntity.status(HttpStatus.CREATED).body(service.register(r)); }
    @PostMapping("/login") AuthDtos.AuthResponse login(@Valid @RequestBody AuthDtos.LoginRequest r) { return service.login(r); }
}
