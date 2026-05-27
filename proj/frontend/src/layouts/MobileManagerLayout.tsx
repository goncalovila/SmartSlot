import { useCallback, useEffect, useState } from "react";
import {
  LayoutDashboard,
  BarChart3,
  BellRing,
  User,
  LogOut,
} from "lucide-react";

import MobileTopBar from "./MobileTopBar";
import MobileAccountTab from "../app/MobileAccountTab";
import MobileAlertsTab from "../app/MobileAlertsTab";
import OccupancyDashboard from "../components/OccupancyDashboard";
import OccupancyHistoryChart from "../components/OccupancyHistoryChart";
import ManagerDashboardSummary from "../components/ManagerDashboardSummary";
import PeakTimes from "../components/PeakTimes";
import BottomTabButton from "../components/BottomTabButton";

import { getManagerParkOccupancyDashboard } from "../services/OccupancyService";
import { getManagerActiveAlerts } from "../services/alertService";
import { useOccupancyLive } from "../hooks/useOccupancyLive";
import { useAlertsLive } from "../hooks/useAlertsLive";
import type { OccupancyDashboardDTO } from "../types/occupancy";
import type { AuthUser } from "../routes/ProtectedRoute";
import type { AlertDTO } from "../types/alert";

type Tab = "live" | "analytics" | "alerts" | "account";

// ─── Analytics tab ───────────────────────────────────────────────────────────

function AnalyticsTab() {
  return (
    <div className="flex flex-col gap-5 p-4">
      <h1 className="text-xl font-bold text-primary">Análise</h1>
      <ManagerDashboardSummary />
      <PeakTimes />
    </div>
  );
}

// ─── Live tab ────────────────────────────────────────────────────────────────

function LiveTab({
  data,
  loading,
  error,
}: {
  data: OccupancyDashboardDTO | null;
  loading: boolean;
  error: string | null;
}) {
  if (loading) {
    return (
      <div className="flex items-center justify-center h-full text-text-subtle">
        A carregar...
      </div>
    );
  }
  if (error) {
    return (
      <div className="flex items-center justify-center h-full text-danger p-6">
        {error}
      </div>
    );
  }
  if (!data) return null;

  return (
    <div className="flex flex-col gap-4 pb-6">
      <OccupancyDashboard data={data} />
      <OccupancyHistoryChart mode="live" parkId={data.id} />
    </div>
  );
}

// ─── Main component ──────────────────────────────────────────────────────────

export default function MobileManagerLayout({
  user,
  onLogout,
}: {
  user: AuthUser;
  onLogout?: () => void;
}) {
  const [activeTab, setActiveTab] = useState<Tab>("live");

  // Live occupancy data
  const [initialData, setInitialData] = useState<OccupancyDashboardDTO | null>(null);
  const [loadingLive, setLoadingLive] = useState(true);
  const [errorLive, setErrorLive] = useState<string | null>(null);
  const liveData = useOccupancyLive(
    initialData?.id ?? null,
    initialData,
    "/topic/occupancy/manager/"
  );

  // Alert badge count
  const [activeAlertIds, setActiveAlertIds] = useState<Set<number>>(new Set());
  const handleLiveAlert = useCallback((alert: AlertDTO) => {
    setActiveAlertIds((prev) => {
      const next = new Set(prev);
      if (alert.resolved) next.delete(alert.id);
      else next.add(alert.id);
      return next;
    });
  }, []);
  useAlertsLive(user.park?.id ?? null, handleLiveAlert);

  useEffect(() => {
    getManagerActiveAlerts()
      .then((list) => setActiveAlertIds(new Set(list.map((a) => a.id))))
      .catch(() => {});
  }, []);

  useEffect(() => {
    getManagerParkOccupancyDashboard()
      .then(setInitialData)
      .catch(() => setErrorLive("Falha na comunicação com a API."))
      .finally(() => setLoadingLive(false));
  }, []);

  if (!user.park) {
    return (
      <div className="flex flex-col h-[100dvh] bg-bg">
        <div className="shrink-0 bg-bg" style={{ height: "env(safe-area-inset-top)" }} />
        <MobileTopBar displayName={user.email} />
        <div className="flex flex-1 flex-col items-center justify-center gap-6 text-text-subtle p-6 text-center">
          <p>Crie um estacionamento para ver os detalhes.</p>
          <button
            type="button"
            onClick={onLogout}
            className="flex items-center gap-2 px-4 py-2.5 rounded-xl border border-danger-border bg-danger-light text-sm font-semibold text-danger"
          >
            <LogOut size={16} />
            Terminar sessão
          </button>
        </div>
      </div>
    );
  }

  return (
    <div className="flex flex-col h-[100dvh] bg-bg">
      <div className="shrink-0 bg-bg" style={{ height: "env(safe-area-inset-top)" }} />
      <MobileTopBar displayName={user.park.name} />

      <main className="flex-1 overflow-y-auto overscroll-contain">
        {activeTab === "live" && (
          <LiveTab data={liveData} loading={loadingLive} error={errorLive} />
        )}
        {activeTab === "analytics" && <AnalyticsTab />}
        {activeTab === "alerts" && <MobileAlertsTab parkId={user.park.id} />}
        {activeTab === "account" && (
          <MobileAccountTab user={user} onLogout={onLogout} />
        )}
      </main>

      <nav className="border-t border-border bg-surface shrink-0">
        <div className="flex">
          <BottomTabButton
            active={activeTab === "live"}
            onClick={() => setActiveTab("live")}
            icon={<LayoutDashboard size={20} />}
            label="Live"
          />
          <BottomTabButton
            active={activeTab === "analytics"}
            onClick={() => setActiveTab("analytics")}
            icon={<BarChart3 size={20} />}
            label="Análise"
          />
          <BottomTabButton
            active={activeTab === "alerts"}
            onClick={() => setActiveTab("alerts")}
            icon={<BellRing size={20} />}
            label="Alertas"
            badge={activeAlertIds.size}
          />
          <BottomTabButton
            active={activeTab === "account"}
            onClick={() => setActiveTab("account")}
            icon={<User size={20} />}
            label="Conta"
          />
        </div>
        <div style={{ height: "env(safe-area-inset-bottom)" }} />
      </nav>
    </div>
  );
}
