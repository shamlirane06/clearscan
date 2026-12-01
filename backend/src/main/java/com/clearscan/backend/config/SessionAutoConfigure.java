package com.clearscan.backend.config;

import com.clearscan.backend.service.SessionService;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Registers a pre-handler interceptor that ensures every request has an anonymous session.
 * Skips the /api/session endpoint itself (it creates its own cookie).
 */
@Configuration
public class SessionAutoConfigure implements WebMvcConfigurer {

    private final SessionService sessionService;

    public SessionAutoConfigure(SessionService sessionService) {
        this.sessionService = sessionService;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new HandlerInterceptor() {
            @Override
            public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
                // Skip session creation for the session endpoint itself to avoid circular logic
                if (!request.getRequestURI().startsWith("/api/session")) {
                    sessionService.ensureSession();
                }
                return true;
            }
        }).addPathPatterns("/**").excludePathPatterns("/api/session", "/health");
    }
}
