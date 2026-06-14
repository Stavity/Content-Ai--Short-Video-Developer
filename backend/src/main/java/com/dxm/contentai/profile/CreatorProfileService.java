package com.dxm.contentai.profile;

import com.dxm.contentai.auth.CurrentUser;
import com.dxm.contentai.auth.CurrentUserContext;
import com.dxm.contentai.auth.UnauthorizedException;
import com.dxm.contentai.profile.dto.CreatorProfileRequest;
import com.dxm.contentai.profile.dto.CreatorProfileResponse;
import com.dxm.contentai.user.UserEntity;
import com.dxm.contentai.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CreatorProfileService {

    private final CreatorProfileRepository profileRepository;
    private final UserRepository userRepository;

    public CreatorProfileService(CreatorProfileRepository profileRepository, UserRepository userRepository) {
        this.profileRepository = profileRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public CreatorProfileResponse currentProfile() {
        CurrentUser currentUser = CurrentUserContext.get();
        return profileRepository.findByUserId(currentUser.id())
                .map(this::toResponse)
                .orElse(null);
    }

    @Transactional
    public CreatorProfileResponse saveCurrentProfile(CreatorProfileRequest request) {
        CurrentUser currentUser = CurrentUserContext.get();
        UserEntity user = userRepository.findById(currentUser.id())
                .orElseThrow(() -> new UnauthorizedException("登录已失效，请重新登录"));
        CreatorProfileEntity profile = profileRepository.findByUserId(user.getId())
                .orElseGet(CreatorProfileEntity::new);
        profile.setUser(user);
        profile.setPlatform(clean(request.platform()));
        profile.setFollowerRange(clean(request.followerRange()));
        profile.setContentNiche(clean(request.contentNiche()));
        profile.setCreatorStage(clean(request.creatorStage()));
        profile.setPrimaryGoal(clean(request.primaryGoal()));
        profile.setPainPoints(request.painPoints() == null ? "" : request.painPoints().trim());
        return toResponse(profileRepository.save(profile));
    }

    @Transactional(readOnly = true)
    public boolean isProfileCompleted(Long userId) {
        return profileRepository.existsByUserId(userId);
    }

    @Transactional(readOnly = true)
    public String promptContextForUser(Long userId) {
        return profileRepository.findByUserId(userId)
                .map(profile -> """

                        用户创作者画像：
                        - 主要平台：%s
                        - 当前粉丝数：%s
                        - 内容赛道：%s
                        - 创作阶段：%s
                        - 当前目标：%s
                        - 主要困难：%s

                        回答时必须优先贴合该画像，不要给过于泛化的平台建议；如果用户问题和画像冲突，以用户本次问题为准，并点明建议适用边界。
                        """.formatted(
                        profile.getPlatform(),
                        profile.getFollowerRange(),
                        profile.getContentNiche(),
                        profile.getCreatorStage(),
                        profile.getPrimaryGoal(),
                        profile.getPainPoints() == null || profile.getPainPoints().isBlank() ? "未填写" : profile.getPainPoints()
                ))
                .orElse("""

                        用户尚未填写创作者画像。回答时需要先基于短视频小白常见情况做合理假设，并提醒用户完善平台、粉丝数、赛道和目标后可获得更贴合的建议。
                        """);
    }

    private CreatorProfileResponse toResponse(CreatorProfileEntity profile) {
        return new CreatorProfileResponse(
                profile.getId(),
                profile.getPlatform(),
                profile.getFollowerRange(),
                profile.getContentNiche(),
                profile.getCreatorStage(),
                profile.getPrimaryGoal(),
                profile.getPainPoints()
        );
    }

    private String clean(String value) {
        return value == null ? "" : value.trim();
    }
}
