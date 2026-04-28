package hus.vuhso.event_catalog_service.repository;

import hus.vuhso.event_catalog_service.entity.ResFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ResFileRepository extends JpaRepository<ResFile, Long> {
    List<ResFile> findByIsDeleted(String isDeleted);
}
