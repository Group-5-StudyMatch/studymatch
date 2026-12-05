package upt.group5.studymatch.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import upt.group5.studymatch.model.Formation;

@Repository
public interface FormationRepository extends JpaRepository<Formation, Long> {

    // retrieves all formations from newest to oldest
    List<Formation> findAllByOrderByCreatedAtDescIdDesc();

    // locks the formation to prevent simultaneous group generation
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT f FROM Formation f WHERE f.id = :id")
    Optional<Formation> findByIdForUpdate(@Param("id") Long id);
}
