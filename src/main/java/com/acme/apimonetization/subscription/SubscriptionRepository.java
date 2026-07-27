package com.acme.apimonetization.subscription;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.*;
import java.util.*;
public interface SubscriptionRepository extends JpaRepository<Subscription,UUID> {
 List<Subscription> findByDeveloperIdOrderByCreatedAtDesc(UUID developerId);
 Optional<Subscription> findByApplicationIdAndApiId(UUID applicationId,UUID apiId);
 @Query("select s from Subscription s where s.status='ACTIVE' and s.currentPeriodStart<=:end and s.currentPeriodEnd>=:start")
 List<Subscription> activeInPeriod(@Param("start") LocalDate start,@Param("end") LocalDate end);
}
