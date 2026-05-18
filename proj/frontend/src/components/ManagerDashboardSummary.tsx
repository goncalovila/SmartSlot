import { useEffect, useState } from "react";
import { getDetailedDashboardSummary } from "../services/analyticsService";
import { ManagerSummaryCard } from "./ManagerSummaryCard";

type DashboardSummaryResponse = {
  totalVisits: number;
  avgOccupancyTax: number;
  avgStayDuration: string;
};

export default function ManagerDashboardSummary() {
  const [summary, setSummary] = useState<DashboardSummaryResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  async function loadSummary() {
    try {
      setLoading(true);
      setError(null);
      const response = (await getDetailedDashboardSummary()) as DashboardSummaryResponse;
      setSummary(response);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Erro ao carregar resumo do dashboard.");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => { loadSummary(); }, []);

  if (loading) {
    return (
      <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
        <ManagerSummaryCard title="Total de visitantes"          value="A carregar..." />
        <ManagerSummaryCard title="Taxa média de ocupação"       value="A carregar..." />
        <ManagerSummaryCard title="Tempo médio de permanência"   value="A carregar..." />
      </div>
    );
  }

  if (error || !summary) {
    return (
      <div className="card">
        <p className="status-error">{error || "Erro ao carregar dados."}</p>
      </div>
    );
  }

  return (
    <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
      <ManagerSummaryCard title="Total de visitantes"        value={formatNumber(summary.totalVisits)} />
      <ManagerSummaryCard title="Taxa média de ocupação"     value={`${summary.avgOccupancyTax}%`} />
      <ManagerSummaryCard title="Tempo médio de permanência" value={formatDuration(summary.avgStayDuration)} />
    </div>
  );
}

function formatNumber(value: number) {
  return new Intl.NumberFormat("en-US").format(value);
}

function formatDuration(duration?: string | null) {
  if (!duration) return "--";
  const hoursMatch   = duration.match(/(\d+)H/);
  const minutesMatch = duration.match(/(\d+)M/);
  const hours   = hoursMatch   ? Number(hoursMatch[1])   : 0;
  const minutes = minutesMatch ? Number(minutesMatch[1]) : 0;
  if (hours > 0) return `${hours}h ${String(minutes).padStart(2, "0")}m`;
  return `${minutes}m`;
}
