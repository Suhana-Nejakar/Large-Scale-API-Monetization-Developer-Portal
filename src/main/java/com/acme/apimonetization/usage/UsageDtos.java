package com.acme.apimonetization.usage;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.UUID;
public final class UsageDtos {
 private UsageDtos(){}
 public record Request(@NotNull UUID eventId,@NotNull UUID subscriptionId,@Positive long requestCount,@Min(100) @Max(599) int responseStatus,@PositiveOrZero long latencyMs,@NotNull Instant occurredAt){}
 public record Accepted(UUID eventId,String status){}
 public record QuotaResponse(boolean allowed,long used,long included,long remaining,int rateLimitPerMinute,String reason){}
}
