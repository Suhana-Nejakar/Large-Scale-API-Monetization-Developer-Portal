package com.acme.apimonetization.catalog;
import com.acme.apimonetization.auth.*;
import com.acme.apimonetization.common.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.*;

@Service @RequiredArgsConstructor
public class CatalogService {
 private final PublishedApiRepository apis; private final ApiVersionRepository versions; private final UserAccountRepository users;
 @Transactional(readOnly=true) public Page<CatalogDtos.ApiResponse> catalog(String q,String tag,Pageable p){ return apis.search(ApiStatus.PUBLISHED,blank(q),blank(tag),p).map(this::map); }
 @Transactional(readOnly=true) public CatalogDtos.ApiResponse getPublished(UUID id){ var a=get(id); if(a.getStatus()!=ApiStatus.PUBLISHED && a.getStatus()!=ApiStatus.DEPRECATED) throw new ResourceNotFoundException("API not found"); return map(a); }
 @Transactional public CatalogDtos.ApiResponse create(UUID ownerId,CatalogDtos.ApiRequest r){
   if(apis.existsBySlugIgnoreCase(r.slug())) throw new ConflictException("API slug already exists");
   var a=new PublishedApi(); assign(a,r); a.setOwner(users.findById(ownerId).orElseThrow(()->new ResourceNotFoundException("Owner not found"))); return map(apis.save(a));
 }
 @Transactional public CatalogDtos.ApiResponse update(UUID id,UUID actorId,boolean admin,CatalogDtos.ApiRequest r){ var a=get(id); authorize(a,actorId,admin); if(a.getStatus()!=ApiStatus.DRAFT&&a.getStatus()!=ApiStatus.REJECTED) throw new ConflictException("Only draft or rejected APIs can be edited"); if(!a.getSlug().equalsIgnoreCase(r.slug())&&apis.existsBySlugIgnoreCase(r.slug())) throw new ConflictException("API slug already exists"); assign(a,r); return map(a); }
 @Transactional public CatalogDtos.ApiResponse addVersion(UUID id,UUID actorId,boolean admin,CatalogDtos.VersionRequest r){ var a=get(id); authorize(a,actorId,admin); var v=new ApiVersion(); v.setApi(a); v.setVersionName(r.versionName());v.setEndpointUrl(r.endpointUrl());v.setChangelog(r.changelog());versions.save(v);return map(a); }
 @Transactional public CatalogDtos.ApiResponse submit(UUID id,UUID actorId){ var a=get(id);authorize(a,actorId,false);if(a.getStatus()!=ApiStatus.DRAFT&&a.getStatus()!=ApiStatus.REJECTED)throw new ConflictException("API cannot be submitted from current status");if(versions.findByApiIdOrderByCreatedAtDesc(id).isEmpty())throw new ConflictException("At least one API version is required");a.setStatus(ApiStatus.PENDING_APPROVAL);a.setReviewComment(null);return map(a); }
 @Transactional public CatalogDtos.ApiResponse review(UUID id,CatalogDtos.ReviewRequest r){ if(r.decision()!=ApiStatus.PUBLISHED&&r.decision()!=ApiStatus.REJECTED)throw new IllegalArgumentException("Decision must be PUBLISHED or REJECTED");var a=get(id);if(a.getStatus()!=ApiStatus.PENDING_APPROVAL)throw new ConflictException("API is not pending approval");a.setStatus(r.decision());a.setReviewComment(r.comment());return map(a); }
 @Transactional public CatalogDtos.ApiResponse lifecycle(UUID id,ApiStatus target){var a=get(id);boolean valid=(target==ApiStatus.DEPRECATED&&a.getStatus()==ApiStatus.PUBLISHED)||(target==ApiStatus.RETIRED&&(a.getStatus()==ApiStatus.PUBLISHED||a.getStatus()==ApiStatus.DEPRECATED));if(!valid)throw new ConflictException("Invalid lifecycle transition");a.setStatus(target);var now=Instant.now();versions.findByApiIdOrderByCreatedAtDesc(id).forEach(v->{if(target==ApiStatus.DEPRECATED)v.setDeprecatedAt(now);else v.setRetiredAt(now);});return map(a);}
 @Transactional(readOnly=true) public Page<CatalogDtos.ApiResponse> adminList(ApiStatus status,Pageable p){return status==null?apis.findAll(p).map(this::map):apis.search(status,null,null,p).map(this::map);}
 private PublishedApi get(UUID id){return apis.findById(id).orElseThrow(()->new ResourceNotFoundException("API not found"));}
 private void authorize(PublishedApi a,UUID actor,boolean admin){if(!admin&&!a.getOwner().getId().equals(actor))throw new org.springframework.security.access.AccessDeniedException("Not the API owner");}
 private void assign(PublishedApi a,CatalogDtos.ApiRequest r){a.setSlug(r.slug().toLowerCase(Locale.ROOT));a.setName(r.name().trim());a.setDescription(r.description().trim());a.setBaseUrl(r.baseUrl());a.setDocumentationUrl(r.documentationUrl());a.setTags(r.tags()==null?new HashSet<>():new HashSet<>(r.tags()));}
 private CatalogDtos.ApiResponse map(PublishedApi a){var vs=versions.findByApiIdOrderByCreatedAtDesc(a.getId()).stream().map(v->new CatalogDtos.VersionResponse(v.getId(),v.getVersionName(),v.getEndpointUrl(),v.getChangelog(),v.getDeprecatedAt(),v.getRetiredAt())).toList();return new CatalogDtos.ApiResponse(a.getId(),a.getSlug(),a.getName(),a.getDescription(),a.getBaseUrl(),a.getDocumentationUrl(),Set.copyOf(a.getTags()),a.getStatus(),a.getOwner().getId(),a.getReviewComment(),a.getCreatedAt(),a.getUpdatedAt(),vs);}
 private String blank(String v){return v==null||v.isBlank()?null:v.trim();}
}
