package com.acme.apimonetization.usage;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.*;
import java.util.*;
public interface UsageEventRepository extends JpaRepository<UsageEvent,UUID> {
 boolean existsByEventId(UUID eventId);
 @Query("select coalesce(sum(u.requestCount),0) from UsageEvent u where u.subscription.id=:id and u.occurredAt>=:start and u.occurredAt<:end")
 long sumForSubscription(@Param("id") UUID id,@Param("start") Instant start,@Param("end") Instant end);
 @Query("select coalesce(sum(u.requestCount),0),coalesce(avg(u.latencyMs),0),sum(case when u.responseStatus>=400 then u.requestCount else 0 end) from UsageEvent u where u.occurredAt>=:start and u.occurredAt<:end")
 Object[] platformTotals(@Param("start") Instant start,@Param("end") Instant end);
}
