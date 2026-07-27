package com.acme.apimonetization.analytics;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
@RestController @RequestMapping("/api/v1/analytics") @RequiredArgsConstructor
public class AnalyticsController {
 private final AnalyticsService service;
 @GetMapping("/dashboard") @PreAuthorize("hasAnyRole('ADMIN','API_PROVIDER')")
 public AnalyticsService.Dashboard dashboard(@RequestParam(required=false) Instant from,@RequestParam(required=false) Instant to){return service.dashboard(from,to);}
}
