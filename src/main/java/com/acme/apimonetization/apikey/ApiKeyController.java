package com.acme.apimonetization.apikey;
import com.acme.apimonetization.security.CurrentUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api/v1/api-keys") @RequiredArgsConstructor
public class ApiKeyController {
 private final ApiKeyService service;
 @PostMapping ResponseEntity<ApiKeyDtos.IssuedKeyResponse> create(Authentication a,@Valid @RequestBody ApiKeyDtos.CreateRequest r){return ResponseEntity.status(HttpStatus.CREATED).body(service.create(CurrentUser.id(a),r));}
 @GetMapping List<ApiKeyDtos.KeyResponse> list(Authentication a){return service.list(CurrentUser.id(a));}
 @PostMapping("/{id}/regenerate") ApiKeyDtos.IssuedKeyResponse regenerate(Authentication a,@PathVariable UUID id){return service.regenerate(CurrentUser.id(a),id);}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) void revoke(Authentication a,@PathVariable UUID id){service.revoke(CurrentUser.id(a),id);}
}
