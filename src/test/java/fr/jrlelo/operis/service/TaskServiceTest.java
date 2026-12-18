package fr.jrlelo.operis.service;

import fr.jrlelo.operis.repository.*;
import fr.jrlelo.operis.entity.*;
import fr.jrlelo.operis.exception.ApiException;
import fr.jrlelo.operis.mapper.ApiMapper;
import java.time.Clock;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.*;

class TaskServiceTest {
    @Test
    void rejectTaskFromDifferentProject() {
        var accounts = mock(AccountService.class);
        var actor = mock(UserAccount.class);
        when(accounts.requireAccount("alice")).thenReturn(actor);
        var tasks = mock(TaskRepository.class);
        var access = mock(ProjectAccess.class);
        var service = new TaskService(accounts, access, tasks, mock(ApiMapper.class), Clock.systemUTC());
        assertEquals("TASK_NOT_FOUND", assertThrows(ApiException.class,
                () -> service.get("alice", 5L, 9L)).getCode());
        var order = inOrder(access, tasks);
        order.verify(access).read(5L, actor);
        order.verify(tasks).findByIdAndProjectId(9L, 5L);
    }
}
