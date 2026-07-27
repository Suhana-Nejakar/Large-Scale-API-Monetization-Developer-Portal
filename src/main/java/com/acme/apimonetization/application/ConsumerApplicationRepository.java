package com.acme.apimonetization.application;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface ConsumerApplicationRepository extends JpaRepository<ConsumerApplication,UUID> {
 List<ConsumerApplication> findByDeveloperIdOrderByCreatedAtDesc(UUID developerId);
 boolean existsByDeveloperIdAndNameIgnoreCase(UUID developerId,String name);
}
