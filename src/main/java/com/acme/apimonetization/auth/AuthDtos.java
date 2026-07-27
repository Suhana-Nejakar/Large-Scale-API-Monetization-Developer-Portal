package com.acme.apimonetization.auth;

import jakarta.validation.constraints.*;
import java.util.UUID;

public final class AuthDtos {
    private AuthDtos() {}
    public record RegisterRequest(@NotBlank @Size(max=100) String displayName, @NotBlank @Email @Size(max=254) String email,
                                  @NotBlank @Size(min=10,max=72) String password, @Size(max=150) String organization) {}
    public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {}
    public record AuthResponse(String accessToken, String tokenType, long expiresIn, UUID userId, String email, Role role) {}
}
