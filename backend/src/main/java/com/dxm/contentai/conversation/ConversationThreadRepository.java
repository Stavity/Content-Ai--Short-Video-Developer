package com.dxm.contentai.conversation;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ConversationThreadRepository extends JpaRepository<ConversationThread, Long> {
    List<ConversationThread> findByUserIdOrderByUpdatedAtDesc(Long userId, Pageable pageable);
}
