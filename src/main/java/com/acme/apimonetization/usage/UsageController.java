package com.acme.apimonetization.usage;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import java.util.UUID;
@RestController @RequestMapping("/api/v1/usage") @RequiredArgsConstructor
public class UsageController {
 private final UsageService usage; private final QuotaService quota;
 @PostMapping("/events") @PreAuthorize("hasAnyRole('ADMIN','API_PROVIDER')") public ResponseEntity<UsageDtos.Accepted> track(@Valid @RequestBody UsageDtos.Request r){return ResponseEntity.accepted().body(usage.ingest(r));}
 @PostMapping("/quota/{subscriptionId}/check") @PreAuthorize("hasAnyRole('ADMIN','API_PROVIDER')") public UsageDtos.QuotaResponse check(@PathVariable UUID subscriptionId){return quota.check(subscriptionId);}
}
