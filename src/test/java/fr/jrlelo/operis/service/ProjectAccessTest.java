package fr.jrlelo.operis.service;

import fr.jrlelo.operis.repository.*;
import fr.jrlelo.operis.entity.*;
import fr.jrlelo.operis.exception.ApiException;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.*;

class ProjectAccessTest {
    @Test
    void rejectWritesOnArchivedProject() {
        var projects = mock(ProjectRepository.class);
        var actor = mock(UserAccount.class);
        when(actor.getId()).thenReturn(1L);
        var project = new Project(actor, "Archives", "Description");
        project.archive();
        when(projects.lockById(2L)).thenReturn(Optional.of(project));
        var access = new ProjectAccess(projects, mock(UserAccountRepository.class));
        assertEquals("PROJECT_ARCHIVED", assertThrows(ApiException.class,
                () -> access.write(2L, actor)).getCode());
    }
}
