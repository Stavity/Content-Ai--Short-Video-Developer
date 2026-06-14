package com.dxm.contentai.template;

import com.dxm.contentai.common.ApiResponse;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/templates")
public class TemplateController {

    private final TemplateRepository templateRepository;

    public TemplateController(TemplateRepository templateRepository) {
        this.templateRepository = templateRepository;
    }

    @GetMapping
    public ApiResponse<List<Template>> list(@RequestParam(required = false) String category) {
        if (category != null && !category.isEmpty()) {
            return ApiResponse.success(templateRepository.findByCategoryOrderByUsageCountDesc(category));
        }
        return ApiResponse.success(templateRepository.findAll());
    }

    @GetMapping("/{id}")
    public ApiResponse<Template> get(@PathVariable Long id) {
        return ApiResponse.success(templateRepository.findById(id).orElseThrow());
    }
}
