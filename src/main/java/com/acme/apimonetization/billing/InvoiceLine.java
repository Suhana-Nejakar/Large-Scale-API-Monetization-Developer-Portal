package com.acme.apimonetization.billing;
import com.acme.apimonetization.common.BaseEntity;
import com.acme.apimonetization.subscription.Subscription;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
@Entity @Table(name="invoice_lines") @Getter @Setter @NoArgsConstructor
public class InvoiceLine extends BaseEntity {
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="invoice_id") private Invoice invoice;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="subscription_id") private Subscription subscription;
 @Column(nullable=false,length=255) private String description;
 @Column(nullable=false) private long quantity;
 @Column(nullable=false,precision=19,scale=6) private BigDecimal unitPrice;
 @Column(nullable=false,precision=19,scale=2) private BigDecimal amount;
}
