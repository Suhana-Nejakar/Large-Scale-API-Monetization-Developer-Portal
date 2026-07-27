package com.acme.apimonetization.usage;
import com.acme.apimonetization.common.*;
import com.acme.apimonetization.subscription.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;

@Service @RequiredArgsConstructor
public class UsageService {
 private final UsageEventRepository events; private final SubscriptionRepository subscriptions;
 private final ObjectProvider<KafkaTemplate<String,Object>> kafka;
 @Value("${app.usage-topic:api-usage-events}") private String topic;
 @Value("${app.usage.kafka-enabled:true}") private boolean kafkaEnabled;
 public UsageDtos.Accepted ingest(UsageDtos.Request r){
  if(events.existsByEventId(r.eventId()))return new UsageDtos.Accepted(r.eventId(),"DUPLICATE");
  if(!subscriptions.existsById(r.subscriptionId()))throw new ResourceNotFoundException("Subscription not found");
  var template=kafka.getIfAvailable();
  if(kafkaEnabled&&template!=null){template.send(topic,r.subscriptionId().toString(),r);return new UsageDtos.Accepted(r.eventId(),"QUEUED");}
  persist(r);return new UsageDtos.Accepted(r.eventId(),"PROCESSED");
 }
 @Transactional public void persist(UsageDtos.Request r){
  if(events.existsByEventId(r.eventId()))return;
  var s=subscriptions.findById(r.subscriptionId()).orElseThrow(()->new ResourceNotFoundException("Subscription not found"));
  var u=new UsageEvent();u.setEventId(r.eventId());u.setSubscription(s);u.setApi(s.getApi());u.setApplication(s.getApplication());
  u.setRequestCount(r.requestCount());u.setResponseStatus(r.responseStatus());u.setLatencyMs(r.latencyMs());u.setOccurredAt(r.occurredAt());events.save(u);
 }
 @Transactional(readOnly=true) public long periodUsage(Subscription s){
  var zone=ZoneOffset.UTC;return events.sumForSubscription(s.getId(),s.getCurrentPeriodStart().atStartOfDay(zone).toInstant(),s.getCurrentPeriodEnd().plusDays(1).atStartOfDay(zone).toInstant());
 }
}
