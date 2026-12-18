package fr.jrlelo.operis.repository;
import fr.jrlelo.operis.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.*;
import java.time.Instant;

public interface TaskRepository extends JpaRepository<Task,Long> {
    Optional<Task> findByIdAndProjectId(Long id,Long projectId);
    List<Task> findByProjectIdOrderById(Long projectId);
    boolean existsByProjectIdAndStatusNot(Long projectId,TaskStatus status);
    boolean existsByProjectIdAndAssignedToId(Long projectId,Long accountId);
    @Query("""
        select t from Task t where t.project.id=:projectId and exists (
          select h.id from TaskStatusHistory h where h.task=t and h.status=:status
            and h.createdAt>=:start and h.createdAt<:endExclusive
        ) order by t.id
        """)
    List<Task> findForExport(@Param("projectId") Long projectId,@Param("status") TaskStatus status,
                             @Param("start") Instant start,@Param("endExclusive") Instant endExclusive);
}
