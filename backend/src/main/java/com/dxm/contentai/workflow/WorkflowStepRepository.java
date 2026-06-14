package com.dxm.contentai.workflow;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface WorkflowStepRepository extends JpaRepository<WorkflowStep, Long> {
    List<WorkflowStep> findByChainIdOrderByStepOrderAsc(String chainId);
    List<WorkflowStep> findByUserIdAndChainIdOrderByStepOrderAsc(Long userId, String chainId);
}
