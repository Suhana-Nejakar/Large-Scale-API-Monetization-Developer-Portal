package com.acme.apimonetization.application;
import com.acme.apimonetization.auth.UserAccountRepository;
import com.acme.apimonetization.common.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service @RequiredArgsConstructor
public class ApplicationService {
 private final ConsumerApplicationRepository apps; private final UserAccountRepository users;
 @Transactional public ApplicationDtos.Response create(UUID user,ApplicationDtos.Request r){
  if(apps.existsByDeveloperIdAndNameIgnoreCase(user,r.name()))throw new ConflictException("Application name already exists");
  var a=new ConsumerApplication();a.setDeveloper(users.findById(user).orElseThrow());assign(a,r);return map(apps.save(a));
 }
 @Transactional(readOnly=true) public List<ApplicationDtos.Response> list(UUID user){return apps.findByDeveloperIdOrderByCreatedAtDesc(user).stream().map(this::map).toList();}
 @Transactional public ApplicationDtos.Response update(UUID user,UUID id,ApplicationDtos.Request r){var a=owned(user,id);assign(a,r);return map(a);}
 @Transactional public void delete(UUID user,UUID id){var a=owned(user,id);a.setActive(false);}
 ConsumerApplication owned(UUID user,UUID id){var a=apps.findById(id).orElseThrow(()->new ResourceNotFoundException("Application not found"));if(!a.getDeveloper().getId().equals(user))throw new AccessDeniedException("Not the application owner");return a;}
 private void assign(ConsumerApplication a,ApplicationDtos.Request r){a.setName(r.name().trim());a.setDescription(r.description());a.setCallbackUrl(r.callbackUrl());}
 private ApplicationDtos.Response map(ConsumerApplication a){return new ApplicationDtos.Response(a.getId(),a.getName(),a.getDescription(),a.getCallbackUrl(),a.isActive());}
}
