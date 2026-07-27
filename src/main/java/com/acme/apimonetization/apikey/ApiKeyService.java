package com.acme.apimonetization.apikey;
import com.acme.apimonetization.auth.UserAccountRepository;
import com.acme.apimonetization.common.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.time.Instant;
import java.util.*;

@Service
public class ApiKeyService {
 private final ApiKeyRepository keys; private final UserAccountRepository users; private final String pepper; private final SecureRandom random=new SecureRandom();
 public ApiKeyService(ApiKeyRepository keys,UserAccountRepository users,@Value("${app.api-key-pepper}")String pepper){this.keys=keys;this.users=users;this.pepper=pepper;}
 @Transactional public ApiKeyDtos.IssuedKeyResponse create(UUID userId,ApiKeyDtos.CreateRequest r){return issue(userId,r.name(),r.expiresAt());}
 @Transactional(readOnly=true) public List<ApiKeyDtos.KeyResponse> list(UUID userId){return keys.findByDeveloperIdOrderByCreatedAtDesc(userId).stream().map(this::map).toList();}
 @Transactional public ApiKeyDtos.IssuedKeyResponse regenerate(UUID userId,UUID id){var old=owned(userId,id);old.setActive(false);old.setRevokedAt(Instant.now());return issue(userId,old.getName(),old.getExpiresAt());}
 @Transactional public void revoke(UUID userId,UUID id){var key=owned(userId,id);key.setActive(false);key.setRevokedAt(Instant.now());}
 private ApiKeyDtos.IssuedKeyResponse issue(UUID userId,String name,Instant expires){
   var raw=new byte[32];random.nextBytes(raw);var plaintext="ak_live_"+Base64.getUrlEncoder().withoutPadding().encodeToString(raw);var key=new ApiKey();
   key.setDeveloper(users.findById(userId).orElseThrow(()->new ResourceNotFoundException("Developer not found")));key.setName(name.trim());key.setKeyPrefix(plaintext.substring(0,16));key.setKeyHash(hash(plaintext));key.setExpiresAt(expires);key=keys.save(key);
   return new ApiKeyDtos.IssuedKeyResponse(map(key),plaintext,"Store this key securely. It will not be shown again.");
 }
 private ApiKey owned(UUID userId,UUID id){var k=keys.findById(id).orElseThrow(()->new ResourceNotFoundException("API key not found"));if(!k.getDeveloper().getId().equals(userId))throw new AccessDeniedException("Not the API key owner");return k;}
 private String hash(String key){try{var d=MessageDigest.getInstance("SHA-256");return HexFormat.of().formatHex(d.digest((key+pepper).getBytes(StandardCharsets.UTF_8)));}catch(NoSuchAlgorithmException e){throw new IllegalStateException(e);}}
 private ApiKeyDtos.KeyResponse map(ApiKey k){return new ApiKeyDtos.KeyResponse(k.getId(),k.getName(),k.getKeyPrefix(),k.isActive(),k.getExpiresAt(),k.getLastUsedAt(),k.getCreatedAt());}
}
