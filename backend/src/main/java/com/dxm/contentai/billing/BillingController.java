package com.dxm.contentai.billing;

import com.dxm.contentai.common.ApiResponse;
import com.dxm.contentai.user.UserService;
import com.dxm.contentai.user.dto.UserResponse;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/billing")
public class BillingController {

    private final UserService userService;

    public BillingController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/upgrade-pro")
    public ApiResponse<UserResponse> upgradePro() {
        return ApiResponse.success(userService.upgradeCurrentUserToPro());
    }
}
