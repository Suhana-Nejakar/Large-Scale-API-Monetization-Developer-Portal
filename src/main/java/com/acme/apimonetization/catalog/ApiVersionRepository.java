package com.acme.apimonetization.catalog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface ApiVersionRepository extends JpaRepository<ApiVersion,UUID> { List<ApiVersion> findByApiIdOrderByCreatedAtDesc(UUID apiId); }
