package com.dxm.contentai.feedback;

import org.springframework.data.jpa.repository.JpaRepository;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {
    long countByTaskIdAndRating(String taskId, String rating);
}
