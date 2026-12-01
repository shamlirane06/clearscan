package com.clearscan.backend.controller;

import com.clearscan.backend.dto.SessionDto;
import com.clearscan.backend.service.SessionService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Session management endpoint.
 * GET /api/session — returns current session info (session already created via interceptor)
 * POST /api/session/renew — force-create a new anonymous session (resets identity)
 */
@RestController
@RequestMapping("/api/session")
public class SessionController {

    private final SessionService sessionService;

    public SessionController(SessionService sessionService) {
        this.sessionService = sessionService;
    }

    @GetMapping
    public ResponseEntity<?> getSession(HttpServletRequest request, HttpServletResponse response) {
        try {
            // This endpoint is excluded from the interceptor, so we create/resume here
            String token = sessionService.ensureSession();
            var optSession = sessionService.getSessionFromToken(token);
            if (optSession.isEmpty()) return ResponseEntity.ok(SessionDto.created(token));
            boolean isNew = !optSession.get().getSessionToken().equals(token) || optSession.map(s -> false).orElse(false);
            return ResponseEntity.ok(isNew ? SessionDto.created(token) : SessionDto.resumed(token));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/renew")
    public ResponseEntity<SessionDto> renewSession(HttpServletResponse response) {
        String token = sessionService.ensureSession();
        return ResponseEntity.ok(SessionDto.created(token));
    }
}
