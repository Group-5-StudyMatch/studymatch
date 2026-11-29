package upt.group5.studymatch.model;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
    name = "group_members",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_formation_student",
            columnNames = {"formation_id", "student_id"}
        ),
        @UniqueConstraint(
            name = "uk_group_student",
            columnNames = {"group_id", "student_id"}
        )
    }
)
public class GroupMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // identifies the group to which the student belongs
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "group_id", nullable = false)
    private StudyGroup group;

    // identifies the formation to which the group belongs
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "formation_id", nullable = false)
    private Formation formation;

    // identifies the student assigned to the group
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    public GroupMember() {
    }

    public GroupMember(StudyGroup group, Student student) {
        this.group = group;
        this.formation = group.getFormation();
        this.student = student;
    }

    // keeps the formation consistent with the selected group
    @PrePersist
    @PreUpdate
    private void synchronizeFormation() {
        if (group != null) {
            formation = group.getFormation();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public StudyGroup getGroup() {
        return group;
    }

    public void setGroup(StudyGroup group) {
        this.group = group;
        this.formation = group != null ? group.getFormation() : null;
    }

    public Formation getFormation() {
        return formation;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }
}