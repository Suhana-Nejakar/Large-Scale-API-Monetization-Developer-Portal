package com.acme.apimonetization.catalog;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.*;
public final class CatalogDtos {
 private CatalogDtos() {}
 public record ApiRequest(@NotBlank @Pattern(regexp="^[a-z0-9]+(?:-[a-z0-9]+)*$") @Size(max=100) String slug,
   @NotBlank @Size(max=150) String name,@NotBlank @Size(max=2000) String description,
   @NotBlank @Pattern(regexp="^https?://.+") @Size(max=500) String baseUrl,
   @Pattern(regexp="^$|https?://.+") @Size(max=500) String documentationUrl,@Size(max=20) Set<@NotBlank @Size(max=50) String> tags) {}
 public record ApiResponse(UUID id,String slug,String name,String description,String baseUrl,String documentationUrl,Set<String> tags,
   ApiStatus status,UUID ownerId,String reviewComment,Instant createdAt,Instant updatedAt,List<VersionResponse> versions) {}
 public record VersionRequest(@NotBlank @Size(max=40) String versionName,@NotBlank @Pattern(regexp="^https?://.+") @Size(max=500) String endpointUrl,@Size(max=10000) String changelog) {}
 public record VersionResponse(UUID id,String versionName,String endpointUrl,String changelog,Instant deprecatedAt,Instant retiredAt) {}
 public record ReviewRequest(@NotNull ApiStatus decision,@Size(max=500) String comment) {}
}
