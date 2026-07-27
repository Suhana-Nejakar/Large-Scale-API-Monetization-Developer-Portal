package com.acme.apimonetization.audit;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/v1/admin/audit-logs") @PreAuthorize("hasRole('ADMIN')") @RequiredArgsConstructor
public class AdminAuditController {
 private final AuditLogRepository logs;
 @GetMapping public Page<AuditLog> list(@PageableDefault(size=50) Pageable pageable){return logs.findAllByOrderByCreatedAtDesc(pageable);}
}
