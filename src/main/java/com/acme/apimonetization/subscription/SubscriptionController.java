package com.acme.apimonetization.subscription;
import com.acme.apimonetization.security.CurrentUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController @RequestMapping("/api/v1") @RequiredArgsConstructor
public class SubscriptionController {
 private final SubscriptionService service;
 @GetMapping("/plans") public List<SubscriptionDtos.PlanResponse> plans(){return service.plans();}
 @PostMapping("/subscriptions") public SubscriptionDtos.SubscriptionResponse subscribe(Authentication a,@Valid @RequestBody SubscriptionDtos.SubscribeRequest r){return service.subscribe(CurrentUser.id(a),r);}
 @GetMapping("/subscriptions") public List<SubscriptionDtos.SubscriptionResponse> list(Authentication a){return service.list(CurrentUser.id(a));}
 @PatchMapping("/subscriptions/{id}/plan") public SubscriptionDtos.SubscriptionResponse change(Authentication a,@PathVariable UUID id,@Valid @RequestBody SubscriptionDtos.ChangePlanRequest r){return service.changePlan(CurrentUser.id(a),id,r.planId());}
 @PostMapping("/subscriptions/{id}/cancel") public SubscriptionDtos.SubscriptionResponse cancel(Authentication a,@PathVariable UUID id){return service.cancel(CurrentUser.id(a),id);}
}
