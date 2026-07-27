package com.acme.apimonetization.analytics;
import com.acme.apimonetization.auth.UserAccountRepository;
import com.acme.apimonetization.billing.InvoiceRepository;
import com.acme.apimonetization.catalog.PublishedApiRepository;
import com.acme.apimonetization.subscription.SubscriptionRepository;
import com.acme.apimonetization.usage.UsageEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.util.*;

@Service @RequiredArgsConstructor
public class AnalyticsService {
 private final UsageEventRepository usage; private final UserAccountRepository users; private final PublishedApiRepository apis;
 private final SubscriptionRepository subscriptions; private final InvoiceRepository invoices;
 public record Dashboard(long requests,double averageLatencyMs,long errors,double errorRate,long developers,long apis,long subscriptions,long invoices,Instant from,Instant to){}
 @Transactional(readOnly=true) public Dashboard dashboard(Instant from,Instant to){
  if(from==null)from=Instant.now().minus(Duration.ofDays(30));if(to==null)to=Instant.now();
  Object[] row=usage.platformTotals(from,to);long requests=((Number)row[0]).longValue();double latency=((Number)row[1]).doubleValue();long errors=row[2]==null?0:((Number)row[2]).longValue();
  return new Dashboard(requests,latency,errors,requests==0?0:(errors*100.0/requests),users.count(),apis.count(),subscriptions.count(),invoices.count(),from,to);
 }
}
