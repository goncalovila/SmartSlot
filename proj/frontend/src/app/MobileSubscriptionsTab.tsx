import { useEffect, useState } from "react";
import {
  CalendarDays,
  MapPin,
  ParkingCircle,
  Plus,
  Trash2,
  ChevronLeft,
  CheckCircle2,
} from "lucide-react";
import {
  cancelSubscription,
  getAvailableSubscriptionSpots,
  getClientSubscriptions,
  subscribeToPark,
  subscribeToSpot,
} from "../services/subscriptionService";
import { getParks } from "../services/OccupancyService";
import type { OccupancySummaryDTO } from "../types/occupancy";
import type { SubscriptionResponseDTO, SubscriptionSpotDTO } from "../types/subscription";

type Step = "list" | "select-park" | "select-spot";

function formatDate(value: string) {
  const [year, month, day] = value.split("-").map(Number);
  return new Date(year, month - 1, day).toLocaleDateString("pt-PT", {
    day: "2-digit",
    month: "short",
    year: "numeric",
  });
}

function formatSpotType(type: SubscriptionSpotDTO["type"]) {
  const labels: Record<string, string> = {
    STANDARD: "Normal",
    ELECTRIC: "Elétrico",
    REDUCED_MOBILITY: "Mobilidade reduzida",
    MOTO: "Mota",
  };
  return labels[type] ?? type;
}

export default function MobileSubscriptionsTab() {
  const [step, setStep] = useState<Step>("list");
  const [subscriptions, setSubscriptions] = useState<SubscriptionResponseDTO[]>([]);
  const [parks, setParks] = useState<OccupancySummaryDTO[]>([]);
  const [selectedPark, setSelectedPark] = useState<OccupancySummaryDTO | null>(null);
  const [availableSpots, setAvailableSpots] = useState<SubscriptionSpotDTO[]>([]);
  const [selectedSpotId, setSelectedSpotId] = useState<number | null>(null);

  const [loading, setLoading] = useState(true);
  const [loadingSpots, setLoadingSpots] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [cancellingId, setCancellingId] = useState<number | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);

  async function loadSubscriptions() {
    try {
      setLoading(true);
      setError(null);
      setSubscriptions(await getClientSubscriptions());
    } catch {
      setError("Não foi possível carregar as subscrições.");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    void loadSubscriptions();
  }, []);

  async function openSubscribeFlow() {
    setError(null);
    setSuccess(null);
    setSelectedPark(null);
    setSelectedSpotId(null);
    setAvailableSpots([]);
    try {
      setParks(await getParks());
    } catch {
      setParks([]);
    }
    setStep("select-park");
  }

  async function handleSelectPark(park: OccupancySummaryDTO) {
    setSelectedPark(park);
    setSelectedSpotId(null);
    setLoadingSpots(true);
    try {
      setAvailableSpots(await getAvailableSubscriptionSpots(park.id));
    } catch {
      setAvailableSpots([]);
    } finally {
      setLoadingSpots(false);
    }
    setStep("select-spot");
  }

  async function handleSubscribe(spotId: number | null) {
    if (!selectedPark) return;
    setSubmitting(true);
    setError(null);
    try {
      if (spotId) {
        await subscribeToSpot(spotId);
      } else {
        await subscribeToPark(selectedPark.id);
      }
      setSuccess("Subscrição criada com sucesso.");
      setStep("list");
      await loadSubscriptions();
    } catch {
      setError("Não foi possível criar a subscrição.");
    } finally {
      setSubmitting(false);
    }
  }

  async function handleCancel(subId: number) {
    setCancellingId(subId);
    setError(null);
    setSuccess(null);
    try {
      await cancelSubscription(subId);
      setSuccess("Subscrição cancelada.");
      await loadSubscriptions();
    } catch {
      setError("Não foi possível cancelar a subscrição.");
    } finally {
      setCancellingId(null);
    }
  }

  // ── Park selection step ──────────────────────────────────────────────────────
  if (step === "select-park") {
    return (
      <div className="flex flex-col h-full">
        <div className="flex items-center gap-1 px-4 py-3 border-b border-border bg-surface">
          <button
            type="button"
            onClick={() => setStep("list")}
            className="flex items-center gap-1 text-sm font-semibold text-primary"
          >
            <ChevronLeft size={18} />
            Voltar
          </button>
          <span className="ml-2 text-sm font-semibold text-text">Escolher parque</span>
        </div>
        <div className="flex flex-col gap-3 p-4 overflow-y-auto flex-1">
          {parks.length === 0 ? (
            <p className="py-10 text-center text-sm text-text-muted">
              Nenhum parque disponível.
            </p>
          ) : (
            parks.map((park) => (
              <button
                key={park.id}
                type="button"
                onClick={() => void handleSelectPark(park)}
                className="text-left rounded-2xl border border-border bg-white p-4 flex flex-col gap-1 hover:border-primary transition"
              >
                <p className="font-semibold text-text">{park.name}</p>
                <p className="flex items-center gap-1 text-xs text-text-muted">
                  <MapPin size={12} />
                  {park.address}
                </p>
                <p className="mt-1 text-xs text-text-subtle">
                  {park.available}/{park.activeCount} lugares disponíveis
                </p>
              </button>
            ))
          )}
        </div>
      </div>
    );
  }

  // ── Spot selection step ──────────────────────────────────────────────────────
  if (step === "select-spot") {
    return (
      <div className="flex flex-col h-full">
        <div className="flex items-center gap-1 px-4 py-3 border-b border-border bg-surface">
          <button
            type="button"
            onClick={() => setStep("select-park")}
            className="flex items-center gap-1 text-sm font-semibold text-primary"
          >
            <ChevronLeft size={18} />
            Parques
          </button>
          <span className="ml-2 text-sm font-semibold text-text truncate">
            {selectedPark?.name}
          </span>
        </div>

        <div className="flex flex-col gap-4 p-4 overflow-y-auto flex-1">
          {error && (
            <div className="rounded-xl border border-danger-border bg-danger-light px-4 py-3 text-sm font-semibold text-danger">
              {error}
            </div>
          )}

          <button
            type="button"
            onClick={() => void handleSubscribe(null)}
            disabled={submitting || loadingSpots}
            className="rounded-2xl border border-primary bg-primary-subtle px-4 py-4 text-left transition hover:bg-primary-light disabled:opacity-60"
          >
            <p className="font-semibold text-primary">Lugar automático</p>
            <p className="mt-0.5 text-xs text-text-muted">
              O sistema atribui o próximo lugar disponível.
            </p>
          </button>

          {loadingSpots ? (
            <div className="flex items-center gap-3 py-4 text-sm text-text-subtle">
              <div className="h-4 w-4 animate-spin rounded-full border-2 border-gray-200 border-t-primary" />
              A carregar lugares...
            </div>
          ) : availableSpots.length === 0 ? (
            <p className="rounded-xl bg-gray-50 p-4 text-sm text-text-muted">
              Sem lugares específicos disponíveis para subscrição.
            </p>
          ) : (
            <>
              <p className="text-xs font-semibold text-text-muted uppercase tracking-wide">
                Ou escolha um lugar específico
              </p>
              <div className="grid grid-cols-2 gap-2">
                {availableSpots.map((spot) => (
                  <button
                    key={spot.id}
                    type="button"
                    onClick={() =>
                      setSelectedSpotId((prev) => (prev === spot.id ? null : spot.id))
                    }
                    className={`rounded-xl border p-3 text-left transition ${
                      selectedSpotId === spot.id
                        ? "border-primary bg-primary-light"
                        : "border-border bg-white hover:border-primary"
                    }`}
                  >
                    <p className="font-semibold text-text text-sm">
                      Lugar {spot.name}
                    </p>
                    <p className="text-xs text-text-muted">{formatSpotType(spot.type)}</p>
                  </button>
                ))}
              </div>

              {selectedSpotId && (
                <button
                  type="button"
                  onClick={() => void handleSubscribe(selectedSpotId)}
                  disabled={submitting}
                  className="btn-primary flex items-center justify-center gap-2"
                >
                  <CheckCircle2 size={18} />
                  {submitting ? "A confirmar..." : "Confirmar lugar selecionado"}
                </button>
              )}
            </>
          )}
        </div>
      </div>
    );
  }

  // ── Subscriptions list ───────────────────────────────────────────────────────
  return (
    <div className="flex flex-col gap-4 p-4">
      <div className="flex items-center justify-between">
        <h1 className="text-xl font-bold text-primary">Subscrições</h1>
        <button
          type="button"
          onClick={() => void openSubscribeFlow()}
          className="flex items-center gap-1.5 rounded-xl bg-primary px-3.5 py-2 text-sm font-semibold text-white"
        >
          <Plus size={16} />
          Nova
        </button>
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

      {loading ? (
        <div className="flex items-center gap-3 py-10 text-sm text-text-subtle">
          <div className="h-5 w-5 animate-spin rounded-full border-2 border-gray-200 border-t-primary" />
          A carregar...
        </div>
      ) : subscriptions.length === 0 ? (
        <div className="flex flex-col items-center gap-4 py-12 text-center">
          <ParkingCircle size={40} className="text-text-subtle" />
          <div>
            <p className="font-semibold text-text">Sem subscrições ativas</p>
            <p className="mt-1 text-sm text-text-muted">
              Subscreva um lugar para garantir o seu estacionamento.
            </p>
          </div>
          <button
            type="button"
            onClick={() => void openSubscribeFlow()}
            className="btn-sm"
          >
            Subscrever agora
          </button>
        </div>
      ) : (
        <div className="flex flex-col gap-3">
          {subscriptions.map((sub) => (
            <article
              key={sub.id}
              className="rounded-2xl border border-border bg-white p-4 flex flex-col gap-2"
            >
              <div className="flex items-start justify-between gap-3">
                <div>
                  {sub.parkName && (
                    <p className="flex items-center gap-1.5 text-sm font-semibold text-text">
                      <MapPin size={14} className="text-primary shrink-0" />
                      {sub.parkName}
                    </p>
                  )}
                  <p className="flex items-center gap-1.5 text-xs text-text-muted mt-1">
                    <ParkingCircle size={13} className="shrink-0" />
                    Lugar {sub.spot.name} · {formatSpotType(sub.spot.type)}
                  </p>
                  <p className="flex items-center gap-1.5 text-xs text-text-subtle mt-1">
                    <CalendarDays size={13} className="shrink-0" />
                    Desde {formatDate(sub.startDate)}
                  </p>
                </div>
                <button
                  type="button"
                  onClick={() => void handleCancel(sub.id)}
                  disabled={cancellingId === sub.id}
                  className="shrink-0 flex items-center gap-1.5 rounded-xl border border-danger-border px-3 py-2 text-xs font-semibold text-danger hover:bg-danger-light disabled:opacity-50"
                >
                  <Trash2 size={14} />
                  {cancellingId === sub.id ? "..." : "Cancelar"}
                </button>
              </div>
            </article>
          ))}
        </div>
      )}
    </div>
  );
}
