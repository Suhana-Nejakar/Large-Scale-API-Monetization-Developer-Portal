package com.acme.apimonetization.apikey;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.UUID;
public final class ApiKeyDtos { private ApiKeyDtos(){}
 public record CreateRequest(@NotBlank @Size(max=100)String name,@Future Instant expiresAt){}
 public record KeyResponse(UUID id,String name,String prefix,boolean active,Instant expiresAt,Instant lastUsedAt,Instant createdAt){}
 public record IssuedKeyResponse(KeyResponse key,String plaintextKey,String warning){}
}
