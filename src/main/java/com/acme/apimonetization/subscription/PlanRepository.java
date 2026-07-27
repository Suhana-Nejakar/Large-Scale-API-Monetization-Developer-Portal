package com.acme.apimonetization.subscription;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface PlanRepository extends JpaRepository<Plan,UUID> {
 Optional<Plan> findByCodeIgnoreCase(String code);
 List<Plan> findByActiveTrueOrderByMonthlyPriceAsc();
}
