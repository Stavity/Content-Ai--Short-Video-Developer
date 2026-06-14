package com.dxm.contentai.conversation;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConversationRepository extends JpaRepository<ConversationEntity, Long> {

    Optional<ConversationEntity> findByTaskId(String taskId);

    Optional<ConversationEntity> findByTaskIdAndUserId(String taskId, Long userId);

    List<ConversationEntity> findByOrderByCreatedAtDesc(Pageable pageable);

    List<ConversationEntity> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);
    List<ConversationEntity> findByThreadIdOrderByCreatedAtAsc(Long threadId);
}
