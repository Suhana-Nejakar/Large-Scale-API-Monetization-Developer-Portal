package com.acme.apimonetization.developer;
import com.acme.apimonetization.auth.*;
import com.acme.apimonetization.common.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Service @RequiredArgsConstructor
public class DeveloperService {
    private final DeveloperProfileRepository profiles; private final UserAccountRepository users;
    @Transactional(readOnly=true) public DeveloperDtos.ProfileResponse get(UUID userId) { return map(profile(userId)); }
    @Transactional public DeveloperDtos.ProfileResponse update(UUID userId, DeveloperDtos.UpdateProfileRequest r) {
        var p=profile(userId); p.getUser().setDisplayName(r.displayName().trim()); p.setOrganization(r.organization()); p.setPhone(r.phone()); p.setWebsite(r.website());
        p.setOnboardingComplete(r.organization()!=null && !r.organization().isBlank()); return map(p);
    }
    @Transactional(readOnly=true) public Page<DeveloperDtos.ProfileResponse> list(Pageable pageable) { return profiles.findAll(pageable).map(this::map); }
    @Transactional public DeveloperDtos.ProfileResponse adminUpdate(UUID userId, DeveloperDtos.AdminUpdateRequest r) {
        var p=profile(userId); p.getUser().setEnabled(r.enabled()); p.getUser().setRole(r.role()); return map(p);
    }
    private DeveloperProfile profile(UUID id) { return profiles.findByUserId(id).orElseThrow(() -> new ResourceNotFoundException("Developer not found")); }
    private DeveloperDtos.ProfileResponse map(DeveloperProfile p) { var u=p.getUser(); return new DeveloperDtos.ProfileResponse(p.getId(),u.getId(),u.getDisplayName(),u.getEmail(),u.getRole(),p.getOrganization(),p.getPhone(),p.getWebsite(),p.isOnboardingComplete()); }
}
