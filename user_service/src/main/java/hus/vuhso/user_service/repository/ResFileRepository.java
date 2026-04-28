package hus.vuhso.user_service.repository;

import hus.vuhso.user_service.entity.ResFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ResFileRepository extends JpaRepository<ResFile, Long> {
    Optional<ResFile> findByIdAndIsDeleted(Long id, String isDeleted);
}