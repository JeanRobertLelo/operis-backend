package fr.jrlelo.operis.service;

import fr.jrlelo.operis.entity.*;
import fr.jrlelo.operis.exception.ApiException;
import fr.jrlelo.operis.mapper.ApiMapper;
import fr.jrlelo.operis.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProjectServiceTest {
    private final AccountService accounts=mock(AccountService.class);
    private final ProjectAccess access=mock(ProjectAccess.class);
    private final TaskRepository tasks=mock(TaskRepository.class);
    private final ProjectService service=new ProjectService(accounts,mock(UserAccountRepository.class),
        mock(ProjectRepository.class),tasks,access,new ApiMapper());
    private final UserAccount actor=mock(UserAccount.class);
    private final UserAccount owner=mock(UserAccount.class);
    private final Project project=new Project(owner,"Projet","Description");
    @BeforeEach void setup(){
        when(actor.getId()).thenReturn(2L);when(owner.getId()).thenReturn(1L);
        when(accounts.requireAccount("user@test.fr")).thenReturn(actor);
        when(accounts.requireAccount("owner@test.fr")).thenReturn(owner);
        when(access.write(10L,actor)).thenReturn(project);
        when(access.write(10L,owner)).thenReturn(project);
    }
    @Test void onlyOwnerMayArchive(){
        var e=assertThrows(ApiException.class,()->service.archive("user@test.fr",10L));
        assertEquals("OWNER_REQUIRED",e.getCode());assertFalse(project.isArchived());verifyNoInteractions(tasks);
    }
    @Test void unfinishedTasksPreventArchiving(){
        when(tasks.existsByProjectIdAndStatusNot(10L,TaskStatus.DONE)).thenReturn(true);
        var e=assertThrows(ApiException.class,()->service.archive("owner@test.fr",10L));
        assertEquals("UNFINISHED_TASKS",e.getCode());assertFalse(project.isArchived());
    }
    @Test void archiveWhenAllDone(){
        when(tasks.existsByProjectIdAndStatusNot(10L,TaskStatus.DONE)).thenReturn(false);
        service.archive("owner@test.fr",10L);assertTrue(project.isArchived());
    }
    @Test void cannotRemoveOwner(){
        var e=assertThrows(ApiException.class,()->service.removeMember("owner@test.fr",10L,1L));
        assertEquals("OWNER_IMMUTABLE",e.getCode());
    }
    @Test void historyRecordsOnlyRealStatusChanges(){
        var now=Instant.parse("2026-01-01T10:00:00Z");
        var task=new Task(project,owner,"Task","Description",null,now);
        task.changeStatus(TaskStatus.TODO,actor,now.plusSeconds(5));
        assertEquals(1,task.getHistoryTasks().size());
        task.changeStatus(TaskStatus.IN_PROGRESS,actor,now.plusSeconds(10));
        assertEquals(2,task.getHistoryTasks().size());assertSame(actor,task.getLastActor());
        assertEquals(now.plusSeconds(10),task.getUpdatedAt());
    }
    @Test void csvEscapesQuotesAndSpreadsheetFormulas(){
        assertEquals("\"a,\"\"b\"\"\"",CsvExportService.escape("a,\"b\""));
        assertEquals("\"'=2+2\"",CsvExportService.escape("=2+2"));
    }
}
