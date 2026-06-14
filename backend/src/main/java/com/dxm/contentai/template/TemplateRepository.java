package com.dxm.contentai.template;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TemplateRepository extends JpaRepository<Template, Long> {
    List<Template> findByCategoryOrderByUsageCountDesc(String category);
}
