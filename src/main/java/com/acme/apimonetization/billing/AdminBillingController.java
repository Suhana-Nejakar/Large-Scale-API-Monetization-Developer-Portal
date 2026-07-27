package com.acme.apimonetization.billing;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.*;
@RestController @RequestMapping("/api/v1/admin/billing") @PreAuthorize("hasRole('ADMIN')") @RequiredArgsConstructor
public class AdminBillingController {
 private final BillingService service;
 @PostMapping("/generate") public List<BillingDtos.Response> generate(@RequestParam LocalDate month){return service.generate(month);}
 @PostMapping("/invoices/{id}/paid") public BillingDtos.Response paid(@PathVariable UUID id){return service.markPaid(id);}
}
