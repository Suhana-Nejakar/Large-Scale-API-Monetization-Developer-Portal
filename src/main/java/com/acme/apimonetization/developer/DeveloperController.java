package com.acme.apimonetization.developer;
import com.acme.apimonetization.security.CurrentUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController @RequestMapping("/api/v1/developers") @RequiredArgsConstructor
public class DeveloperController {
    private final DeveloperService service;
    @GetMapping("/me") DeveloperDtos.ProfileResponse me(Authentication a) { return service.get(CurrentUser.id(a)); }
    @PutMapping("/me") DeveloperDtos.ProfileResponse update(Authentication a, @Valid @RequestBody DeveloperDtos.UpdateProfileRequest r) { return service.update(CurrentUser.id(a),r); }
    @GetMapping @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
    Page<DeveloperDtos.ProfileResponse> list(@PageableDefault(size=20,sort="createdAt",direction=Sort.Direction.DESC) Pageable p) { return service.list(p); }
    @PatchMapping("/{userId}/access") @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
    DeveloperDtos.ProfileResponse access(@PathVariable UUID userId,@Valid @RequestBody DeveloperDtos.AdminUpdateRequest r) { return service.adminUpdate(userId,r); }
}
