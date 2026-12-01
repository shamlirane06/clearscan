package com.clearscan.backend.model;

import jakarta.persistence.*;
import java.time.Instant;

/**
 * One scan result belonging to an anonymous session.
 * Ownership is enforced by session_id on every read / delete / update.
 */
@Entity
@Table(name = "scan_records", indexes = {
    @Index(name = "idx_scan_session", columnList = "sessionId"),
    @Index(name = "idx_scan_created", columnList = "createdAt")
})
public class ScanRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    /** Session this scan belongs to — required for ownership checks. */
    @Column(nullable = false)
    private String sessionId;

    @Column(nullable = false, length = 2048)
    private String url;

    @Column(length = 64)
    private String normalizedHostname;

    /** Legacy status string kept for UI compatibility. */
    @Column(nullable = false, length = 32)
    private String status;

    @Column(length = 256)
    private String message;

    @Column(nullable = false)
    private int riskScore;

    @Column(nullable = false, length = 32)
    private String riskClassification;

    @Column(length = 512)
    private String riskMessage;

    @Lob
    @Column(columnDefinition = "text")
    private String securityChecksJson;

    @Lob
    @Column(columnDefinition = "text")
    private String warningsJson;

    @Column(length = 256)
    private String recommendedAction;

    @Column(length = 32)
    private String analysisSource;

    @Column(length = 32)
    private String threatIntelligenceStatus;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 8)
    private ScanSource source;

    public enum ScanSource { URL, QR }

    @PrePersist
    void prePersist() {
        if (id == null) id = java.util.UUID.randomUUID().toString();
        if (createdAt == null) createdAt = Instant.now();
    }

    // ── getters/setters ────────────────────────────────────────────────────────

    public String getId()             { return id; }
    public String getSessionId()      { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
    public String getUrl()            { return url; }
    public void setUrl(String url)    { this.url = url; }
    public String getNormalizedHostname() { return normalizedHostname; }
    public void setNormalizedHostname(String h) { this.normalizedHostname = h; }
    public String getStatus()         { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getMessage()        { return message; }
    public void setMessage(String m)  { this.message = m; }
    public int getRiskScore()         { return riskScore; }
    public void setRiskScore(int s)   { this.riskScore = s; }
    public String getRiskClassification() { return riskClassification; }
    public void setRiskClassification(String c) { this.riskClassification = c; }
    public String getRiskMessage()    { return riskMessage; }
    public void setRiskMessage(String m) { this.riskMessage = m; }
    public String getSecurityChecksJson() { return securityChecksJson; }
    public void setSecurityChecksJson(String j) { this.securityChecksJson = j; }
    public String getWarningsJson()   { return warningsJson; }
    public void setWarningsJson(String j) { this.warningsJson = j; }
    public String getRecommendedAction() { return recommendedAction; }
    public void setRecommendedAction(String a) { this.recommendedAction = a; }
    public String getAnalysisSource() { return analysisSource; }
    public void setAnalysisSource(String s) { this.analysisSource = s; }
    public String getThreatIntelligenceStatus() { return threatIntelligenceStatus; }
    public void setThreatIntelligenceStatus(String s) { this.threatIntelligenceStatus = s; }
    public Instant getCreatedAt()     { return createdAt; }
    public void setCreatedAt(Instant i) { this.createdAt = i; }
    public ScanSource getSource()     { return source; }
    public void setSource(ScanSource s) { this.source = s; }
}
