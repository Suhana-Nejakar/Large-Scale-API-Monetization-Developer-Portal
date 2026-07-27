package com.acme.apimonetization.billing;
import com.acme.apimonetization.common.*;
import com.acme.apimonetization.subscription.*;
import com.acme.apimonetization.usage.UsageEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.*;
import java.time.*;
import java.util.*;

@Service @RequiredArgsConstructor
public class BillingService {
 private final InvoiceRepository invoices; private final SubscriptionRepository subscriptions; private final UsageEventRepository usage;
 @Transactional public List<BillingDtos.Response> generate(LocalDate month){
  var start=month.withDayOfMonth(1);var end=start.plusMonths(1).minusDays(1);var zone=ZoneOffset.UTC;
  var grouped=subscriptions.activeInPeriod(start,end).stream().collect(java.util.stream.Collectors.groupingBy(s->s.getDeveloper().getId()));
  var result=new ArrayList<BillingDtos.Response>();
  grouped.forEach((developerId,subs)->{
   var existing=invoices.findByDeveloperIdAndPeriodStartAndPeriodEnd(developerId,start,end);
   if(existing.isPresent()){result.add(map(existing.get()));return;}
   var invoice=new Invoice();invoice.setDeveloper(subs.getFirst().getDeveloper());invoice.setPeriodStart(start);invoice.setPeriodEnd(end);invoice.setDueDate(end.plusDays(15));
   invoice.setInvoiceNumber("INV-"+start.toString().replace("-","")+"-"+developerId.toString().substring(0,8).toUpperCase());
   BigDecimal subtotal=BigDecimal.ZERO;
   for(var s:subs){
    long count=usage.sumForSubscription(s.getId(),start.atStartOfDay(zone).toInstant(),end.plusDays(1).atStartOfDay(zone).toInstant());
    var base=line(invoice,s,"Monthly "+s.getPlan().getName()+" plan",1,s.getPlan().getMonthlyPrice());invoice.getLines().add(base);subtotal=subtotal.add(base.getAmount());
    long over=Math.max(0,count-s.getPlan().getIncludedRequests());
    if(over>0){var overage=line(invoice,s,"Usage overage",over,s.getPlan().getOveragePricePerRequest());invoice.getLines().add(overage);subtotal=subtotal.add(overage.getAmount());}
   }
   invoice.setSubtotal(subtotal.setScale(2,RoundingMode.HALF_UP));invoice.setTax(BigDecimal.ZERO);invoice.setTotal(invoice.getSubtotal().add(invoice.getTax()));result.add(map(invoices.save(invoice)));
  });return result;
 }
 @Transactional(readOnly=true) public Page<BillingDtos.Response> list(UUID user,Pageable p){return invoices.findByDeveloperId(user,p).map(this::map);}
 @Transactional(readOnly=true) public BillingDtos.Response get(UUID user,UUID id,boolean admin){var i=invoices.findById(id).orElseThrow(()->new ResourceNotFoundException("Invoice not found"));if(!admin&&!i.getDeveloper().getId().equals(user))throw new AccessDeniedException("Not the invoice owner");return map(i);}
 @Transactional public BillingDtos.Response markPaid(UUID id){var i=invoices.findById(id).orElseThrow(()->new ResourceNotFoundException("Invoice not found"));i.setStatus(Invoice.Status.PAID);i.setPaidAt(Instant.now());return map(i);}
 private InvoiceLine line(Invoice i,Subscription s,String description,long qty,BigDecimal unit){var l=new InvoiceLine();l.setInvoice(i);l.setSubscription(s);l.setDescription(description);l.setQuantity(qty);l.setUnitPrice(unit);l.setAmount(unit.multiply(BigDecimal.valueOf(qty)).setScale(2,RoundingMode.HALF_UP));return l;}
 private BillingDtos.Response map(Invoice i){return new BillingDtos.Response(i.getId(),i.getInvoiceNumber(),i.getPeriodStart(),i.getPeriodEnd(),i.getStatus(),i.getSubtotal(),i.getTax(),i.getTotal(),i.getDueDate(),i.getPaidAt(),i.getLines().stream().map(l->new BillingDtos.Line(l.getSubscription().getId(),l.getDescription(),l.getQuantity(),l.getUnitPrice(),l.getAmount())).toList());}
}
