package com.acme.apimonetization.billing;
import com.acme.apimonetization.auth.UserAccount;
import com.acme.apimonetization.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Entity @Table(name="invoices",uniqueConstraints=@UniqueConstraint(columnNames={"developer_id","period_start","period_end"}))
@Getter @Setter @NoArgsConstructor
public class Invoice extends BaseEntity {
 public enum Status { DRAFT, ISSUED, PAID, VOID }
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="developer_id") private UserAccount developer;
 @Column(nullable=false,unique=true,length=40) private String invoiceNumber;
 @Column(nullable=false) private LocalDate periodStart;
 @Column(nullable=false) private LocalDate periodEnd;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private Status status=Status.ISSUED;
 @Column(nullable=false,precision=19,scale=2) private BigDecimal subtotal=BigDecimal.ZERO;
 @Column(nullable=false,precision=19,scale=2) private BigDecimal tax=BigDecimal.ZERO;
 @Column(nullable=false,precision=19,scale=2) private BigDecimal total=BigDecimal.ZERO;
 @Column(nullable=false) private LocalDate dueDate;
 private Instant paidAt;
 @OneToMany(mappedBy="invoice",cascade=CascadeType.ALL,orphanRemoval=true) private List<InvoiceLine> lines=new ArrayList<>();
}
