package upt.group5.studymatch.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import upt.group5.studymatch.model.Formation;

@Repository
public interface FormationRepository extends JpaRepository<Formation, Long> {

}