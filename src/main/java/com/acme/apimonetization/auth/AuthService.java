package com.acme.apimonetization.auth;

import com.acme.apimonetization.common.ConflictException;
import com.acme.apimonetization.developer.*;
import com.acme.apimonetization.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Locale;

@Service @RequiredArgsConstructor
public class AuthService {
    private final UserAccountRepository users; private final DeveloperProfileRepository profiles;
    private final PasswordEncoder encoder; private final JwtService jwt;
    @Transactional
    public AuthDtos.AuthResponse register(AuthDtos.RegisterRequest request) {
        var email = request.email().trim().toLowerCase(Locale.ROOT);
        if (users.existsByEmailIgnoreCase(email)) throw new ConflictException("An account already exists for this email");
        var user = new UserAccount(); user.setEmail(email); user.setDisplayName(request.displayName().trim()); user.setPasswordHash(encoder.encode(request.password()));
        user = users.save(user);
        var profile = new DeveloperProfile(); profile.setUser(user); profile.setOrganization(request.organization()); profiles.save(profile);
        return response(user);
    }
    @Transactional(readOnly=true)
    public AuthDtos.AuthResponse login(AuthDtos.LoginRequest request) {
        var user = users.findByEmailIgnoreCase(request.email()).filter(UserAccount::isEnabled)
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));
        if (!encoder.matches(request.password(), user.getPasswordHash())) throw new BadCredentialsException("Invalid email or password");
        return response(user);
    }
    private AuthDtos.AuthResponse response(UserAccount u) { return new AuthDtos.AuthResponse(jwt.create(u), "Bearer", jwt.expiresInSeconds(), u.getId(), u.getEmail(), u.getRole()); }
}
