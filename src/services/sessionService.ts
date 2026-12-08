/**
 * Anonymous Session Service
 *
 * Manages cookie-backed anonymous sessions — NO login or registration required.
 * All data is scoped per-session. The session token lives only in HttpOnly cookies,
 * never exposed to JavaScript localStorage.
 */

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || "http://localhost:8081/api";

interface SessionState {
  sessionId: string | null;
  initialized: boolean;
  error: string | null;
}

let state: SessionState = {
  sessionId: null,
  initialized: false,
  error: null,
};

/**
 * Initialize or resume an anonymous session from server-side cookies.
 * Call this early (e.g., at app startup) before making any scan/history requests.
 */
export async function initializeSession(): Promise<string> {
  if (state.initialized && state.sessionId) return state.sessionId;

  try {
    const response = await fetch(`${API_BASE_URL}/session`, {
      method: "GET",
      credentials: "include",
      cache: "no-store",
      headers: { "Accept": "application/json" },
    });

    if (!response.ok) throw new Error(`Session init failed: HTTP ${response.status}`);

    const data: { sessionId?: string } = await response.json();
    // Session token travels in an HttpOnly Set-Cookie; /session echoes it back.
    // Validate before storing — never assume the payload shape.
    if (typeof data.sessionId !== "string" || data.sessionId.length === 0) {
      throw new Error("Session initialization did not return a valid session ID");
    }
    state.sessionId = data.sessionId;
    state.initialized = true;
    return state.sessionId;
  } catch (error) {
    state.error = error instanceof Error ? error.message : "Unknown session error";
    state.initialized = true; // Mark initialized so we don't retry infinitely
    // Don't throw — allow the app to continue with local-only mode
    console.warn("Session initialization failed (non-fatal):", state.error);
    return "";
  }
}

/**
 * Get the current session ID. Returns empty string if not yet initialized.
 */
export function getSessionId(): string {
  return state.sessionId ?? "";
}

/**
 * Force a new anonymous session (renews identity, discards old).
 * Useful when user wants a fresh start.
 */
export async function renewSession(): Promise<string> {
  try {
    const response = await fetch(`${API_BASE_URL}/session/renew`, {
      method: "POST",
      credentials: "include",
      cache: "no-store",
    });
    if (!response.ok) throw new Error(`Renew failed: HTTP ${response.status}`);
    const data: { sessionId?: string } = await response.json();
    const renewedId = data.sessionId;
    if (typeof renewedId !== "string" || renewedId.length === 0) {
      throw new Error("Session renewal did not return a valid session ID");
    }
    state.sessionId = renewedId;
    state.initialized = true;
    state.error = null;
    return renewedId;
  } catch (error) {
    state.error = error instanceof Error ? error.message : "Unknown session renewal error";
    return state.sessionId ?? "";
  }
}

/**
 * Check current session status without making network calls.
 */
export function getSessionStatus(): SessionState {
  return { ...state };
}

/**
 * Reset session state (called on unmount or logout scenarios).
 */
export function resetSession(): void {
  state = { sessionId: null, initialized: false, error: null };
}

// Initialize automatically when module loads
void initializeSession();
