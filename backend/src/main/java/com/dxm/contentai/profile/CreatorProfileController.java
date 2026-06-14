package com.dxm.contentai.profile;

import com.dxm.contentai.common.ApiResponse;
import com.dxm.contentai.profile.dto.CreatorProfileRequest;
import com.dxm.contentai.profile.dto.CreatorProfileResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/profile")
public class CreatorProfileController {

    private final CreatorProfileService profileService;

    public CreatorProfileController(CreatorProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping("/me")
    public ApiResponse<CreatorProfileResponse> me() {
        return ApiResponse.success(profileService.currentProfile());
    }

    @PutMapping("/me")
    public ApiResponse<CreatorProfileResponse> save(@Valid @RequestBody CreatorProfileRequest request) {
        return ApiResponse.success(profileService.saveCurrentProfile(request));
    }
}
