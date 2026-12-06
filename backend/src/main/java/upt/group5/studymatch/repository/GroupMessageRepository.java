package upt.group5.studymatch.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import upt.group5.studymatch.model.GroupMessage;

public interface GroupMessageRepository extends JpaRepository<GroupMessage, Long> {
    List<GroupMessage> findTop100ByGroupIdOrderByIdDesc(Long groupId);
}
