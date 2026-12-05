package upt.group5.studymatch.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
    name = "formation_students",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_selected_formation_student",
            columnNames = {"formation_id", "student_id"}
        )
    }
)
public class FormationStudent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // identifies the formation for which the student was selected
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "formation_id", nullable = false)
    private Formation formation;

    // identifies the selected student
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    // indicates whether the student was excluded during matching
    @Column(nullable = false)
    private boolean excluded = false;

    // stores the reason why the student was excluded
    @Column(name = "exclusion_reason")
    private String exclusionReason;

    public FormationStudent() {
    }

    public FormationStudent(Formation formation, Student student) {
        this.formation = formation;
        this.student = student;
    }

    // marks the student as excluded and records the reason
    public void markAsExcluded(String reason) {
        this.excluded = true;
        this.exclusionReason = reason;
    }

    // clears the exclusion information
    public void clearExclusion() {
        this.excluded = false;
        this.exclusionReason = null;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Formation getFormation() {
        return formation;
    }

    public void setFormation(Formation formation) {
        this.formation = formation;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public boolean isExcluded() {
        return excluded;
    }

    public String getExclusionReason() {
        return exclusionReason;
    }
}
