package com.acme.apimonetization.billing;
import com.acme.apimonetization.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;
@RestController @RequestMapping("/api/v1/invoices") @RequiredArgsConstructor
public class BillingController {
 private final BillingService service;
 @GetMapping public Page<BillingDtos.Response> list(Authentication a,@PageableDefault(sort="createdAt",direction=Sort.Direction.DESC) Pageable p){return service.list(CurrentUser.id(a),p);}
 @GetMapping("/{id}") public BillingDtos.Response get(Authentication a,@PathVariable UUID id){return service.get(CurrentUser.id(a),id,false);}
}
