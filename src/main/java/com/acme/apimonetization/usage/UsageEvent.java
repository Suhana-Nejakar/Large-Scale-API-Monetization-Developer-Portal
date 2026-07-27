package com.acme.apimonetization.usage;
import com.acme.apimonetization.application.ConsumerApplication;
import com.acme.apimonetization.catalog.PublishedApi;
import com.acme.apimonetization.common.BaseEntity;
import com.acme.apimonetization.subscription.Subscription;
import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity @Table(name="usage_events") @Getter @Setter @NoArgsConstructor
public class UsageEvent extends BaseEntity {
 @Column(nullable=false,unique=true) private UUID eventId;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="subscription_id") private Subscription subscription;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="api_id") private PublishedApi api;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="application_id") private ConsumerApplication application;
 @Column(nullable=false) private long requestCount;
 @Column(nullable=false) private int responseStatus;
 @Column(nullable=false) private long latencyMs;
 @Column(nullable=false) private Instant occurredAt;
}
