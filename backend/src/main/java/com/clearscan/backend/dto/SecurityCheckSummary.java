package com.clearscan.backend.dto;

public class SecurityCheckSummary {
    private String checkName;
    private boolean passed;
    private int riskContribution;
    private String riskLevel;
    private String explanation;
    private String evidence;

    public SecurityCheckSummary() {}

    public String getCheckName() { return checkName; }
    public void setCheckName(String n) { this.checkName = n; }
    public boolean isPassed() { return passed; }
    public void setPassed(boolean p) { this.passed = p; }
    public int getRiskContribution() { return riskContribution; }
    public void setRiskContribution(int r) { this.riskContribution = r; }
    public String getRiskLevel() { return riskLevel; }
    public void setRiskLevel(String l) { this.riskLevel = l; }
    public String getExplanation() { return explanation; }
    public void setExplanation(String e) { this.explanation = e; }
    public String getEvidence() { return evidence; }
    public void setEvidence(String e) { this.evidence = e; }
}
