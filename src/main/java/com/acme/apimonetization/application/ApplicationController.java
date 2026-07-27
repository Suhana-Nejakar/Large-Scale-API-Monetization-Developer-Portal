package com.acme.apimonetization.application;
import com.acme.apimonetization.security.CurrentUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController @RequestMapping("/api/v1/applications") @RequiredArgsConstructor
public class ApplicationController {
 private final ApplicationService service;
 @PostMapping public ResponseEntity<ApplicationDtos.Response> create(Authentication a,@Valid @RequestBody ApplicationDtos.Request r){return ResponseEntity.status(201).body(service.create(CurrentUser.id(a),r));}
 @GetMapping public List<ApplicationDtos.Response> list(Authentication a){return service.list(CurrentUser.id(a));}
 @PutMapping("/{id}") public ApplicationDtos.Response update(Authentication a,@PathVariable UUID id,@Valid @RequestBody ApplicationDtos.Request r){return service.update(CurrentUser.id(a),id,r);}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(Authentication a,@PathVariable UUID id){service.delete(CurrentUser.id(a),id);}
}
