package com.acme.apimonetization.catalog;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;
@RestController @RequestMapping("/api/v1/admin/apis") @RequiredArgsConstructor @PreAuthorize("hasRole('ADMIN')")
public class AdminCatalogController {
 private final CatalogService service;
 @GetMapping Page<CatalogDtos.ApiResponse> list(@RequestParam(required=false)ApiStatus status,@PageableDefault(size=20,sort="createdAt",direction=Sort.Direction.DESC)Pageable p){return service.adminList(status,p);}
 @PostMapping("/{id}/review") CatalogDtos.ApiResponse review(@PathVariable UUID id,@Valid @RequestBody CatalogDtos.ReviewRequest r){return service.review(id,r);}
 @PostMapping("/{id}/deprecate") CatalogDtos.ApiResponse deprecate(@PathVariable UUID id){return service.lifecycle(id,ApiStatus.DEPRECATED);}
 @PostMapping("/{id}/retire") CatalogDtos.ApiResponse retire(@PathVariable UUID id){return service.lifecycle(id,ApiStatus.RETIRED);}
}
