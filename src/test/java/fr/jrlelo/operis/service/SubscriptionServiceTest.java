package fr.jrlelo.operis.service;

import fr.jrlelo.operis.repository.*;
import fr.jrlelo.operis.entity.*;
import fr.jrlelo.operis.exception.ApiException;
import fr.jrlelo.operis.mapper.ApiMapper;
import java.time.Clock;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.*;

class SubscriptionServiceTest {
    @Test
    void rejectPremiumWithoutPayment() {
        var accounts = mock(AccountService.class);
        var actor = mock(UserAccount.class);
        when(actor.getId()).thenReturn(1L);
        when(accounts.requireAccount("alice")).thenReturn(actor);
        var subscriptions = mock(UserSubscriptionRepository.class);
        var current = mock(UserSubscription.class);
        when(subscriptions.findByAccountId(1L)).thenReturn(Optional.of(current));
        var plans = mock(SubscriptionRepository.class);
        var service = new SubscriptionService(accounts, subscriptions, plans, mock(ApiMapper.class),
                Clock.systemUTC(), false);
        assertEquals("PAYMENT_REQUIRED", assertThrows(ApiException.class,
                () -> service.change("alice", Plan.PREMIUM)).getCode());
        verifyNoInteractions(plans, current);
    }
}
