package com.dxm.contentai.config;

import com.dxm.contentai.auth.AuthInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class AuthConfig implements WebMvcConfigurer {

    private final AuthInterceptor authInterceptor;

    public AuthConfig(AuthInterceptor authInterceptor) {
        this.authInterceptor = authInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                .addPathPatterns(
                        "/api/conversations/**", "/api/auth/me", "/api/profile/**", "/api/billing/**",
                        "/api/library/**", "/api/feedback/**", "/api/score/**", "/api/recommend/**",
                        "/api/accounts/**", "/api/export/**", "/api/dashboard/**")
                .excludePathPatterns("/api/health", "/api/auth/login", "/api/auth/register");
    }
}
