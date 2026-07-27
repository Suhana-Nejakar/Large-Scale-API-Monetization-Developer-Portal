package com.acme.apimonetization.application;

import com.acme.apimonetization.auth.UserAccount;
import com.acme.apimonetization.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity @Table(name="consumer_applications",uniqueConstraints=@UniqueConstraint(columnNames={"developer_id","name"}))
@Getter @Setter @NoArgsConstructor
public class ConsumerApplication extends BaseEntity {
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="developer_id") private UserAccount developer;
 @Column(nullable=false,length=120) private String name;
 @Column(length=500) private String description;
 @Column(length=500) private String callbackUrl;
 @Column(nullable=false) private boolean active=true;
}
