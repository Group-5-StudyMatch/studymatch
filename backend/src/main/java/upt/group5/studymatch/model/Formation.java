package upt.group5.studymatch.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;

@Entity
@Table(name = "formations")
public class Formation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String name;

    // stores the strategy as text instead of its numeric position
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FormationStrategy strategy;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // stores the id of the user who created the formation
    @Column(name = "created_by")
    private Long createdBy;

    // Nullable for formations created before R10.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_unit_id")
    private CourseUnit courseUnit;

    // NULL means the project has not been completed.
    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    public CourseUnit getCourseUnit() { return courseUnit; }
    public void setCourseUnit(CourseUnit courseUnit) { this.courseUnit = courseUnit; }
    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }

    public Formation() {
    }

    public Formation(String name, FormationStrategy strategy, Long createdBy) {
        this.name = name;
        this.strategy = strategy;
        this.createdBy = createdBy;
    }

    // automatically sets the creation date before saving
    @PrePersist
    private void prePersist() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public FormationStrategy getStrategy() {
        return strategy;
    }

    public void setStrategy(FormationStrategy strategy) {
        this.strategy = strategy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Long getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(Long createdBy) {
        this.createdBy = createdBy;
    }
}