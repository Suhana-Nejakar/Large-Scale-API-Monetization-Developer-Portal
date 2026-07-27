package com.acme.apimonetization.catalog;
import com.acme.apimonetization.security.CurrentUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController @RequiredArgsConstructor
public class CatalogController {
 private final CatalogService service;
 @GetMapping("/api/v1/catalog") Page<CatalogDtos.ApiResponse> catalog(@RequestParam(required=false)String q,@RequestParam(required=false)String tag,@PageableDefault(size=20,sort="name")Pageable p){return service.catalog(q,tag,p);}
 @GetMapping("/api/v1/catalog/{id}") CatalogDtos.ApiResponse get(@PathVariable UUID id){return service.getPublished(id);}
 @PostMapping("/api/v1/apis") @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('API_PROVIDER','ADMIN')")
 CatalogDtos.ApiResponse create(Authentication a,@Valid @RequestBody CatalogDtos.ApiRequest r){return service.create(CurrentUser.id(a),r);}
 @PutMapping("/api/v1/apis/{id}") @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('API_PROVIDER','ADMIN')")
 CatalogDtos.ApiResponse update(@PathVariable UUID id,Authentication a,@Valid @RequestBody CatalogDtos.ApiRequest r){return service.update(id,CurrentUser.id(a),isAdmin(a),r);}
 @PostMapping("/api/v1/apis/{id}/versions") @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('API_PROVIDER','ADMIN')")
 CatalogDtos.ApiResponse version(@PathVariable UUID id,Authentication a,@Valid @RequestBody CatalogDtos.VersionRequest r){return service.addVersion(id,CurrentUser.id(a),isAdmin(a),r);}
 @PostMapping("/api/v1/apis/{id}/submit") @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('API_PROVIDER','ADMIN')")
 CatalogDtos.ApiResponse submit(@PathVariable UUID id,Authentication a){return service.submit(id,CurrentUser.id(a));}
 private boolean isAdmin(Authentication a){return a.getAuthorities().stream().anyMatch(x->x.getAuthority().equals("ROLE_ADMIN"));}
}
