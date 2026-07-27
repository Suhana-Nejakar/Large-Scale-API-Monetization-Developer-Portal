package com.acme.apimonetization.apikey;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface ApiKeyRepository extends JpaRepository<ApiKey,UUID>{List<ApiKey> findByDeveloperIdOrderByCreatedAtDesc(UUID developerId);Optional<ApiKey>findByKeyHashAndActiveTrue(String hash);}
