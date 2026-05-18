import { useCallback, useEffect, useMemo, useState, type ReactNode } from "react";
import { useOutletContext } from "react-router-dom";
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
} from "../services/alertService.ts";
import { useAlertsLive } from "../hooks/useAlertsLive.ts";
import type { AuthUser } from "../routes/ProtectedRoute.tsx";
import type { AlertDTO } from "../types/alert.ts";

function formatDateTime(value: string) {
  const date = new Date(value);

  return date.toLocaleString("pt-PT", {
    day: "2-digit",
    month: "short",
    year: "numeric",
    hour: "2-digit",
    minute: "2-digit",
  });
}

function formatSpot(alert: AlertDTO) {
  const spot = alert.spotName ?? `Lugar #${alert.spotId}`;
  const location = [alert.floorName, alert.sectionName]
    .filter(Boolean)
    .join(" · ");

  return location ? `${spot} · ${location}` : spot;
}

function sortAlerts(alerts: AlertDTO[]) {
  return [...alerts].sort(
    (a, b) =>
      new Date(b.alertTime).getTime() - new Date(a.alertTime).getTime()
  );
}

function upsertAlert(alerts: AlertDTO[], alert: AlertDTO) {
  const exists = alerts.some((currentAlert) => currentAlert.id === alert.id);

  if (!exists) {
    return [alert, ...alerts];
  }

  return alerts.map((currentAlert) =>
    currentAlert.id === alert.id ? alert : currentAlert
  );
}

export default function ManagerAlertsPage() {
  const user = useOutletContext<AuthUser>();
  const [alerts, setAlerts] = useState<AlertDTO[]>([]);
  const [activeAlerts, setActiveAlerts] = useState<AlertDTO[]>([]);
  const [loading, setLoading] = useState(true);
  const [resolvingId, setResolvingId] = useState<number | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);

  const resolvedAlerts = useMemo(
    () => sortAlerts(alerts.filter((alert) => alert.resolved)),
    [alerts]
  );

  const sortedActiveAlerts = useMemo(
    () => sortAlerts(activeAlerts),
    [activeAlerts]
  );

  const handleLiveAlert = useCallback((alert: AlertDTO) => {
    setSuccess(null);
    setAlerts((currentAlerts) => upsertAlert(currentAlerts, alert));
    setActiveAlerts((currentAlerts) =>
      alert.resolved
        ? currentAlerts.filter((currentAlert) => currentAlert.id !== alert.id)
        : upsertAlert(currentAlerts, alert)
    );
  }, []);

  useAlertsLive(user?.park?.id, handleLiveAlert);

  const loadAlerts = useCallback(async (showLoading = false) => {
    try {
      if (showLoading) {
        setLoading(true);
      }
      setError(null);

      const [allAlerts, unresolvedAlerts] = await Promise.all([
        getManagerAlerts(),
        getManagerActiveAlerts(),
      ]);

      setAlerts(allAlerts);
      setActiveAlerts(unresolvedAlerts);
    } catch (loadError) {
      setError(
        loadError instanceof Error
          ? loadError.message
          : "Não foi possível carregar os alertas."
      );
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    void loadAlerts(true);

    const intervalId = window.setInterval(() => {
      void loadAlerts(false);
    }, 10000);

    return () => window.clearInterval(intervalId);
  }, [loadAlerts]);

  async function handleResolve(alertId: number) {
    try {
      setResolvingId(alertId);
      setError(null);
      setSuccess(null);

      await resolveManagerAlert(alertId);
      setSuccess("Alerta marcado como resolvido.");
      await loadAlerts(false);
    } catch (resolveError) {
      setError(
        resolveError instanceof Error
          ? resolveError.message
          : "Não foi possível resolver o alerta."
      );
    } finally {
      setResolvingId(null);
    }
  }

  if (loading) {
    return (
      <div className="card flex items-center gap-3 text-sm text-text-subtle">
        <div className="h-6 w-6 animate-spin rounded-full border-2 border-gray-200 border-t-primary" />
        A carregar alertas...
      </div>
    );
  }

  return (
    <div className="mx-auto flex w-full max-w-7xl flex-col gap-6">
      <div>
        <div>
          <h1 className="text-2xl font-bold text-primary">Alertas</h1>
          <p className="text-sm text-text-muted">
            Consulte infrações em lugares reserváveis do seu parque.
          </p>
        </div>
      </div>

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

      <section className="grid gap-4 md:grid-cols-3">
        <MetricCard
          icon={<CircleAlert />}
          label="Por resolver"
          value={String(activeAlerts.length)}
          danger={activeAlerts.length > 0}
        />
        <MetricCard
          icon={<CheckCircle2 />}
          label="Resolvidos"
          value={String(resolvedAlerts.length)}
        />
        <MetricCard
          icon={<AlertTriangle />}
          label="Total"
          value={String(alerts.length)}
        />
      </section>

      <section className="card">
        <div className="mb-5 flex items-center justify-between gap-3">
          <h2 className="text-lg font-semibold text-primary">
            Alertas por resolver
          </h2>
          {activeAlerts.length > 0 && (
            <span className="rounded-full bg-danger-light px-3 py-1 text-xs font-bold text-danger">
              {activeAlerts.length}
            </span>
          )}
        </div>

        {sortedActiveAlerts.length === 0 ? (
          <p className="rounded-xl bg-gray-50 p-5 text-sm text-text-muted">
            Não existem alertas por resolver.
          </p>
        ) : (
          <div className="grid gap-3">
            {sortedActiveAlerts.map((alert) => (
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

      <section className="card">
        <h2 className="mb-5 text-lg font-semibold text-primary">
          Alertas resolvidos
        </h2>

        {resolvedAlerts.length === 0 ? (
          <p className="rounded-xl bg-gray-50 p-5 text-sm text-text-muted">
            Ainda não existem alertas resolvidos.
          </p>
        ) : (
          <div className="overflow-hidden rounded-xl border border-border">
            <table className="w-full text-left text-sm">
              <thead className="bg-gray-50 text-xs uppercase text-text-muted">
                <tr>
                  <th className="px-4 py-3">Matrícula</th>
                  <th className="px-4 py-3">Lugar</th>
                  <th className="px-4 py-3">Data</th>
                  <th className="px-4 py-3 text-right">Estado</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-border">
                {resolvedAlerts.map((alert) => (
                  <tr key={alert.id}>
                    <td className="px-4 py-4 font-semibold text-text">
                      {alert.abusiveLicensePlate}
                    </td>
                    <td className="px-4 py-4 text-text-muted">
                      {formatSpot(alert)}
                    </td>
                    <td className="px-4 py-4 text-text-muted">
                      {formatDateTime(alert.alertTime)}
                    </td>
                    <td className="px-4 py-4 text-right">
                      <span className="rounded-full bg-green-50 px-3 py-1 text-xs font-bold text-primary">
                        Resolvido
                      </span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>
    </div>
  );
}

function MetricCard({
  icon,
  label,
  value,
  danger = false,
}: {
  icon: ReactNode;
  label: string;
  value: string;
  danger?: boolean;
}) {
  return (
    <div className="card flex items-center justify-between">
      <div>
        <p className="text-sm font-semibold text-text-muted">{label}</p>
        <p className={`mt-2 text-3xl font-bold ${danger ? "text-danger" : "text-primary"}`}>
          {value}
        </p>
      </div>
      <div className={`[&>svg]:h-7 [&>svg]:w-7 ${danger ? "text-danger" : "text-primary"}`}>
        {icon}
      </div>
    </div>
  );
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
      <div className="flex flex-wrap items-start justify-between gap-4">
        <div>
          <p className="flex items-center gap-2 text-sm font-semibold text-danger">
            <AlertTriangle className="h-4 w-4" />
            Infração detetada
          </p>
          <h3 className="mt-2 text-xl font-bold text-text">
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
          {resolving ? "A guardar..." : "Marcar como resolvido"}
        </button>
      </div>

      <div className="mt-4 grid gap-3 text-sm text-text-muted md:grid-cols-2">
        <p className="flex items-center gap-2">
          <MapPin className="h-4 w-4" />
          {formatSpot(alert)}
        </p>
        <p className="flex items-center gap-2">
          <CalendarClock className="h-4 w-4" />
          {formatDateTime(alert.alertTime)}
        </p>
        <p className="flex items-center gap-2 md:col-span-2">
          <Car className="h-4 w-4" />
          Veículo sem autorização para este lugar
        </p>
      </div>
    </article>
  );
}
