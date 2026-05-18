import MaxOccupancy from "../components/MaxOccupancy";
import PeakTimes from "../components/PeakTimes";
import DashboardSummary from "../components/ManagerDashboardSummary";
import OccupancyHistorySection from "../components/OccupancyHistorySection";

export default function ManagerOccupancyHistoryPage() {
  return (
      <div className="flex-1 space-y-6">
          <DashboardSummary />
          <PeakTimes />
          <MaxOccupancy />
          <OccupancyHistorySection />
      </div>
  );
}