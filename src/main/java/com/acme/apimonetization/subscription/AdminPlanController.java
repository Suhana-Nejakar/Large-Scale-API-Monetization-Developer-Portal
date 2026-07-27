package com.acme.apimonetization.subscription;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController @RequestMapping("/api/v1/admin/plans") @PreAuthorize("hasRole('ADMIN')") @RequiredArgsConstructor
public class AdminPlanController {
 private final PlanRepository plans;
 @GetMapping public List<Plan> all(){return plans.findAll();}
 @PostMapping public Plan create(@Valid @RequestBody SubscriptionDtos.PlanRequest r){return plans.save(assign(new Plan(),r));}
 @PutMapping("/{id}") public Plan update(@PathVariable UUID id,@Valid @RequestBody SubscriptionDtos.PlanRequest r){return plans.save(assign(plans.findById(id).orElseThrow(),r));}
 private Plan assign(Plan p,SubscriptionDtos.PlanRequest r){p.setCode(r.code().toUpperCase(Locale.ROOT));p.setName(r.name());p.setMonthlyPrice(r.monthlyPrice());p.setIncludedRequests(r.includedRequests());p.setOveragePricePerRequest(r.overagePricePerRequest());p.setRateLimitPerMinute(r.rateLimitPerMinute());p.setActive(r.active());return p;}
}
