package upt.group5.studymatch.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

// a skill level that a student wants to reach (1 = basic, 3 = advanced)
// a student can have only one goal per skill
@Entity
@Table(
    name = "development_goals",
    uniqueConstraints = @UniqueConstraint(
        columnNames = {"student_id", "skill_id"}
    )
)
public class DevelopmentGoal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(optional = false)
    @JoinColumn(name = "skill_id", nullable = false)
    private Skill skill;

    @Column(nullable = false)
    private Integer targetLevel;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // required by JPA
    public DevelopmentGoal() {
    }

    public DevelopmentGoal(Student student, Skill skill, Integer targetLevel) {
        this.student = student;
        this.skill = skill;
        this.targetLevel = targetLevel;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Student getStudent() {
        return student;
    }

    public Skill getSkill() {
        return skill;
    }

    public Integer getTargetLevel() {
        return targetLevel;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
