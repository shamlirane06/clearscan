package com.clearscan.backend.repository;

import com.clearscan.backend.model.ScanRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface ScanRecordRepository extends JpaRepository<ScanRecord, String> {

    List<ScanRecord> findBySessionIdOrderByCreatedAtDesc(String sessionId);

    Page<ScanRecord> findBySessionIdOrderByCreatedAtDesc(String sessionId, PageRequest pageable);

    @Query("SELECT DATE(s.createdAt) AS day, COUNT(s) AS cnt " +
           "FROM ScanRecord s WHERE s.sessionId = :sid AND s.createdAt >= :since " +
           "GROUP BY DATE(s.createdAt) ORDER BY day DESC")
    List<Object[]> findDailyCountBySession(@Param("sid") String sessionId,
                                           @Param("since") Instant since);

    /** Returns only records owned by the given session – enforces ownership at query level */
    Optional<ScanRecord> findByIdAndSessionId(String id, String sessionId);

    long countBySessionId(String sessionId);

    void deleteByIdAndSessionId(String id, String sessionId);
}
