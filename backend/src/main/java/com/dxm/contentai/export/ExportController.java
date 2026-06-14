package com.dxm.contentai.export;

import com.dxm.contentai.common.ApiResponse;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/export")
public class ExportController {

    @PostMapping
    public ApiResponse<String> export(@RequestBody Map<String, Object> body) {
        String format = (String) body.getOrDefault("format", "md");
        @SuppressWarnings("unchecked")
        List<Map<String, String>> items = (List<Map<String, String>>) body.get("items");

        if (items == null || items.isEmpty()) {
            return ApiResponse.fail("no items to export");
        }

        StringBuilder sb = new StringBuilder();
        if ("md".equals(format)) {
            for (Map<String, String> item : items) {
                sb.append("## ").append(item.getOrDefault("title", "Untitled")).append("\n\n");
                sb.append(item.getOrDefault("content", "")).append("\n\n---\n\n");
            }
        } else {
            sb.append("Export format ").append(format).append(" stub");
        }
        return ApiResponse.success(sb.toString());
    }
}
