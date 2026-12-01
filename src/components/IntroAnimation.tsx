import { useEffect, useRef, useState } from "react";
import { ShieldLogo } from "./icons/ClearScanIcons";

interface IntroAnimationProps {
  /** Called once when the intro has fully exited and can be unmounted. */
  onDone: () => void;
}

const REDUCED_MOTION_QUERY = "(prefers-reduced-motion: reduce)";

/**
 * Full-screen branded startup intro. Plays once per page load, then fades
 * out to reveal the already-mounted application underneath.
 *
 * Sequence (Material Design easing: cubic-bezier(0.4, 0, 0.2, 1)):
 * 1. Dark cybersecurity-themed background fades in
 * 2. Shield/Security symbol revealed with scale & fade (slight bounce)
 * 3. ClearScan wordmark reveals with fade-up stagger
 * 4. "Scan Before You Trust" tagline slides in
 * 5. Subtle scanning line sweeps + progress bar fills
 * 6. "Securing your browsing experience..." completion text fades in
 * 7. Gentle scanline pulse, then transition out
 */
export default function IntroAnimation({ onDone }: IntroAnimationProps) {
  const [exiting, setExiting] = useState(false);
  const onDoneRef = useRef(onDone);
  onDoneRef.current = onDone;

  useEffect(() => {
    const prefersReduced =
      typeof window !== "undefined" &&
      window.matchMedia(REDUCED_MOTION_QUERY).matches;

    const exitDelay = prefersReduced ? 500 : 2800;
    const unmountDelay = prefersReduced ? 900 : 3200;

    const tExit = window.setTimeout(() => setExiting(true), exitDelay);
    const tDone = window.setTimeout(() => onDoneRef.current(), unmountDelay);

    return () => {
      window.clearTimeout(tExit);
      window.clearTimeout(tDone);
    };
  }, []);

  return (
    <div
      className={`cs-intro-wrapper${exiting ? " cs-intro--exit" : ""}`}
      role="status"
    >
      <div className="cs-intro-grid" aria-hidden="true" />
      <div className="cs-intro-glow" aria-hidden="true" />

      <div className="cs-intro-container">
        <div className="cs-intro-logo-box">
          <ShieldLogo className="cs-intro-shield-icon" />
          <div className="cs-intro-scanline" />
        </div>

        <div className="cs-intro-text-group">
          <h1 className="cs-intro-brand">
            Clear<span className="cs-intro-accent">Scan</span>
          </h1>
          <p className="cs-intro-tagline">Scan Before You Trust.</p>
        </div>

        <div className="cs-intro-status-box">
          <div className="cs-intro-progress-bar">
            <div className="cs-intro-progress-fill" />
          </div>
          <p className="cs-intro-status-text">Securing your browsing experience...</p>
        </div>
      </div>

      <button
        onClick={() => setExiting(true)}
        className="cs-intro-skip-btn"
        aria-label="Skip introduction"
      >
        Skip Intro
      </button>

      <span className="sr-only">ClearScan is loading…</span>
    </div>
  );
}
