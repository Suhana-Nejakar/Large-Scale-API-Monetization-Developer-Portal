package com.acme.apimonetization.developer;
import com.acme.apimonetization.auth.Role;
import jakarta.validation.constraints.*;
import java.util.UUID;
public final class DeveloperDtos {
    private DeveloperDtos() {}
    public record ProfileResponse(UUID id, UUID userId, String displayName, String email, Role role, String organization,
                                  String phone, String website, boolean onboardingComplete) {}
    public record UpdateProfileRequest(@NotBlank @Size(max=100) String displayName, @Size(max=150) String organization,
                                       @Size(max=40) String phone, @Size(max=500) @Pattern(regexp="^$|https?://.+", message="must be an HTTP(S) URL") String website) {}
    public record AdminUpdateRequest(boolean enabled, @NotNull Role role) {}
}
