package com.acme.apimonetization.subscription;
import com.acme.apimonetization.application.ConsumerApplicationRepository;
import com.acme.apimonetization.catalog.*;
import com.acme.apimonetization.common.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.util.*;

@Service @RequiredArgsConstructor
public class SubscriptionService {
 private final SubscriptionRepository subscriptions; private final PlanRepository plans;
 private final ConsumerApplicationRepository apps; private final PublishedApiRepository apis;
 @Transactional(readOnly=true) public List<SubscriptionDtos.PlanResponse> plans(){return plans.findByActiveTrueOrderByMonthlyPriceAsc().stream().map(this::plan).toList();}
 @Transactional public SubscriptionDtos.SubscriptionResponse subscribe(UUID user,SubscriptionDtos.SubscribeRequest r){
  if(subscriptions.findByApplicationIdAndApiId(r.applicationId(),r.apiId()).isPresent())throw new ConflictException("Application is already subscribed to this API");
  var app=apps.findById(r.applicationId()).orElseThrow(()->new ResourceNotFoundException("Application not found"));
  if(!app.getDeveloper().getId().equals(user))throw new AccessDeniedException("Not the application owner");
  var api=apis.findById(r.apiId()).orElseThrow(()->new ResourceNotFoundException("API not found"));
  if(api.getStatus()!=ApiStatus.PUBLISHED)throw new ConflictException("API is not available for subscription");
  var s=new Subscription();s.setDeveloper(app.getDeveloper());s.setApplication(app);s.setApi(api);s.setPlan(activePlan(r.planId()));
  var today=LocalDate.now(ZoneOffset.UTC);s.setCurrentPeriodStart(today.withDayOfMonth(1));s.setCurrentPeriodEnd(today.withDayOfMonth(1).plusMonths(1).minusDays(1));
  return map(subscriptions.save(s));
 }
 @Transactional(readOnly=true) public List<SubscriptionDtos.SubscriptionResponse> list(UUID user){return subscriptions.findByDeveloperIdOrderByCreatedAtDesc(user).stream().map(this::map).toList();}
 @Transactional public SubscriptionDtos.SubscriptionResponse changePlan(UUID user,UUID id,UUID planId){var s=owned(user,id);s.setPlan(activePlan(planId));return map(s);}
 @Transactional public SubscriptionDtos.SubscriptionResponse cancel(UUID user,UUID id){var s=owned(user,id);s.setCancelAtPeriodEnd(true);return map(s);}
 Subscription owned(UUID user,UUID id){var s=subscriptions.findById(id).orElseThrow(()->new ResourceNotFoundException("Subscription not found"));if(!s.getDeveloper().getId().equals(user))throw new AccessDeniedException("Not the subscription owner");return s;}
 private Plan activePlan(UUID id){var p=plans.findById(id).orElseThrow(()->new ResourceNotFoundException("Plan not found"));if(!p.isActive())throw new ConflictException("Plan is inactive");return p;}
 private SubscriptionDtos.PlanResponse plan(Plan p){return new SubscriptionDtos.PlanResponse(p.getId(),p.getCode(),p.getName(),p.getMonthlyPrice(),p.getIncludedRequests(),p.getOveragePricePerRequest(),p.getRateLimitPerMinute(),p.isActive());}
 private SubscriptionDtos.SubscriptionResponse map(Subscription s){return new SubscriptionDtos.SubscriptionResponse(s.getId(),s.getApplication().getId(),s.getApi().getId(),s.getApi().getName(),plan(s.getPlan()),s.getStatus(),s.getCurrentPeriodStart(),s.getCurrentPeriodEnd(),s.isCancelAtPeriodEnd());}
}
