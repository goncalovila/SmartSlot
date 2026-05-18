import { useState, useEffect, useCallback } from "react";
import OccupancyDashboard from "../components/OccupancyDashboard";
import DetailedFloorView from "../components/DetailedFloorView";
import { getManagerParkOccupancyDashboard } from "../services/OccupancyService";
import { useOccupancyLive } from "../hooks/useOccupancyLive";
import type { OccupancyDashboardDTO } from "../types/occupancy";
import OccupancyHistoryChart from "../components/OccupancyHistoryChart";

export default function ManagerDashboardPage() {
    const [initialData, setInitialData] = useState<OccupancyDashboardDTO | null>(null);
    const [loading, setLoading] = useState<boolean>(true);
    const [error, setError] = useState<string | null>(null);

    // Kept for manual refresh after spot edits in DetailedFloorView
    const fetchDashboardData = useCallback(() => {
        getManagerParkOccupancyDashboard()
            .then(setInitialData)
            .catch(console.error);
    }, []);

    useEffect(() => {
        setLoading(true);
        setError(null);
        getManagerParkOccupancyDashboard()
            .then(setInitialData)
            .catch(() => setError("Falha na comunicação com a API."))
            .finally(() => setLoading(false));
    }, []);

    const data = useOccupancyLive(initialData?.id ?? null, initialData, "/topic/occupancy/manager/");

    if (loading) return <div className="flex justify-center h-full items-center">A carregar...</div>;
    if (error) return <div className="flex justify-center h-full items-center text-danger">{error}</div>;
    if (!data) return null;

    return (
        <div className="w-full h-full flex flex-col">
            <OccupancyDashboard data={data} />
            <div className="px-6 pb-6 flex flex-col gap-6">
                <DetailedFloorView onSpotUpdated={fetchDashboardData} liveData={data} />
                <OccupancyHistoryChart mode="live" parkId={data.id}/>
            </div>
        </div>
    );
}