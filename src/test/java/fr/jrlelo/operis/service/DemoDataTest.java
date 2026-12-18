package fr.jrlelo.operis.service;

import fr.jrlelo.operis.repository.*;

import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.*;

class DemoDataTest {
    @Test
    void skipExistingInstallation() {
        var accounts = mock(UserAccountRepository.class);
        var service = mock(AccountService.class);
        var projects = mock(ProjectRepository.class);
        var tasks = mock(TaskRepository.class);
        var profiles = mock(UserProfileRepository.class);
        when(accounts.existsByEmail("admin@operis.test")).thenReturn(true);
        new DemoData(service, accounts, profiles, projects, tasks).run(null);
        verifyNoInteractions(service, profiles, projects, tasks);
    }
}
