import { useEffect, useState } from "react";
import MaxOccupancy from "../components/MaxOccupancy";
import PeakTimes from "../components/PeakTimes";
import DashboardSummary from "../components/ManagerDashboardSummary";
import OccupancyHistorySection from "../components/OccupancyHistorySection";
import { getAvailableSpots } from "../services/analyticsService";
import type { SpotType } from "../services/analyticsService";

export default function ManagerOccupancyHistoryPage() {
  const [availableSpotTypes, setAvailableSpotTypes] = useState<SpotType[]>([]);

  useEffect(() => {
    async function loadAvailableSpotTypes() {
      const data = await getAvailableSpots();

      setAvailableSpotTypes(data.spotTypesAvailable ?? []);
    }

    void loadAvailableSpotTypes();
  }, []);

  return (
    <div className="flex-1 space-y-6">
      <DashboardSummary />
      <PeakTimes />
      <MaxOccupancy />
      <OccupancyHistorySection availableSpotTypes={availableSpotTypes} />
    </div>
  );
}