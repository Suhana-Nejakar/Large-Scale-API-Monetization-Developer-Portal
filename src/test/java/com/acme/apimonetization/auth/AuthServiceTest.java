package com.acme.apimonetization.auth;
import com.acme.apimonetization.common.ConflictException;
import com.acme.apimonetization.developer.*;
import com.acme.apimonetization.security.JwtService;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
 @Mock UserAccountRepository users; @Mock DeveloperProfileRepository profiles; @Mock PasswordEncoder encoder; @Mock JwtService jwt;
 @InjectMocks AuthService service;
 @Test void registerCreatesDeveloperProfileAndReturnsToken(){var req=new AuthDtos.RegisterRequest("Ada","ADA@example.com","verysecure1","Acme");when(users.existsByEmailIgnoreCase("ada@example.com")).thenReturn(false);when(encoder.encode(req.password())).thenReturn("hash");when(users.save(any())).thenAnswer(i->{var u=(UserAccount)i.getArgument(0);setId(u);return u;});when(jwt.create(any())).thenReturn("token");when(jwt.expiresInSeconds()).thenReturn(3600L);var result=service.register(req);assertEquals("ada@example.com",result.email());assertEquals("token",result.accessToken());verify(profiles).save(any());}
 @Test void duplicateEmailIsRejected(){when(users.existsByEmailIgnoreCase("ada@example.com")).thenReturn(true);assertThrows(ConflictException.class,()->service.register(new AuthDtos.RegisterRequest("Ada","ada@example.com","verysecure1",null)));}
 private void setId(UserAccount u){try{var f=com.acme.apimonetization.common.BaseEntity.class.getDeclaredField("id");f.setAccessible(true);f.set(u,java.util.UUID.randomUUID());}catch(Exception e){throw new RuntimeException(e);}}
}
