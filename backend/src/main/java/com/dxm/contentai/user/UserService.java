package com.dxm.contentai.user;

import com.dxm.contentai.auth.AuthTokenService;
import com.dxm.contentai.auth.CurrentUser;
import com.dxm.contentai.auth.CurrentUserContext;
import com.dxm.contentai.auth.PasswordHasher;
import com.dxm.contentai.auth.UnauthorizedException;
import com.dxm.contentai.profile.CreatorProfileService;
import com.dxm.contentai.user.dto.LoginResponse;
import com.dxm.contentai.user.dto.UserResponse;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final AuthTokenService tokenService;
    private final CreatorProfileService profileService;

    public UserService(UserRepository userRepository,
                       PasswordHasher passwordHasher,
                       AuthTokenService tokenService,
                       CreatorProfileService profileService) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
        this.tokenService = tokenService;
        this.profileService = profileService;
    }

    @Transactional
    public LoginResponse register(String username, String password, String nickname, String creatorTypeValue) {
        String normalizedUsername = username.trim();
        if (userRepository.existsByUsername(normalizedUsername)) {
            throw new IllegalArgumentException("用户名已存在");
        }

        UserEntity user = new UserEntity();
        user.setUsername(normalizedUsername);
        user.setPasswordHash(passwordHasher.hash(password));
        user.setNickname(nickname == null || nickname.isBlank() ? normalizedUsername : nickname.trim());
        user.setTier(UserTier.FREE);
        user.setCreatorType(CreatorType.fromNullable(creatorTypeValue));
        UserEntity saved = userRepository.save(user);
        return new LoginResponse(tokenService.createToken(saved), toResponse(saved));
    }

    @Transactional
    public LoginResponse login(String username, String password) {
        UserEntity user = userRepository.findByUsername(username.trim())
                .orElseThrow(() -> new UnauthorizedException("用户名或密码错误"));
        if (!passwordHasher.matches(password, user.getPasswordHash())) {
            throw new UnauthorizedException("用户名或密码错误");
        }
        return new LoginResponse(tokenService.createToken(user), toResponse(user));
    }

    @Transactional(readOnly = true)
    public UserResponse currentUser() {
        CurrentUser currentUser = CurrentUserContext.get();
        UserEntity user = userRepository.findById(currentUser.id())
                .orElseThrow(() -> new UnauthorizedException("登录已失效，请重新登录"));
        return toResponse(user);
    }

    @Transactional
    public UserEntity requireAvailableUser(Long userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new UnauthorizedException("登录已失效，请重新登录"));
        downgradeExpiredProIfNeeded(user);
        resetQuotaIfNeeded(user);
        if (user.remainingQuota(LocalDate.now()) <= 0) {
            throw new IllegalStateException("本月生成次数已用完，请升级 PRO 或下月再试");
        }
        return user;
    }

    @Transactional
    public void increaseUsage(UserEntity user) {
        resetQuotaIfNeeded(user);
        user.setUsedCountMonth(user.getUsedCountMonth() + 1);
        user.setUsedCountToday(user.getUsedCountToday() + 1);
        userRepository.save(user);
    }

    private void resetQuotaIfNeeded(UserEntity user) {
        LocalDate today = LocalDate.now();
        if (user.getQuotaResetDate() == null || !today.isBefore(user.getQuotaResetDate())) {
            user.setQuotaResetDate(today.plusMonths(1));
            user.setUsedCountMonth(0);
        }
        if (!today.equals(user.getLastUsageDate())) {
            user.setLastUsageDate(today);
            user.setUsedCountToday(0);
        }
    }

    @Transactional
    public UserResponse upgradeCurrentUserToPro() {
        CurrentUser currentUser = CurrentUserContext.get();
        UserEntity user = userRepository.findById(currentUser.id())
                .orElseThrow(() -> new UnauthorizedException("登录已失效，请重新登录"));
        LocalDate today = LocalDate.now();
        user.setTier(UserTier.PRO);
        user.setMonthlyQuota(UserTier.PRO.monthlyQuota());
        user.setQuotaResetDate(today.plusMonths(1));
        user.setUsedCountMonth(0);
        user.setProExpiresAt(LocalDateTime.now().plusMonths(1));
        return toResponse(userRepository.save(user));
    }

    private UserResponse toResponse(UserEntity user) {
        downgradeExpiredProIfNeeded(user);
        resetQuotaIfNeeded(user);
        int remaining = user.remainingQuota(LocalDate.now());
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getNickname(),
                user.getTier(),
                user.getCreatorType(),
                user.getTier().dailyQuota(),
                remaining,
                user.getMonthlyQuota(),
                remaining,
                user.getQuotaResetDate(),
                user.getProExpiresAt(),
                profileService.isProfileCompleted(user.getId())
        );
    }

    private void downgradeExpiredProIfNeeded(UserEntity user) {
        if (user.getTier() == UserTier.PRO
                && user.getProExpiresAt() != null
                && user.getProExpiresAt().isBefore(LocalDateTime.now())) {
            user.setTier(UserTier.FREE);
            user.setMonthlyQuota(UserTier.FREE.monthlyQuota());
            user.setProExpiresAt(null);
            user.setQuotaResetDate(LocalDate.now().plusMonths(1));
            user.setUsedCountMonth(0);
        }
    }
}
