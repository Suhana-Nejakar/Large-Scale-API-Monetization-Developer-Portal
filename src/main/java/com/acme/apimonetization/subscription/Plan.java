package com.acme.apimonetization.subscription;

import com.acme.apimonetization.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity @Table(name="subscription_plans") @Getter @Setter @NoArgsConstructor
public class Plan extends BaseEntity {
 @Column(nullable=false,unique=true,length=30) private String code;
 @Column(nullable=false,length=80) private String name;
 @Column(nullable=false,precision=19,scale=2) private BigDecimal monthlyPrice;
 @Column(nullable=false) private long includedRequests;
 @Column(nullable=false,precision=19,scale=6) private BigDecimal overagePricePerRequest;
 @Column(nullable=false) private int rateLimitPerMinute;
 @Column(nullable=false) private boolean active=true;
}
