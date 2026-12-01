package com.clearscan.backend.controller;

import com.clearscan.backend.dto.ScanRequest;
import com.clearscan.backend.dto.ScanResponse;
import com.clearscan.backend.model.ScanRecord;
import com.clearscan.backend.repository.ScanRecordRepository;
import com.clearscan.backend.service.SessionService;
import com.clearscan.backend.service.UrlAnalysisService;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

@RestController
@RequestMapping("/api")
public class ScanController {

    private final UrlAnalysisService urlAnalysisService;
    private final SessionService sessionService;
    private final ScanRecordRepository scanRepo;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public ScanController(UrlAnalysisService urlAnalysisService,
                          SessionService sessionService,
                          ScanRecordRepository scanRepo) {
        this.urlAnalysisService = urlAnalysisService;
        this.sessionService = sessionService;
        this.scanRepo = scanRepo;
    }

    /** Get current session info */
    @GetMapping("/me")
    public ResponseEntity<Map<String, String>> getMe() {
        String sessionId = sessionService.getCurrentSessionId();
        Map<String, String> result = new HashMap<>();
        result.put("sessionId", sessionId != null ? sessionId : "");
        result.put("status", sessionId != null ? "active" : "unknown");
        return ResponseEntity.ok(result);
    }

    /** Analyze a URL and persist the result under the anonymous session */
    @PostMapping("/scan")
    public ResponseEntity<ScanResponse> scanUrl(@Valid @RequestBody ScanRequest request) {
        String sessionId = sessionService.getCurrentSessionId();
        ScanResponse response = urlAnalysisService.analyze(request.getUrl());

        saveScan(sessionId, request.getUrl(), response, "url");
        return ResponseEntity.ok(response);
    }

    /** QR code scan — same analysis with source=qr */
    @PostMapping("/scan/qr")
    public ResponseEntity<ScanResponse> scanQr(@Valid @RequestBody ScanRequest request) {
        String sessionId = sessionService.getCurrentSessionId();
        ScanResponse response = urlAnalysisService.analyze(request.getUrl());

        saveScan(sessionId, request.getUrl(), response, "qr");
        return ResponseEntity.ok(response);
    }

    /** Fetch scan history scoped to current session */
    @GetMapping("/history")
    public ResponseEntity<?> getHistory(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        String sessionId = sessionService.getCurrentSessionId();
        if (sessionId == null) {
            return ResponseEntity.status(401).body(Map.of("error", "No active session"));
        }

        PageRequest pr = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        var records = scanRepo.findBySessionIdOrderByCreatedAtDesc(sessionId, pr);

        List<Map<String, Object>> items = records.getContent().stream()
                .map(this::toHistoryMap)
                .toList();

        Map<String, Object> result = new HashMap<>();
        result.put("items", items);
        result.put("totalPages", records.getTotalPages());
        result.put("totalElements", records.getTotalElements());
        return ResponseEntity.ok(result);
    }

    /** Get statistics scoped to current session */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        String sessionId = sessionService.getCurrentSessionId();
        if (sessionId == null) {
            return ResponseEntity.status(401).body(Map.of());
        }

        long total = scanRepo.countBySessionId(sessionId);
        var allScans = scanRepo.findBySessionIdOrderByCreatedAtDesc(
                sessionId, PageRequest.of(0, Integer.MAX_VALUE));

        long lowRisk = 0, moderateRisk = 0, highRisk = 0, criticalRisk = 0, unableToVerify = 0;
        for (ScanRecord r : allScans.getContent()) {
            switch (r.getRiskClassification()) {
                case "LOW_RISK" -> lowRisk++;
                case "MODERATE_RISK" -> moderateRisk++;
                case "HIGH_RISK" -> highRisk++;
                case "CRITICAL_RISK" -> criticalRisk++;
                default -> unableToVerify++;
            }
        }

        Map<String, Object> stats = new HashMap<>();
        stats.put("total", total);
        stats.put("lowRisk", lowRisk);
        stats.put("moderateRisk", moderateRisk);
        stats.put("highRisk", highRisk);
        stats.put("criticalRisk", criticalRisk);
        stats.put("unableToVerify", unableToVerify);
        return ResponseEntity.ok(stats);
    }

    /** Get activity data (last N days counts per day) scoped to session */
    @GetMapping("/activity")
    public ResponseEntity<?> getActivity(
            @RequestParam(defaultValue = "7") int days) {
        String sessionId = sessionService.getCurrentSessionId();
        if (sessionId == null) {
            return ResponseEntity.status(401).body(List.of());
        }

        Instant since = Instant.now().minusSeconds((long) days * 86400);
        List<Object[]> rows = scanRepo.findDailyCountBySession(sessionId, since);

        List<Map<String, Object>> activity = new ArrayList<>();
        for (Object[] row : rows) {
            Map<String, Object> entry = new HashMap<>();
            entry.put("date", row[0]);
            entry.put("count", row[1]);
            activity.add(entry);
        }
        return ResponseEntity.ok(activity);
    }

    /** Delete a scan record — ownership enforced at DB level */
    @DeleteMapping("/scan/{id}")
    public ResponseEntity<?> deleteScan(@PathVariable String id) {
        String sessionId = sessionService.getCurrentSessionId();
        if (sessionId == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }

        boolean exists = scanRepo.findByIdAndSessionId(id, sessionId).isPresent();
        if (!exists) {
            return ResponseEntity.notFound().build();
        }

        scanRepo.deleteByIdAndSessionId(id, sessionId);
        return ResponseEntity.noContent().build();
    }

    // ── helpers ────────────────────────────────────────────────────────

    private void saveScan(String sessionId, String rawUrl,
                          ScanResponse resp, String source) {
        try {
            ScanRecord record = new ScanRecord();
            record.setSessionId(sessionId);
            record.setUrl(rawUrl);
            record.setNormalizedHostname(resp.getNormalizedHostname());
            record.setStatus(resp.getStatus());
            record.setMessage(resp.getMessage());
            record.setRiskScore(resp.getRiskScore());
            record.setRiskClassification(resp.getRiskClassification());
            record.setRiskMessage(resp.getRiskMessage());
            record.setRecommendedAction(resp.getRecommendedAction());
            record.setThreatIntelligenceAvailable(resp.isThreatIntelligenceAvailable());
            record.setAnalysisSource(resp.getAnalysisSource());
            record.setThreatIntelligenceStatus(resp.getThreatIntelligenceStatus());
            record.setSource(ScanRecord.ScanSource.valueOf(source.toUpperCase()));

            // Serialize securityChecks as JSON
            if (resp.getSecurityChecks() != null && !resp.getSecurityChecks().isEmpty()) {
                record.setSecurityChecksJson(objectMapper.writeValueAsString(resp.getSecurityChecks()));
            }

            if (resp.getWarnings() != null && !resp.getWarnings().isEmpty()) {
                record.setWarningsJson(objectMapper.writeValueAsString(resp.getWarnings()));
            }

            scanRepo.save(record);
        } catch (Exception e) {
            // Non-fatal: still return the response even if persistence fails
            System.err.println("Failed to persist scan record: " + e.getMessage());
        }
    }

    private Map<String, Object> toHistoryMap(ScanRecord r) {
        Map<String, Object> item = new HashMap<>();
        item.put("id", r.getId());
        item.put("url", r.getUrl());
        item.put("normalizedHostname", r.getNormalizedHostname());
        item.put("status", r.getStatus());
        item.put("message", r.getMessage());
        item.put("riskScore", r.getRiskScore());
        item.put("riskClassification", r.getRiskClassification());
        item.put("riskMessage", r.getRiskMessage());
        item.put("recommendedAction", r.getRecommendedAction());
        item.put("timestamp", r.getCreatedAt().toString());
        item.put("threatIntelligenceAvailable", r.isThreatIntelligenceAvailable());
        item.put("analysisSource", r.getAnalysisSource());
        item.put("threatIntelligenceStatus", r.getThreatIntelligenceStatus());
        item.put("source", r.getSource().name().toLowerCase());

        // Deserialize security checks
        try {
            if (r.getSecurityChecksJson() != null) {
                List<Map<String, Object>> checks = objectMapper.readValue(
                        r.getSecurityChecksJson(),
                        new TypeReference<List<Map<String, Object>>>() {});
                item.put("securityChecks", checks);
            } else {
                item.put("securityChecks", List.of());
            }
        } catch (Exception ignored) {
            item.put("securityChecks", List.of());
        }

        // Deserialize warnings
        try {
            if (r.getWarningsJson() != null) {
                List<String> warnings = objectMapper.readValue(
                        r.getWarningsJson(),
                        new TypeReference<List<String>>() {});
                item.put("warnings", warnings);
            } else {
                item.put("warnings", List.of());
            }
        } catch (Exception ignored) {
            item.put("warnings", List.of());
        }

        return item;
    }
}
