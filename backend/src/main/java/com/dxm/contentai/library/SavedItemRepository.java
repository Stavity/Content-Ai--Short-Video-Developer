package com.dxm.contentai.library;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

public interface SavedItemRepository extends JpaRepository<SavedItem, Long> {
    List<SavedItem> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);
    List<SavedItem> findByUserIdAndItemTypeOrderByCreatedAtDesc(Long userId, String itemType, Pageable pageable);
    Optional<SavedItem> findByUserIdAndTaskId(Long userId, String taskId);
    Optional<SavedItem> findByUserIdAndTaskIdAndSectionTitle(Long userId, String taskId, String sectionTitle);
    boolean existsByUserIdAndTaskId(Long userId, String taskId);
    boolean existsByUserIdAndTaskIdAndSectionTitle(Long userId, String taskId, String sectionTitle);
    @Modifying @Transactional
    void deleteByUserIdAndTaskId(Long userId, String taskId);
    @Modifying @Transactional
    void deleteByUserIdAndTaskIdAndSectionTitle(Long userId, String taskId, String sectionTitle);
}
