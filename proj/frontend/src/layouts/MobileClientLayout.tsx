import { useEffect, useState } from "react";
import { MapPin, CreditCard, User, ChevronLeft } from "lucide-react";

import MobileTopBar from "./MobileTopBar";
import MobileAccountTab from "../app/MobileAccountTab";
import MobileSubscriptionsTab from "../app/MobileSubscriptionsTab";
import ParkList from "../components/ParkList";
import OccupancyDashboard from "../components/OccupancyDashboard";
import OccupancyHistoryChart from "../components/OccupancyHistoryChart";
import BottomTabButton from "../components/BottomTabButton";
import Spinner from "../components/Spinner";

import { getParkOccupancyDashboard } from "../services/OccupancyService";
import { useOccupancyLive } from "../hooks/useOccupancyLive";
import type { OccupancyDashboardDTO } from "../types/occupancy";
import type { AuthUser } from "../routes/ProtectedRoute";

type Tab = "parks" | "subscriptions" | "account";

type MobileClientLayoutProps = {
  user: AuthUser | null;
  isAuthenticated: boolean;
  onLogout?: () => void;
};

export default function MobileClientLayout({
  user,
  isAuthenticated,
  onLogout,
}: MobileClientLayoutProps) {
  const [activeTab, setActiveTab] = useState<Tab>("parks");
  const [selectedParkId, setSelectedParkId] = useState<number | null>(null);
  const [initialData, setInitialData] = useState<OccupancyDashboardDTO | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const liveData = useOccupancyLive(selectedParkId, initialData);

  useEffect(() => {
    if (!selectedParkId) {
      setInitialData(null);
      return;
    }
    setLoading(true);
    setError(null);
    getParkOccupancyDashboard(selectedParkId)
      .then(setInitialData)
      .catch(() => setError("Não foi possível carregar o dashboard."))
      .finally(() => setLoading(false));
  }, [selectedParkId]);

  function handleSelectPark(parkId: number) {
    setSelectedParkId(parkId);
  }

  function handleBack() {
    setSelectedParkId(null);
  }

  function handleParksTabPress() {
    if (activeTab === "parks" && selectedParkId !== null) {
      handleBack();
    } else {
      setActiveTab("parks");
    }
  }

  return (
    <div className="flex flex-col h-[100dvh] bg-bg">
      <div className="shrink-0 bg-bg" style={{ height: "env(safe-area-inset-top)" }} />
      <MobileTopBar displayName={user?.name} />

      <main className="flex-1 overflow-y-auto overscroll-contain">
        {activeTab === "account" ? (
          <MobileAccountTab user={user} onLogout={onLogout} />
        ) : activeTab === "subscriptions" ? (
          <MobileSubscriptionsTab />
        ) : selectedParkId === null ? (
          /* ── Park list ── */
          <ParkList
            onSelectPark={handleSelectPark}
            selectedParkId={selectedParkId}
            includeAccessiblePrivateParks={isAuthenticated}
          />
        ) : (
          /* ── Park detail ── */
          <>
            <button
              type="button"
              onClick={handleBack}
              className="flex items-center gap-1 px-4 py-3 text-sm font-semibold text-primary"
            >
              <ChevronLeft size={18} />
              Parques
            </button>

            {loading ? (
              <div className="flex items-center justify-center py-20 gap-3 text-text-subtle">
                <Spinner />
                A carregar dashboard…
              </div>
            ) : error ? (
              <div className="p-6 text-danger font-medium">{error}</div>
            ) : liveData ? (
              <div className="flex flex-col gap-4 pb-6">
                <OccupancyDashboard data={liveData} />
                <OccupancyHistoryChart mode="live" parkId={selectedParkId} />
              </div>
            ) : null}
          </>
        )}
      </main>

      <nav className="border-t border-border bg-surface shrink-0">
        <div className="flex">
          <BottomTabButton
            active={activeTab === "parks"}
            onClick={handleParksTabPress}
            icon={<MapPin size={20} />}
            label="Parques"
          />
          {isAuthenticated && (
            <BottomTabButton
              active={activeTab === "subscriptions"}
              onClick={() => setActiveTab("subscriptions")}
              icon={<CreditCard size={20} />}
              label="Subscrições"
            />
          )}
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
