package com.acme.apimonetization.billing;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
public final class BillingDtos {
 private BillingDtos(){}
 public record Line(UUID subscriptionId,String description,long quantity,BigDecimal unitPrice,BigDecimal amount){}
 public record Response(UUID id,String invoiceNumber,LocalDate periodStart,LocalDate periodEnd,Invoice.Status status,BigDecimal subtotal,BigDecimal tax,BigDecimal total,LocalDate dueDate,Instant paidAt,List<Line> lines){}
}
