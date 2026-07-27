package com.acme.apimonetization.subscription;

import com.acme.apimonetization.application.ConsumerApplication;
import com.acme.apimonetization.auth.UserAccount;
import com.acme.apimonetization.catalog.PublishedApi;
import com.acme.apimonetization.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity @Table(name="subscriptions",uniqueConstraints=@UniqueConstraint(columnNames={"application_id","api_id"}))
@Getter @Setter @NoArgsConstructor
public class Subscription extends BaseEntity {
 public enum Status { ACTIVE, CANCELLED, SUSPENDED }
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="developer_id") private UserAccount developer;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="application_id") private ConsumerApplication application;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="api_id") private PublishedApi api;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="plan_id") private Plan plan;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private Status status=Status.ACTIVE;
 @Column(nullable=false) private LocalDate currentPeriodStart;
 @Column(nullable=false) private LocalDate currentPeriodEnd;
 @Column(nullable=false) private boolean cancelAtPeriodEnd;
}
