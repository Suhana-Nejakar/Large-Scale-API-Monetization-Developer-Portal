package com.acme.apimonetization.subscription;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
public final class SubscriptionDtos {
 private SubscriptionDtos(){}
 public record PlanRequest(@NotBlank @Size(max=30) String code,@NotBlank String name,@NotNull @PositiveOrZero BigDecimal monthlyPrice,
   @PositiveOrZero long includedRequests,@NotNull @PositiveOrZero BigDecimal overagePricePerRequest,@Positive int rateLimitPerMinute,boolean active){}
 public record PlanResponse(UUID id,String code,String name,BigDecimal monthlyPrice,long includedRequests,BigDecimal overagePricePerRequest,int rateLimitPerMinute,boolean active){}
 public record SubscribeRequest(@NotNull UUID applicationId,@NotNull UUID apiId,@NotNull UUID planId){}
 public record ChangePlanRequest(@NotNull UUID planId){}
 public record SubscriptionResponse(UUID id,UUID applicationId,UUID apiId,String apiName,PlanResponse plan,Subscription.Status status,
   LocalDate periodStart,LocalDate periodEnd,boolean cancelAtPeriodEnd){}
}
