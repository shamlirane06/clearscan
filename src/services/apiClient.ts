import type { BackendScanResponse, ScanHistoryItem, ScanStats } from "../types/scan";
import { getSessionId, initializeSession } from "./sessionService";

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || "http://localhost:8081/api";
const TIMEOUT_MS = 6000;

/** Perform all API calls with proper session cookie handling */
async function apiRequest<T>(endpoint: string, options?: RequestInit): Promise<T> {
  // Ensure session is initialized first
  await initializeSession();

  const defaultHeaders: Record<string, string> = {
    "Content-Type": "application/json",
    "Accept": "application/json",
  };

  const config: RequestInit = {
    credentials: "include", // Send HttpOnly session cookies automatically
    cache: "no-store", // Never cache private session data
    ...options,
    headers: {
      ...defaultHeaders,
      ...(options?.headers as Record<string, string> ?? {}),
    },
  };

  const controller = new AbortController();
  const timeoutId = setTimeout(() => controller.abort(), TIMEOUT_MS);

  try {
    const response = await fetch(`${API_BASE_URL}${endpoint}`, config);
    clearTimeout(timeoutId);

    if (response.status === 401) {
      // Session expired — retry once with fresh session
      await initializeSession();
      const retryResponse = await fetch(`${API_BASE_URL}${endpoint}`, config);
      if (!retryResponse.ok) throw new Error(`HTTP ${retryResponse.status}`);
      return retryResponse.json() as Promise<T>;
    }

    if (!response.ok) throw new Error(`HTTP ${response.status}: ${response.statusText}`);
    return response.json() as Promise<T>;
  } catch (error) {
    clearTimeout(timeoutId);
    throw error;
  }
}

// ── Public API methods ────────────────────────────────────────────────

export async function getScanHistory(page = 0, size = 50): Promise<{ items: ScanHistoryItem[]; totalPages: number; totalElements: number }> {
  return apiRequest(`/history?page=${page}&size=${size}`);
}

export async function getScanStats(): Promise<ScanStats> {
  return apiRequest(`/stats`);
}

export async function getActivity(days = 7): Promise<Array<{ date: string; count: number }>> {
  return apiRequest(`/activity?days=${days}`);
}

export async function deleteScan(scanId: string): Promise<void> {
  await apiRequest(`/scan/${scanId}`, { method: "DELETE" });
}

export async function scanUrl(url: string, source: "url" | "qr" = "url"): Promise<BackendScanResponse> {
  const endpoint = source === "qr" ? "/scan/qr" : "/scan";
  return apiRequest<BackendScanResponse>(endpoint, {
    method: "POST",
    body: JSON.stringify({ url }),
  });
}
