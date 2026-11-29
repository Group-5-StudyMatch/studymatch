package upt.group5.studymatch.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import java.math.BigDecimal;

@Entity
@Table(name = "study_groups")
public class StudyGroup {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // each group belongs to a formation
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "formation_id", nullable = false)
    private Formation formation;

    // group numbering starts at 1
    @Min(1)
    @Column(name = "group_number", nullable = false)
    private Integer number;

    // stores the calculated score of the group
    @Column(precision = 10, scale = 4)
    private BigDecimal score;

    public StudyGroup() {
    }

    public StudyGroup(Formation formation, Integer number, BigDecimal score) {
        this.formation = formation;
        this.number = number;
        this.score = score;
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

    public Integer getNumber() {
        return number;
    }

    public void setNumber(Integer number) {
        this.number = number;
    }

    public BigDecimal getScore() {
        return score;
    }

    public void setScore(BigDecimal score) {
        this.score = score;
    }
}