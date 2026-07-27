package com.acme.apimonetization.usage;
import com.acme.apimonetization.common.ResourceNotFoundException;
import com.acme.apimonetization.subscription.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import java.time.*;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

@Service @RequiredArgsConstructor
public class QuotaService {
 private final SubscriptionRepository subscriptions; private final UsageService usage;
 private final org.springframework.beans.factory.ObjectProvider<StringRedisTemplate> redisProvider;
 private final ConcurrentMap<String,AtomicLong> fallback=new ConcurrentHashMap<>();
 public UsageDtos.QuotaResponse check(UUID id){
  var s=subscriptions.findById(id).orElseThrow(()->new ResourceNotFoundException("Subscription not found"));
  if(s.getStatus()!=Subscription.Status.ACTIVE)return response(false,0,s,"SUBSCRIPTION_INACTIVE");
  var minute=Instant.now().getEpochSecond()/60;var key="rate:"+id+":"+minute;long minuteCount=increment(key,Duration.ofMinutes(2));
  long used=usage.periodUsage(s);boolean withinRate=minuteCount<=s.getPlan().getRateLimitPerMinute();
  return response(withinRate,used,s,withinRate?"ALLOWED":"RATE_LIMIT_EXCEEDED");
 }
 private long increment(String key,Duration ttl){
  var redis=redisProvider.getIfAvailable();
  if(redis!=null)try{Long n=redis.opsForValue().increment(key);if(n!=null&&n==1)redis.expire(key,ttl);return n==null?1:n;}catch(RuntimeException ignored){}
  return fallback.computeIfAbsent(key,k->new AtomicLong()).incrementAndGet();
 }
 private UsageDtos.QuotaResponse response(boolean allowed,long used,Subscription s,String reason){
  long included=s.getPlan().getIncludedRequests(),remaining=Math.max(0,included-used);
  return new UsageDtos.QuotaResponse(allowed,used,included,remaining,s.getPlan().getRateLimitPerMinute(),reason);
 }
}
