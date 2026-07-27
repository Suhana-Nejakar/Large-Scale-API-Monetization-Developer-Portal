package com.acme.apimonetization.audit;
import com.acme.apimonetization.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import java.util.UUID;
@Entity @Table(name="audit_logs") @Getter @Setter @NoArgsConstructor
public class AuditLog extends BaseEntity {
 private UUID actorId; @Column(nullable=false,length=80)private String action;@Column(nullable=false,length=80)private String entityType;private UUID entityId;@Column(columnDefinition="text")private String details;
}
