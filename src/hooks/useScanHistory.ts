import { useState, useEffect, useCallback } from "react";
import type { BackendScanResponse, ScanHistoryItem, ScanSource, ScanStats } from "../types/scan";
import { sanitizeHistoryItems, sanitizeScanForHistory } from "../utils/historyPrivacy";
import { getScanHistory, getScanStats, deleteScan as apiDeleteScan, scanUrl as apiScanUrl } from "../services/apiClient";

export function useScanHistory() {
  const [history, setHistory] = useState<ScanHistoryItem[]>([]);
  const [stats, setStats] = useState<ScanStats>({ total: 0, lowRisk: 0, moderateRisk: 0, highRisk: 0, criticalRisk: 0, unableToVerify: 0 });
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  /** Load history and stats from server */
  const loadData = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const [historyRes, statsRes] = await Promise.all([
        getScanHistory(0, 100),
        getScanStats().catch(() => ({ total: 0, lowRisk: 0, moderateRisk: 0, highRisk: 0, criticalRisk: 0, unableToVerify: 0 })),
      ]);

      const sanitized = sanitizeHistoryItems(historyRes.items ?? []);
      setHistory(sanitized);
      setStats(statsRes as ScanStats);
    } catch (e) {
      setError(e instanceof Error ? e.message : "Failed to load history");
      // Fallback to empty — do NOT mix with localStorage data
      setHistory([]);
    } finally {
      setLoading(false);
    }
  }, []);

  // Initial load
  useEffect(() => {
    void loadData();
  }, [loadData]);

  /** Add a new scan result (called after backend returns a scan response) */
  const addScan = useCallback((response: BackendScanResponse, source: ScanSource = "url") => {
    const newItem: ScanHistoryItem = {
      ...sanitizeScanForHistory(response),
      id: `${Date.now()}-${Math.random().toString(36).slice(2, 7)}`,
      source,
    };
    // Optimistic update — will be refreshed on next loadData call
    setHistory(prev => [newItem, ...prev]);
    setStats(prev => ({
      total: prev.total + 1,
      lowRisk: prev.lowRisk + (response.riskClassification === "LOW_RISK" ? 1 : 0),
      moderateRisk: prev.moderateRisk + (response.riskClassification === "MODERATE_RISK" ? 1 : 0),
      highRisk: prev.highRisk + (response.riskClassification === "HIGH_RISK" ? 1 : 0),
      criticalRisk: prev.criticalRisk + (response.riskClassification === "CRITICAL_RISK" ? 1 : 0),
      unableToVerify: prev.unableToVerify + (response.riskClassification === "UNABLE_TO_VERIFY" ? 1 : 0),
    }));
  }, []);

  /** Remove a scan by ID (server-enforced ownership) */
  const removeScan = useCallback(async (id: string) => {
    try {
      await apiDeleteScan(id);
      setHistory(prev => prev.filter(item => item.id !== id));
      setStats(prev => ({ ...prev, total: Math.max(0, prev.total - 1) }));
    } catch (e) {
      console.error("Failed to delete scan:", e);
    }
  }, []);

  /** Clear all history for current session */
  const clearHistory = useCallback(async () => {
    // Delete each item individually (no bulk delete endpoint yet)
    const ids = history.map(i => i.id);
    await Promise.all(ids.map(id => apiDeleteScan(id).catch(() => {})));
    setHistory([]);
    setStats({ total: 0, lowRisk: 0, moderateRisk: 0, highRisk: 0, criticalRisk: 0, unableToVerify: 0 });
  }, [history]);

  /** Refresh data from server */
  const refresh = useCallback(() => {
    void loadData();
  }, [loadData]);

  return {
    history,
    stats,
    loading,
    error,
    addScan,
    removeScan,
    clearHistory,
    refresh,
  };
}
