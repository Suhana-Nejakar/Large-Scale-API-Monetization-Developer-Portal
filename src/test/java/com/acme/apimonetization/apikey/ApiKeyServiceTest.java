package com.acme.apimonetization.apikey;
import com.acme.apimonetization.auth.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class ApiKeyServiceTest {
 @Mock ApiKeyRepository keys;@Mock UserAccountRepository users;
 @Test void plaintextIsReturnedOnceButOnlyHashIsPersisted(){var user=new UserAccount();when(users.findById(any())).thenReturn(Optional.of(user));when(keys.save(any())).thenAnswer(i->{var k=(ApiKey)i.getArgument(0);setId(k);return k;});var service=new ApiKeyService(keys,users,"pepper");var issued=service.create(UUID.randomUUID(),new ApiKeyDtos.CreateRequest("CI key",null));assertTrue(issued.plaintextKey().startsWith("ak_live_"));var captor=ArgumentCaptor.forClass(ApiKey.class);verify(keys).save(captor.capture());assertEquals(64,captor.getValue().getKeyHash().length());assertFalse(captor.getValue().getKeyHash().contains(issued.plaintextKey()));}
 private void setId(ApiKey k){try{var f=com.acme.apimonetization.common.BaseEntity.class.getDeclaredField("id");f.setAccessible(true);f.set(k,UUID.randomUUID());}catch(Exception e){throw new RuntimeException(e);}}
}
