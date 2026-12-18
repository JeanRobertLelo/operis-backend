package fr.jrlelo.operis.service;

import fr.jrlelo.operis.repository.*;
import fr.jrlelo.operis.entity.*;
import fr.jrlelo.operis.exception.ApiException;
import fr.jrlelo.operis.mapper.ApiMapper;
import java.time.Clock;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.*;

class AccountServiceTest {
    @Test
    void rejectDuplicateEmailAfterNormalization() {
        var accounts = mock(UserAccountRepository.class);
        var service = new AccountService(accounts, mock(UserProfileRepository.class),
                mock(SubscriptionRepository.class), mock(UserSubscriptionRepository.class),
                mock(org.springframework.security.crypto.password.PasswordEncoder.class),
                mock(org.springframework.security.oauth2.jwt.JwtEncoder.class), mock(ApiMapper.class),
                Clock.systemUTC(), "test", 3600);
        when(accounts.existsByEmail("alice@example.test")).thenReturn(true);
        var error = assertThrows(ApiException.class, () ->
                service.createAccount(" Alice@Example.test ", "Password1!", Role.USER, Plan.FREE));
        assertEquals("EMAIL_ALREADY_EXISTS", error.getCode());
        verify(accounts, never()).saveAndFlush(any());
    }
}
