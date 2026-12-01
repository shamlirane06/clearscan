package com.clearscan.backend.dto;

public class ScanHistoryItem {
    private String id;
    private String url;
    private String normalizedHostname;
    private String status;
    private String message;
    private int riskScore;
    private String riskClassification;
    private String riskMessage;
    private java.util.List<com.clearscan.backend.dto.SecurityCheckSummary> securityChecks;
    private java.util.List<String> warnings;
    private String recommendedAction;
    private String timestamp;
    private boolean threatIntelligenceAvailable;
    private String analysisSource;
    private String threatIntelligenceStatus;
    private String source; // "qr" or "url"

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
    public String getNormalizedHostname() { return normalizedHostname; }
    public void setNormalizedHostname(String h) { this.normalizedHostname = h; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getMessage() { return message; }
    public void setMessage(String m) { this.message = m; }
    public int getRiskScore() { return riskScore; }
    public void setRiskScore(int s) { this.riskScore = s; }
    public String getRiskClassification() { return riskClassification; }
    public void setRiskClassification(String c) { this.riskClassification = c; }
    public String getRiskMessage() { return riskMessage; }
    public void setRiskMessage(String m) { this.riskMessage = m; }
    public java.util.List<SecurityCheckSummary> getSecurityChecks() { return securityChecks; }
    public void setSecurityChecks(java.util.List<SecurityCheckSummary> checks) { this.securityChecks = checks; }
    public java.util.List<String> getWarnings() { return warnings; }
    public void setWarnings(java.util.List<String> w) { this.warnings = w; }
    public String getRecommendedAction() { return recommendedAction; }
    public void setRecommendedAction(String a) { this.recommendedAction = a; }
    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String t) { this.timestamp = t; }
    public boolean isThreatIntelligenceAvailable() { return threatIntelligenceAvailable; }
    public void setThreatIntelligenceAvailable(boolean t) { this.threatIntelligenceAvailable = t; }
    public String getAnalysisSource() { return analysisSource; }
    public void setAnalysisSource(String s) { this.analysisSource = s; }
    public String getThreatIntelligenceStatus() { return threatIntelligenceStatus; }
    public void setThreatIntelligenceStatus(String s) { this.threatIntelligenceStatus = s; }
    public String getSource() { return source; }
    public void setSource(String s) { this.source = s; }
}
