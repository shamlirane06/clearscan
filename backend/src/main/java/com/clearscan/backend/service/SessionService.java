package com.clearscan.backend.service;

import com.clearscan.backend.model.AnonymousSession;
import com.clearscan.backend.repository.AnonymousSessionRepository;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Arrays;
import java.util.Optional;

/**
 * Manages anonymous visitor sessions via HttpOnly cookies.
 * No login or registration required — every request auto-creates a session if missing.
 */
@Service
public class SessionService {

    private final AnonymousSessionRepository sessionRepo;
    private final String cookieName;
    private final int cookieMaxAgeSeconds;
    private final boolean cookieSecure;
    private final String cookieSameSite;

    public SessionService(AnonymousSessionRepository sessionRepo,
                          @Value("${clearscan.session.cookie-name:CSESSION}") String cookieName,
                          @Value("${clearscan.session.cookie-max-age:15768000}") int cookieMaxAgeSeconds,
                          @Value("${clearscan.session.cookie-secure:true}") boolean cookieSecure,
                          @Value("${clearscan.session.cookie-same-site:Lax}") String cookieSameSite) {
        this.sessionRepo = sessionRepo;
        this.cookieName = cookieName;
        this.cookieMaxAgeSeconds = cookieMaxAgeSeconds;
        this.cookieSecure = cookieSecure;
        this.cookieSameSite = cookieSameSite;
    }

    /**
     * Ensures the current request has a valid session.
     * Creates one if none exists or the existing one is expired.
     * Also refreshes the cookie on every call so idle sessions stay alive.
     */
    public String ensureSession() {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
        HttpServletResponse response = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getResponse();

        Optional<AnonymousSession> existing = findExistingSession(request);

        if (existing.isPresent() && !existing.get().isExpired(cookieMaxAgeSeconds)) {
            existing.get().touch();
            sessionRepo.save(existing.get());
            writeCookie(response, existing.get().getSessionToken());
            return existing.get().getSessionToken();
        }

        // Create fresh anonymous session
        AnonymousSession session = new AnonymousSession();
        sessionRepo.save(session);
        writeCookie(response, session.getSessionToken());
        return session.getSessionToken();
    }

    public Optional<AnonymousSession> getValidSession(HttpServletRequest request) {
        return findExistingSession(request)
                .filter(s -> !s.isExpired(cookieMaxAgeSeconds));
    }

    /**
     * Gets the current session ID without creating a new one.
     * Returns null if no valid session exists.
     */
    public String getCurrentSessionId() {
        try {
            HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
            return findExistingSession(request)
                    .map(AnonymousSession::getSessionToken)
                    .orElse(null);
        } catch (Exception e) {
            return null;
        }
    }

    public Optional<AnonymousSession> getSessionFromToken(String token) {
        return sessionRepo.findBySessionToken(token);
    }

    public void invalidateSession(HttpServletResponse response) {
        // Remove the cookie by setting max age to 0
        Cookie cookie = new Cookie(cookieName, "");
        cookie.setMaxAge(0);
        cookie.setHttpOnly(true);
        cookie.setSecure(cookieSecure);
        cookie.setPath("/");
        cookie.setAttribute("SameSite", cookieSameSite);
        response.addCookie(cookie);
    }

    private Optional<AnonymousSession> findExistingSession(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) return Optional.empty();

        return Arrays.stream(cookies)
                .filter(c -> cookieName.equals(c.getName()))
                .map(Cookie::getValue)
                .filter(token -> token != null && !token.isBlank())
                .findFirst()
                .flatMap(sessionRepo::findBySessionToken);
    }

    private void writeCookie(HttpServletResponse response, String token) {
        if (response == null) return;
        Cookie cookie = new Cookie(cookieName, token);
        cookie.setHttpOnly(true);
        cookie.setSecure(cookieSecure);
        cookie.setMaxAge(cookieMaxAgeSeconds);
        cookie.setPath("/");
        cookie.setAttribute("SameSite", cookieSameSite);
        response.addCookie(cookie);
    }
}
