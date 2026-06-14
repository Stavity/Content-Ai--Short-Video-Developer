package com.dxm.contentai.user;

import com.dxm.contentai.common.ApiResponse;
import com.dxm.contentai.user.dto.LoginRequest;
import com.dxm.contentai.user.dto.LoginResponse;
import com.dxm.contentai.user.dto.RegisterRequest;
import com.dxm.contentai.user.dto.UserResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ApiResponse<LoginResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ApiResponse.success(userService.register(
                request.username(),
                request.password(),
                request.nickname(),
                request.creatorType()
        ));
    }

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.success(userService.login(request.username(), request.password()));
    }

    @GetMapping("/me")
    public ApiResponse<UserResponse> me() {
        return ApiResponse.success(userService.currentUser());
    }
}
