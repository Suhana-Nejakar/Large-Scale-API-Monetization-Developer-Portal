package com.acme.apimonetization.audit;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.UUID;

@Component @RequiredArgsConstructor
public class AuditFilter extends OncePerRequestFilter {
 private final AuditLogRepository logs;
 @Override protected void doFilterInternal(HttpServletRequest req,HttpServletResponse res,FilterChain chain)throws ServletException,IOException{
  chain.doFilter(req,res);
  if(isMutation(req.getMethod())&&res.getStatus()<400){
   var auth=SecurityContextHolder.getContext().getAuthentication();
   if(auth!=null&&auth.isAuthenticated()&&auth.getName()!=null){
    try{var l=new AuditLog();l.setActorId(UUID.fromString(auth.getName()));l.setAction(req.getMethod());l.setEntityType("HTTP_REQUEST");l.setDetails(req.getRequestURI()+" status="+res.getStatus());logs.save(l);}catch(RuntimeException ignored){}
   }
  }
 }
 private boolean isMutation(String m){return "POST".equals(m)||"PUT".equals(m)||"PATCH".equals(m)||"DELETE".equals(m);}
}
