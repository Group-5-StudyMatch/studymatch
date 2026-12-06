package upt.group5.studymatch.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "group_messages", indexes = @Index(name = "idx_group_message_group_id", columnList = "group_id,id"))
public class GroupMessage {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "group_id", nullable = false)
    private StudyGroup group;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sender_student_id", nullable = false)
    private Student sender;
    @Column(nullable = false, length = 2000)
    private String body;
    @Column(name = "sent_at", nullable = false, updatable = false)
    private LocalDateTime sentAt;

    protected GroupMessage() {}
    public GroupMessage(StudyGroup group, Student sender, String body) {
        this.group = group;
        this.sender = sender;
        this.body = body;
        this.sentAt = LocalDateTime.now();
    }
    public Long getId() { return id; }
    public Student getSender() { return sender; }
    public String getBody() { return body; }
    public LocalDateTime getSentAt() { return sentAt; }
}
