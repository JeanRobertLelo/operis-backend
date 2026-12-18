package fr.jrlelo.operis.repository;
import fr.jrlelo.operis.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.*;
import java.time.Instant;

public interface UserSubscriptionRepository extends JpaRepository<UserSubscription,Long> {
    Optional<UserSubscription> findByAccountId(Long accountId);
}
