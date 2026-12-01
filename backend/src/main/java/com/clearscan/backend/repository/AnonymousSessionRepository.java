package com.clearscan.backend.repository;

import com.clearscan.backend.model.AnonymousSession;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface AnonymousSessionRepository extends JpaRepository<AnonymousSession, String> {
    Optional<AnonymousSession> findBySessionToken(String sessionToken);
}
