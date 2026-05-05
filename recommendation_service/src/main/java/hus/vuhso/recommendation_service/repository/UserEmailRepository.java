package hus.vuhso.recommendation_service.repository;

import hus.vuhso.recommendation_service.entity.UserEmail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserEmailRepository extends JpaRepository<UserEmail, Long> {

    Optional<UserEmail> findById(Long userId);

    @Query("SELECT u.email FROM UserEmail u WHERE u.id = :userId")
    Optional<String> findEmailById(Long userId);

    @Query("SELECT u FROM UserEmail u WHERE u.id IN :userIds")
    List<UserEmail> findAllByIdIn(List<Long> userIds);

    @Query("SELECT u.id FROM UserEmail u WHERE u.role = :role")
    List<Long> findUserIdsByRole(String role);
}
