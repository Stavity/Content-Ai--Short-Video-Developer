package com.dxm.contentai.library;

import com.dxm.contentai.auth.CurrentUser;
import com.dxm.contentai.auth.CurrentUserContext;
import com.dxm.contentai.common.ApiResponse;
import com.dxm.contentai.user.UserRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/library")
public class LibraryController {

    private final SavedItemRepository savedItemRepository;
    private final UserRepository userRepository;

    public LibraryController(SavedItemRepository savedItemRepository, UserRepository userRepository) {
        this.savedItemRepository = savedItemRepository;
        this.userRepository = userRepository;
    }

    @PostMapping("/items")
    public ApiResponse<SavedItemResponse> save(@RequestBody Map<String, String> body) {
        CurrentUser u = CurrentUserContext.get();
        String taskId = body.get("taskId");
        String sectionTitle = body.get("sectionTitle");
        // 按 (user, task, section) 查重，允许同一 task 不同 tab 分别收藏
        var existing = sectionTitle != null
            ? savedItemRepository.findByUserIdAndTaskIdAndSectionTitle(u.id(), taskId, sectionTitle)
            : savedItemRepository.findByUserIdAndTaskId(u.id(), taskId);
        if (existing.isPresent()) {
            return ApiResponse.success(SavedItemResponse.from(existing.get()));
        }
        SavedItem item = new SavedItem();
        item.setUser(userRepository.getReferenceById(u.id()));
        item.setTaskId(taskId);
        item.setSectionTitle(sectionTitle);
        item.setItemType(body.getOrDefault("itemType", "ANSWER"));
        item.setTitle(body.get("title"));
        item.setContent(body.get("content"));
        item.setTags(body.get("tags"));
        return ApiResponse.success(SavedItemResponse.from(savedItemRepository.save(item)));
    }

    @GetMapping("/items")
    public ApiResponse<List<SavedItemResponse>> list(
            @RequestParam(defaultValue = "20") int limit,
            @RequestParam(required = false) String itemType) {
        CurrentUser u = CurrentUserContext.get();
        Pageable pageable = Pageable.ofSize(Math.min(limit, 50));
        List<SavedItem> items;
        if (itemType != null && !itemType.isEmpty()) {
            items = savedItemRepository.findByUserIdAndItemTypeOrderByCreatedAtDesc(u.id(), itemType, pageable);
        } else {
            items = savedItemRepository.findByUserIdOrderByCreatedAtDesc(u.id(), pageable);
        }
        return ApiResponse.success(items.stream().map(SavedItemResponse::from).toList());
    }

    @DeleteMapping("/items/{taskId}")
    public ApiResponse<Void> delete(@PathVariable String taskId,
                                    @RequestParam(required = false) String sectionTitle) {
        CurrentUser u = CurrentUserContext.get();
        if (sectionTitle != null) {
            savedItemRepository.deleteByUserIdAndTaskIdAndSectionTitle(u.id(), taskId, sectionTitle);
        } else {
            savedItemRepository.deleteByUserIdAndTaskId(u.id(), taskId);
        }
        return ApiResponse.success(null);
    }

    @GetMapping("/items/{taskId}/saved")
    public ApiResponse<Boolean> isSaved(@PathVariable String taskId,
                                        @RequestParam(required = false) String sectionTitle) {
        CurrentUser u = CurrentUserContext.get();
        if (sectionTitle != null) {
            return ApiResponse.success(savedItemRepository.existsByUserIdAndTaskIdAndSectionTitle(u.id(), taskId, sectionTitle));
        }
        return ApiResponse.success(savedItemRepository.existsByUserIdAndTaskId(u.id(), taskId));
    }
}
