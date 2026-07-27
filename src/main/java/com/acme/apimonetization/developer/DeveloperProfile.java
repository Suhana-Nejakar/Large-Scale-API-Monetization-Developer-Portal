package com.acme.apimonetization.developer;

import com.acme.apimonetization.auth.UserAccount;
import com.acme.apimonetization.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity @Table(name="developer_profiles")
@Getter @Setter @NoArgsConstructor
public class DeveloperProfile extends BaseEntity {
    @OneToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="user_id", nullable=false, unique=true)
    private UserAccount user;
    @Column(length=150) private String organization;
    @Column(length=40) private String phone;
    @Column(length=500) private String website;
    @Column(nullable=false) private boolean onboardingComplete;
}
