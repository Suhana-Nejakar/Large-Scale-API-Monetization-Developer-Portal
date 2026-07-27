package com.acme.apimonetization.apikey;
import com.acme.apimonetization.auth.UserAccount;
import com.acme.apimonetization.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
@Entity @Table(name="api_keys") @Getter @Setter @NoArgsConstructor
public class ApiKey extends BaseEntity {
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="developer_id",nullable=false) private UserAccount developer;
 @Column(nullable=false,length=100) private String name;
 @Column(nullable=false,unique=true,length=20) private String keyPrefix;
 @Column(nullable=false,unique=true,length=64) private String keyHash;
 @Column(nullable=false) private boolean active=true;
 private Instant lastUsedAt; private Instant expiresAt; private Instant revokedAt;
}
