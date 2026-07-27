package com.acme.apimonetization.developer;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface DeveloperProfileRepository extends JpaRepository<DeveloperProfile, UUID> {
    Optional<DeveloperProfile> findByUserId(UUID userId);
}
