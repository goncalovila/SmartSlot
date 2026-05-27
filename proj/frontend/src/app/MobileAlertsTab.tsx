import { useCallback, useEffect, useMemo, useState } from "react";
import {
  AlertTriangle,
  CalendarClock,
  Car,
  CheckCircle2,
  CircleAlert,
  MapPin,
} from "lucide-react";
import {
  getManagerActiveAlerts,
  getManagerAlerts,
  resolveManagerAlert,
} from "../services/alertService";
import { useAlertsLive } from "../hooks/useAlertsLive";
import Spinner from "../components/Spinner";
import type { AlertDTO } from "../types/alert";

function formatDateTime(value: string) {
  return new Date(value).toLocaleString("pt-PT", {
    day: "2-digit",
    month: "short",
    year: "numeric",
    hour: "2-digit",
    minute: "2-digit",
  });
}

function formatSpot(alert: AlertDTO) {
  const spot = alert.spotName ?? `Lugar #${alert.spotId}`;
  const location = [alert.floorName, alert.sectionName].filter(Boolean).join(" · ");
  return location ? `${spot} · ${location}` : spot;
}

function sortAlerts(list: AlertDTO[]) {
  return [...list].sort(
    (a, b) => new Date(b.alertTime).getTime() - new Date(a.alertTime).getTime()
  );
}

function upsertAlert(list: AlertDTO[], alert: AlertDTO) {
  const exists = list.some((a) => a.id === alert.id);
  if (!exists) return [alert, ...list];
  return list.map((a) => (a.id === alert.id ? alert : a));
}

function AlertCard({
  alert,
  resolving,
  onResolve,
}: {
  alert: AlertDTO;
  resolving: boolean;
  onResolve: () => void;
}) {
  return (
    <article className="rounded-xl border border-danger-border bg-white p-4">
      <div className="flex flex-wrap items-start justify-between gap-3">
        <div>
          <p className="flex items-center gap-2 text-sm font-semibold text-danger">
            <AlertTriangle className="h-4 w-4" />
            Infração detetada
          </p>
          <h3 className="mt-1.5 text-lg font-bold text-text">
            {alert.abusiveLicensePlate}
          </h3>
        </div>
        <button
          type="button"
          onClick={onResolve}
          disabled={resolving}
          className="inline-flex items-center gap-2 rounded-lg border border-primary px-3 py-2 text-sm font-semibold text-primary hover:bg-primary-light disabled:opacity-60"
        >
          <CheckCircle2 className="h-4 w-4" />
          {resolving ? "A guardar..." : "Resolver"}
        </button>
      </div>
      <div className="mt-3 grid gap-2 text-sm text-text-muted">
        <p className="flex items-center gap-2">
          <MapPin className="h-4 w-4 shrink-0" />
          {formatSpot(alert)}
        </p>
        <p className="flex items-center gap-2">
          <CalendarClock className="h-4 w-4 shrink-0" />
          {formatDateTime(alert.alertTime)}
        </p>
        <p className="flex items-center gap-2">
          <Car className="h-4 w-4 shrink-0" />
          Veículo sem autorização para este lugar
        </p>
      </div>
    </article>
  );
}

export default function MobileAlertsTab({ parkId }: { parkId: number | null }) {
  const [alerts, setAlerts] = useState<AlertDTO[]>([]);
  const [activeAlerts, setActiveAlerts] = useState<AlertDTO[]>([]);
  const [loading, setLoading] = useState(true);
  const [resolvingId, setResolvingId] = useState<number | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);

  const resolvedAlerts = useMemo(
    () => sortAlerts(alerts.filter((a) => a.resolved)),
    [alerts]
  );
  const sortedActive = useMemo(() => sortAlerts(activeAlerts), [activeAlerts]);

  const handleLiveAlert = useCallback((alert: AlertDTO) => {
    setSuccess(null);
    setAlerts((prev) => upsertAlert(prev, alert));
    setActiveAlerts((prev) => {
      if (alert.resolved) return prev.filter((a) => a.id !== alert.id);
      return upsertAlert(prev, alert);
    });
  }, []);

  useAlertsLive(parkId, handleLiveAlert);

  const loadAlerts = useCallback(async (showLoading = false) => {
    try {
      if (showLoading) setLoading(true);
      setError(null);
      const [all, active] = await Promise.all([
        getManagerAlerts(),
        getManagerActiveAlerts(),
      ]);
      setAlerts(all);
      setActiveAlerts(active);
    } catch {
      setError("Não foi possível carregar os alertas.");
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    void loadAlerts(true);
    const id = window.setInterval(() => void loadAlerts(false), 10_000);
    return () => window.clearInterval(id);
  }, [loadAlerts]);

  async function handleResolve(alertId: number) {
    try {
      setResolvingId(alertId);
      setError(null);
      setSuccess(null);
      await resolveManagerAlert(alertId);
      setSuccess("Alerta marcado como resolvido.");
      await loadAlerts(false);
    } catch {
      setError("Não foi possível resolver o alerta.");
    } finally {
      setResolvingId(null);
    }
  }

  if (loading) {
    return (
      <div className="flex items-center gap-3 p-6 text-sm text-text-subtle">
        <Spinner />
        A carregar alertas...
      </div>
    );
  }

  return (
    <div className="flex flex-col gap-5 p-4">
      <h1 className="text-xl font-bold text-primary">Alertas</h1>

      {error && (
        <div className="rounded-xl border border-danger-border bg-danger-light px-4 py-3 text-sm font-semibold text-danger">
          {error}
        </div>
      )}
      {success && (
        <div className="rounded-xl border border-green-200 bg-green-50 px-4 py-3 text-sm font-semibold text-primary">
          {success}
        </div>
      )}

      <div className="grid grid-cols-3 gap-3">
        {[
          { icon: <CircleAlert className="h-5 w-5" />, label: "Por resolver", value: activeAlerts.length, danger: activeAlerts.length > 0 },
          { icon: <CheckCircle2 className="h-5 w-5" />, label: "Resolvidos", value: resolvedAlerts.length, danger: false },
          { icon: <AlertTriangle className="h-5 w-5" />, label: "Total", value: alerts.length, danger: false },
        ].map(({ icon, label, value, danger }) => (
          <div key={label} className="card p-4 flex flex-col gap-1">
            <div className={danger ? "text-danger" : "text-primary"}>{icon}</div>
            <p className={`text-xl font-bold ${danger ? "text-danger" : "text-primary"}`}>
              {value}
            </p>
            <p className="text-xs text-text-muted leading-tight">{label}</p>
          </div>
        ))}
      </div>

      <section className="card">
        <div className="mb-4 flex items-center justify-between">
          <h2 className="text-base font-semibold text-primary">Por resolver</h2>
          {activeAlerts.length > 0 && (
            <span className="rounded-full bg-danger-light px-2.5 py-0.5 text-xs font-bold text-danger">
              {activeAlerts.length}
            </span>
          )}
        </div>
        {sortedActive.length === 0 ? (
          <p className="rounded-xl bg-gray-50 p-4 text-sm text-text-muted">
            Não existem alertas por resolver.
          </p>
        ) : (
          <div className="flex flex-col gap-3">
            {sortedActive.map((alert) => (
              <AlertCard
                key={alert.id}
                alert={alert}
                resolving={resolvingId === alert.id}
                onResolve={() => void handleResolve(alert.id)}
              />
            ))}
          </div>
        )}
      </section>

      {resolvedAlerts.length > 0 && (
        <section className="card">
          <h2 className="mb-4 text-base font-semibold text-primary">Resolvidos</h2>
          <div className="flex flex-col gap-3">
            {resolvedAlerts.map((alert) => (
              <div key={alert.id} className="flex flex-col gap-1 rounded-xl bg-gray-50 p-3 text-sm">
                <p className="font-semibold text-text">{alert.abusiveLicensePlate}</p>
                <p className="text-text-muted">{formatSpot(alert)}</p>
                <p className="text-text-subtle">{formatDateTime(alert.alertTime)}</p>
              </div>
            ))}
          </div>
        </section>
      )}
    </div>
  );
}
