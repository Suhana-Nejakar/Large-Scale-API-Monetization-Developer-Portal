package com.acme.apimonetization.application;
import jakarta.validation.constraints.*;
import java.util.UUID;
public final class ApplicationDtos {
 private ApplicationDtos(){}
 public record Request(@NotBlank @Size(max=120) String name,@Size(max=500) String description,@Size(max=500) String callbackUrl){}
 public record Response(UUID id,String name,String description,String callbackUrl,boolean active){}
}
