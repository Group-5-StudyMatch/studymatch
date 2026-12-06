package upt.group5.studymatch.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import upt.group5.studymatch.model.CourseUnit;

public interface CourseUnitRepository extends JpaRepository<CourseUnit, Long> {
    java.util.List<CourseUnit> findByCourseIdOrderByNameAsc(Long courseId);
}
