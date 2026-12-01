package com.clearscan.backend.repository;

import com.clearscan.backend.model.ReportExport;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ReportExportRepository extends JpaRepository<ReportExport, String> {
    List<ReportExport> findBySessionIdOrderByCreatedAtDesc(String sessionId);
    Optional<ReportExport> findByIdAndSessionId(String id, String sessionId);
    void deleteByIdAndSessionId(String id, String sessionId);
}
