import { useEffect, useState } from "react";
import Navbar from "./components/Navbar";
import Sidebar from "./components/Sidebar";
import Footer from "./components/Footer";
import IntroAnimation from "./components/IntroAnimation";
import Dashboard from "./pages/Dashboard";
import ScannerPage from "./pages/ScannerPage";
import HistoryPage from "./pages/HistoryPage";
import ReportsPage from "./pages/ReportsPage";
import HelpPage from "./pages/HelpPage";
import AboutPage from "./pages/AboutPage";
import { useScanHistory } from "./hooks/useScanHistory";
import type { BackendScanResponse } from "./types/scan";
import { initializeSession, resetSession } from "./services/sessionService";

export default function App() {
  const [activePage, setActivePage] = useState<string>("dashboard");
  const [privacyOpen, setPrivacyOpen] = useState(false);
  const [introDone, setIntroDone] = useState(false);
  const [sessionReady, setSessionReady] = useState(false);
  const { history, addScan, removeScan, clearHistory, stats } = useScanHistory();

  useEffect(() => {
    window.scrollTo({ top: 0, behavior: "instant" });
  }, [activePage]);

  // Initialize anonymous session on mount (runs once per app load)
  useEffect(() => {
    void initializeSession().then(() => {
      setSessionReady(true);
    }).catch(console.error);

    // Clean up on unmount (e.g., SPA route changes)
    return () => {
      resetSession();
    };
  }, []);

  const handleScanComplete = (result: BackendScanResponse) => {
    addScan(result, activePage === "scanner" ? "qr" : "url");
  };

  if (!introDone && !sessionReady) {
    return null; // Show intro animation only
  }

  return (
    <div className={`cs-app-frame flex flex-col bg-slate-950 text-slate-100 antialiased selection:bg-teal-500/20 selection:text-teal-200 ${activePage === "dashboard" ? "lg:h-screen lg:max-h-screen lg:overflow-hidden min-h-screen" : "min-h-screen"}`}>
      {!introDone && (
        <IntroAnimation onDone={() => setIntroDone(true)} />
      )}
      <a className="skip-link" href="#content">Skip to content</a>
      <div className="flex min-h-0 flex-1">
        <Sidebar
          activePage={activePage}
          onNavigate={setActivePage}
        />
        <div className={`flex min-w-0 flex-1 flex-col ${activePage === "dashboard" ? "lg:h-full lg:overflow-hidden" : ""}`}>
          <Navbar
            key={activePage}
            activePage={activePage}
            onNavigate={setActivePage}
            historyCount={history.length}
          />
          <main id="content" tabIndex={-1} className={`mx-auto min-h-0 w-full max-w-none flex-1 px-4 py-3 sm:px-6 ${
            activePage === "dashboard"
              ? "lg:px-7 lg:py-2 xl:py-2.5 lg:h-full lg:flex lg:flex-col lg:justify-between lg:overflow-hidden"
              : activePage === "history" || activePage === "reports" || activePage === "scanner" || activePage === "manual" || activePage === "learn" || activePage === "help"
                ? "lg:px-8 lg:py-6"
                : "lg:px-5 lg:pb-8 lg:pt-4 xl:pb-5 xl:pl-8 xl:pr-3"
          }`}>
            {activePage === "dashboard" && (
              <Dashboard
                stats={stats}
                recentScans={history}
                onNavigate={setActivePage}
                onScanComplete={handleScanComplete}
              />
            )}

            {activePage === "scanner" && (
              <ScannerPage onScanComplete={handleScanComplete} defaultTab="qr" />
            )}

            {activePage === "manual" && (
              <ScannerPage onScanComplete={handleScanComplete} defaultTab="url" />
            )}

            {activePage === "history" && (
              <HistoryPage
                history={history}
                onClearHistory={clearHistory}
                onRemoveItem={removeScan}
                reportView={false}
                onNavigate={setActivePage}
              />
            )}

            {activePage === "reports" && (
              <ReportsPage
                history={history}
                onNavigate={setActivePage}
              />
            )}

            {(activePage === "learn" || activePage === "help") && (
              <HelpPage onNavigate={setActivePage} />
            )}

            {activePage === "about" && <AboutPage />}
          </main>
        </div>
      </div>
      <Footer onNavigate={setActivePage} privacyOpen={privacyOpen} onPrivacyOpenChange={setPrivacyOpen} />
    </div>
  );
}
