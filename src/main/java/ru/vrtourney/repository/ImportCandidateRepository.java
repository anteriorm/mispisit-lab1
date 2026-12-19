package ru.vrtourney.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import jakarta.persistence.LockModeType;
import java.util.*;
import ru.vrtourney.model.ImportCandidate;
public interface ImportCandidateRepository extends JpaRepository<ImportCandidate,Long> {
 boolean existsByUrl(String url);
 List<ImportCandidate> findTop50ByStatusOrderByIdDesc(String status);
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select c from ImportCandidate c where c.id = :id")
 Optional<ImportCandidate> lockById(@org.springframework.data.repository.query.Param("id") Long id);
}
