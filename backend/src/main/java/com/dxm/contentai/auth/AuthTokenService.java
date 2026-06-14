package com.dxm.contentai.auth;

import com.dxm.contentai.user.UserEntity;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthTokenService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final AuthTokenRepository tokenRepository;

    public AuthTokenService(AuthTokenRepository tokenRepository) {
        this.tokenRepository = tokenRepository;
    }

    @Transactional
    public String createToken(UserEntity user) {
        byte[] bytes = new byte[48];
        RANDOM.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        AuthTokenEntity entity = new AuthTokenEntity();
        entity.setUser(user);
        entity.setToken(token);
        entity.setExpiresAt(LocalDateTime.now().plusDays(30));
        tokenRepository.save(entity);
        return token;
    }

    @Transactional(readOnly = true)
    public CurrentUser resolve(String token) {
        UserEntity user = tokenRepository.findByTokenAndExpiresAtAfter(token, LocalDateTime.now())
                .map(AuthTokenEntity::getUser)
                .orElseThrow(() -> new UnauthorizedException("登录已失效，请重新登录"));
        return new CurrentUser(user.getId(), user.getUsername(), user.getNickname(), user.getTier(), user.getCreatorType());
    }
}
