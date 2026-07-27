package com.acme.apimonetization.auth;

import com.acme.apimonetization.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity @Table(name = "user_accounts")
@Getter @Setter @NoArgsConstructor
public class UserAccount extends BaseEntity {
    @Column(nullable=false, unique=true, length=254) private String email;
    @Column(nullable=false) private String passwordHash;
    @Column(nullable=false, length=100) private String displayName;
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=30) private Role role = Role.DEVELOPER;
    @Column(nullable=false) private boolean enabled = true;
}
