import { useEffect, useRef, useState } from "react";
import { ShieldLogo } from "./icons/ClearScanIcons";

interface IntroOverlayProps {
  /** Called once when the intro has fully exited and can be unmounted. */
  onDone: () => void;
}

const REDUCED_MOTION_QUERY = "(prefers-reduced-motion: reduce)";

/**
 * Full-screen branded startup intro. Plays once per page load, then fades
 * out to reveal the already-mounted application underneath.
 *
 * Timeline (normal):
 *   0.00s  overlay visible, grid + glow settle in
 *   0.15s  shield tile pops in
 *   0.50s  scanning-light sweeps across the tile
 *   0.65s  "ClearScan" wordmark rises
 *   1.05s  tagline fades up
 *   1.30s  micro progress line sweeps
 *   2.30s  exit begins (450ms fade + slight scale)
 *   2.80s  unmounted
 *
 * When prefers-reduced-motion is set, all keyframes are disabled (final
 * state renders immediately) and the overlay holds only ~700ms with a
 * plain crossfade — no movement, no sweeps.
 */
export default function IntroOverlay({ onDone }: IntroOverlayProps) {
  const [exiting, setExiting] = useState(false);
  // Keep the latest onDone without restarting the timers on re-render.
  const onDoneRef = useRef(onDone);
  onDoneRef.current = onDone;

  useEffect(() => {
    const prefersReduced =
      typeof window !== "undefined" &&
      window.matchMedia(REDUCED_MOTION_QUERY).matches;

    const exitDelay = prefersReduced ? 350 : 2300;
    const unmountDelay = prefersReduced ? 700 : 2800;

    const tExit = window.setTimeout(() => setExiting(true), exitDelay);
    const tDone = window.setTimeout(() => onDoneRef.current(), unmountDelay);
    return () => {
      window.clearTimeout(tExit);
      window.clearTimeout(tDone);
    };
  }, []); // timers fire exactly once on mount

  return (
    <div
      className={`cs-intro${exiting ? " cs-intro--exit" : ""}`}
      role="status"
    >
      <div className="cs-intro__grid" aria-hidden="true" />
      <div className="cs-intro__glow" aria-hidden="true" />
      <div className="cs-intro__content">
        <div className="cs-intro__logo" aria-hidden="true">
          <ShieldLogo className="cs-intro__shield" />
          <span className="cs-intro__scanline" />
        </div>

        <h1 className="cs-intro__wordmark" aria-hidden="true">
          <span>
            Clear<span className="cs-intro__accent">Scan</span>
          </span>
        </h1>
        <p className="cs-intro__tagline" aria-hidden="true">
          Scan Before You Trust.
        </p>
        <div className="cs-intro__line" aria-hidden="true">
          <span />
        </div>
      </div>

      {/* Screen-reader announcement; visual content is decorative */}
      <span className="sr-only">ClearScan is loading…</span>
    </div>
  );
}
