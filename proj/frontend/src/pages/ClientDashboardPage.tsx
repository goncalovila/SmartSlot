import { useState, useEffect } from "react";
import { useOutletContext } from "react-router-dom";
import ParkList from "../components/ParkList";
import OccupancyDashboard from "../components/OccupancyDashboard";
import { getParkOccupancyDashboard } from "../services/OccupancyService";
import { useOccupancyLive } from "../hooks/useOccupancyLive";
import type { OccupancyDashboardDTO } from "../types/occupancy";
import OccupancyHistoryChart from "../components/OccupancyHistoryChart";
import type { ClientLayoutContext } from "../layouts/ClientLayout";


export default function ClientDashboardPage() {
    const [selectedParkId, setSelectedParkId] = useState<number | null>(null);
    const [initialData, setInitialData] = useState<OccupancyDashboardDTO | null>(null);
    const [loading, setLoading] = useState<boolean>(false);
    const [error, setError] = useState<string | null>(null);

    const { isClientAuthenticated } = useOutletContext<ClientLayoutContext>();

    // Initial HTTP fetch — gives us the first snapshot + loading/error UX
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

    // WebSocket takes over once initial data is ready
    const data = useOccupancyLive(selectedParkId, initialData);

    return (
            <div className="flex flex-1 overflow-hidden">
                <aside className="w-90 shrink-0 border-r border-border">
                    <ParkList
                        onSelectPark={setSelectedParkId}
                        selectedParkId={selectedParkId}
                        includeAccessiblePrivateParks={isClientAuthenticated}
                    />
                </aside>
                <main className="flex-1 overflow-y-auto p-6">
                    <div className="min-h-[calc(100%-3.5rem)]">
                        {!selectedParkId ? (
                            <div className="flex items-center justify-center h-full text-text-subtle">
                                Selecione um estacionamento para ver os detalhes.
                            </div>
                        ) : loading ? (
                            <div className="flex items-center justify-center h-full text-text-subtle">
                                <div className="w-6 h-6 rounded-full border-2 border-gray-200 border-t-primary animate-spin mr-3" />
                                A carregar dashboard…
                            </div>
                        ) : error ? (
                            <div className="p-6 text-red-500 font-medium">{error}</div>
                        ) : data ? (
                            <div className="flex flex-col gap-6">
                                <OccupancyDashboard data={data} />

                                <div className="px-6 pb-6">
                                    <OccupancyHistoryChart
                                    mode="live"
                                    parkId={selectedParkId}
                                    />
                                </div>
                            </div>
                        ) : null}
                    </div>
                </main>
            </div>
    );
}
