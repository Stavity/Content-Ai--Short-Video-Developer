package com.dxm.contentai.recommend;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface UserBehaviorLogRepository extends JpaRepository<UserBehaviorLog, Long> {
    List<UserBehaviorLog> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    @Query("SELECT u.scenario, COUNT(u) FROM UserBehaviorLog u WHERE u.user.id = ?1 AND u.actionType = 'ASK' GROUP BY u.scenario ORDER BY COUNT(u) DESC")
    List<Object[]> topScenarios(Long userId, Pageable pageable);

    long countByUserIdAndActionTypeAndScenario(Long userId, String actionType, String scenario);
}
