package hus.vuhso.recommendation_service.repository;

import hus.vuhso.recommendation_service.entity.UserEventInteraction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserEventInteractionRepository extends JpaRepository<UserEventInteraction, Long> {

    Optional<UserEventInteraction> findByUserIdAndEventId(Long userId, Long eventId);

    @Query("SELECT DISTINCT u.userId FROM UserEventInteraction u")
    List<Long> findDistinctUserIds();

    List<UserEventInteraction> findByUserId(Long userId);
}
