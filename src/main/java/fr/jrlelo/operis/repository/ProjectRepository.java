package fr.jrlelo.operis.repository;
import fr.jrlelo.operis.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.*;
import java.time.Instant;

public interface ProjectRepository extends JpaRepository<Project,Long> {
    @Query("select distinct p from Project p join p.members m where m.id=:accountId and p.archived=:archived order by p.id")
    List<Project> findVisible(@Param("accountId") Long accountId,@Param("archived") boolean archived);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Project p where p.id=:id")
    Optional<Project> lockById(@Param("id") Long id);
}
