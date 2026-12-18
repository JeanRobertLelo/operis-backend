package fr.jrlelo.operis.service;

import fr.jrlelo.operis.repository.*;
import fr.jrlelo.operis.entity.*;
import fr.jrlelo.operis.exception.ApiException;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.*;

class CsvExportServiceTest {
    @Test
    void rejectInvertedDatesBeforeQueryingTasks() {
        var tasks = mock(TaskRepository.class);
        var service = new CsvExportService(mock(AccountService.class), mock(ProjectAccess.class),
                mock(SubscriptionService.class), tasks);
        var start = LocalDate.of(2026, 1, 2);
        assertEquals("INVALID_PERIOD", assertThrows(ApiException.class,
                () -> service.export("alice", 1L, TaskStatus.DONE, start, start.minusDays(1))).getCode());
        verifyNoInteractions(tasks);
    }
}
