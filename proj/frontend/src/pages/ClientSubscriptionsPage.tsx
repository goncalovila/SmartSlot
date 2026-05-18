import { useEffect, useState } from "react";
import {
  CalendarDays,
  CreditCard,
  MapPin,
  ParkingCircle,
  Trash2,
} from "lucide-react";
import { getParks } from "../services/OccupancyService";
import {
  cancelSubscription,
  getAvailableSubscriptionSpots,
  getClientSubscriptions,
  subscribeToPark,
  subscribeToSpot,
} from "../services/subscriptionService";
import type { OccupancySummaryDTO } from "../types/occupancy";
import type { SubscriptionResponseDTO, SubscriptionSpotDTO } from "../types/subscription";

function formatDate(value: string) {
  const [year, month, day] = value.split("-").map(Number);
  const date = new Date(year, month - 1, day);

  return date.toLocaleDateString("pt-PT", {
    day: "2-digit",
    month: "short",
    year: "numeric",
  });
}

function formatSpotType(type: SubscriptionSpotDTO["type"]) {
  switch (type) {
    case "STANDARD":
      return "Normal";
    case "ELECTRIC":
      return "Elétrico";
    case "REDUCED_MOBILITY":
      return "Mobilidade reduzida";
    case "MOTO":
      return "Mota";
    default:
      return type;
  }
}

export default function ClientSubscriptionsPage() {
  const [parks, setParks] = useState<OccupancySummaryDTO[]>([]);
  const [subscriptions, setSubscriptions] = useState<SubscriptionResponseDTO[]>([]);
  const [subscriptionAvailability, setSubscriptionAvailability] = useState<Record<number, number>>({});
  const [selectedParkId, setSelectedParkId] = useState<number | null>(null);
  const [availableSpots, setAvailableSpots] = useState<SubscriptionSpotDTO[]>([]);
  const [selectedSpotId, setSelectedSpotId] = useState<number | null>(null);
  const [loading, setLoading] = useState(true);
  const [loadingSpots, setLoadingSpots] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);

  const selectedPark = selectedParkId
    ? parks.find((park) => park.id === selectedParkId) ?? null
    : null;

  async function loadData() {
    try {
      setLoading(true);
      setError(null);

      const [availableParks, activeSubscriptions] = await Promise.all([
        getParks(),
        getClientSubscriptions(),
      ]);

      const availabilityEntries = await Promise.all(
        availableParks.map(async (park) => {
          try {
            const spots = await getAvailableSubscriptionSpots(park.id);
            return [park.id, spots.length] as const;
          } catch {
            return [park.id, 0] as const;
          }
        })
      );

      setParks(availableParks);
      setSubscriptionAvailability(Object.fromEntries(availabilityEntries));
      setSubscriptions(activeSubscriptions);
    } catch (loadError) {
      setError(
        loadError instanceof Error
          ? loadError.message
          : "Não foi possível carregar subscrições."
      );
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    void loadData();
  }, []);

  async function loadAvailableSpots(parkId: number) {
    try {
      setError(null);
      setLoadingSpots(true);

      const spots = await getAvailableSubscriptionSpots(parkId);
      setAvailableSpots(spots);
    } catch (spotsError) {
      setAvailableSpots([]);
      setError(
        spotsError instanceof Error
          ? spotsError.message
          : "Não foi possível carregar os lugares disponíveis."
      );
    } finally {
      setLoadingSpots(false);
    }
  }

  async function handleSelectPark(parkId: number) {
    setSelectedParkId(parkId);
    setSelectedSpotId(null);
    setSuccess(null);
    await loadAvailableSpots(parkId);
  }

  async function handleSubscribeToPark() {
    if (!selectedParkId) {
      setError("Escolha primeiro um parque.");
      return;
    }

    try {
      setSubmitting(true);
      setError(null);
      setSuccess(null);

      await subscribeToPark(selectedParkId);

      setSelectedSpotId(null);
      setSuccess("Subscrição criada com sucesso.");
      await loadData();
      await loadAvailableSpots(selectedParkId);
    } catch (subscribeError) {
      setError(
        subscribeError instanceof Error
          ? subscribeError.message
          : "Não foi possível criar a subscrição."
      );
    } finally {
      setSubmitting(false);
    }
  }

  async function handleSubscribeToSpot() {
    if (!selectedSpotId) {
      setError("Escolha um lugar disponível.");
      return;
    }

    try {
      setSubmitting(true);
      setError(null);
      setSuccess(null);

      await subscribeToSpot(selectedSpotId);

      setSelectedSpotId(null);
      setSuccess("Subscrição criada com sucesso.");
      await loadData();
      if (selectedParkId) {
        await loadAvailableSpots(selectedParkId);
      }
    } catch (subscribeError) {
      setError(
        subscribeError instanceof Error
          ? subscribeError.message
          : "Não foi possível criar a subscrição."
      );
    } finally {
      setSubmitting(false);
    }
  }

  async function handleCancel(subId: number) {
    try {
      setSubmitting(true);
      setError(null);
      setSuccess(null);

      await cancelSubscription(subId);

      setSuccess("Subscrição cancelada com sucesso.");
      await loadData();
      if (selectedParkId) {
        await loadAvailableSpots(selectedParkId);
      }
    } catch (cancelError) {
      setError(
        cancelError instanceof Error
          ? cancelError.message
          : "Não foi possível cancelar a subscrição."
      );
    } finally {
      setSubmitting(false);
    }
  }

  return (
      <main className="mx-auto flex w-full max-w-7xl flex-1 flex-col gap-6 p-6">
        <div className="flex flex-wrap items-center justify-between gap-4">
          <div>
            <h1 className="text-2xl font-bold text-primary">Subscrições</h1>
            <p className="text-sm text-text-muted">
              Consulte as suas subscrições e subscreva um lugar exclusivo.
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

        {loading ? (
          <div className="card flex items-center gap-3 text-sm text-text-subtle">
            <div className="h-6 w-6 animate-spin rounded-full border-2 border-gray-200 border-t-primary" />
            A carregar subscrições...
          </div>
        ) : (
          <div className="grid gap-6 xl:grid-cols-[1fr_0.9fr]">
            <section className="card">
              <div className="mb-6 flex items-center gap-3">
                <div className="grid h-10 w-10 place-items-center rounded-xl bg-primary-light text-primary">
                  <CreditCard size={20} />
                </div>
                <div>
                  <h2 className="text-lg font-semibold text-primary">
                    Nova subscrição
                  </h2>
                  <p className="text-sm text-text-muted">
                    Escolha um parque e selecione um lugar disponível.
                  </p>
                </div>
              </div>

              <div>
                <h3 className="mb-3 text-sm font-semibold text-text">
                  Parques disponíveis
                </h3>

                <div className="grid gap-3 md:grid-cols-2">
                  {parks.map((park) => {
                    const availableForSubscription = subscriptionAvailability[park.id] ?? 0;

                    return (
                      <button
                        key={park.id}
                        type="button"
                        onClick={() => void handleSelectPark(park.id)}
                        className={`rounded-xl border bg-white p-4 text-left transition hover:border-primary ${
                          selectedParkId === park.id
                            ? "border-primary ring-2 ring-primary-light"
                            : "border-border"
                        }`}
                      >
                        <p className="font-semibold text-text">{park.name}</p>
                        <p className="mt-1 flex items-center gap-1 text-xs text-text-muted">
                          <MapPin size={13} />
                          {park.address}
                        </p>
                        <p className="mt-3 text-xs text-text-subtle">
                          {availableForSubscription} {availableForSubscription === 1 ? "lugar" : "lugares"} para subscrição
                        </p>
                      </button>
                    );
                  })}
                </div>
              </div>

              <div className="mt-6 rounded-xl border border-border bg-white p-4">
                {!selectedPark ? (
                  <p className="text-sm text-text-muted">
                    Selecione um parque para ver os lugares disponíveis.
                  </p>
                ) : (
                  <>
                    <div className="flex flex-wrap items-start justify-between gap-3">
                      <div>
                        <h3 className="text-sm font-semibold text-text">
                          Lugares em {selectedPark.name}
                        </h3>
                        <p className="mt-1 text-xs text-text-muted">
                          Pode escolher um lugar específico ou deixar a aplicação atribuir um.
                        </p>
                      </div>

                      <button
                        type="button"
                        onClick={() => void handleSubscribeToPark()}
                        disabled={submitting || loadingSpots || availableSpots.length === 0}
                        className="rounded-lg border border-primary px-3 py-2 text-sm font-semibold text-primary hover:bg-primary-light disabled:cursor-not-allowed disabled:opacity-60"
                      >
                        Subscrever parque
                      </button>
                    </div>

                    {loadingSpots ? (
                      <div className="mt-4 flex items-center gap-3 text-sm text-text-subtle">
                        <div className="h-5 w-5 animate-spin rounded-full border-2 border-gray-200 border-t-primary" />
                        A carregar lugares...
                      </div>
                    ) : availableSpots.length === 0 ? (
                      <p className="mt-4 rounded-xl bg-gray-50 p-4 text-sm text-text-muted">
                        Este parque não tem lugares disponíveis para subscrição.
                      </p>
                    ) : (
                      <>
                        <div className="mt-4 grid gap-2 sm:grid-cols-2">
                          {availableSpots.map((spot) => (
                            <button
                              key={spot.id}
                              type="button"
                              onClick={() => setSelectedSpotId(spot.id)}
                              className={`rounded-lg border p-3 text-left transition hover:border-primary ${
                                selectedSpotId === spot.id
                                  ? "border-primary bg-primary-light"
                                  : "border-border bg-white"
                              }`}
                            >
                              <span className="block font-semibold text-text">
                                Lugar {spot.name}
                              </span>
                              <span className="mt-1 block text-xs text-text-muted">
                                {formatSpotType(spot.type)}
                              </span>
                            </button>
                          ))}
                        </div>

                        <button
                          type="button"
                          onClick={() => void handleSubscribeToSpot()}
                          disabled={submitting || !selectedSpotId}
                          className="btn-primary mt-4"
                        >
                          {submitting ? "A confirmar..." : "Confirmar lugar selecionado"}
                        </button>
                      </>
                    )}
                  </>
                )}
              </div>
            </section>

            <section className="card">
              <h2 className="mb-5 text-lg font-semibold text-primary">
                As minhas subscrições
              </h2>

              {subscriptions.length === 0 ? (
                <p className="rounded-xl bg-gray-50 p-5 text-sm text-text-muted">
                  Ainda não tem subscrições ativas.
                </p>
              ) : (
                <div className="space-y-3">
                  {subscriptions.map((subscription) => (
                    <article
                      key={subscription.id}
                      className="rounded-xl border border-border bg-white p-4"
                    >
                      <div className="flex items-start justify-between gap-3">
                        <div>
                          <p className="font-semibold text-text">
                            Subscrição #{subscription.id}
                          </p>
                          {subscription.parkName && (
                            <p className="mt-1 flex items-center gap-2 text-xs text-text-muted">
                              <MapPin size={14} />
                              Parque {subscription.parkName}
                            </p>
                          )}
                          <p className="mt-1 flex items-center gap-2 text-xs text-text-muted">
                            <ParkingCircle size={14} />
                            Lugar {subscription.spot.name} · {formatSpotType(subscription.spot.type)}
                          </p>
                        </div>
                      </div>

                      <p className="mt-3 flex items-center gap-2 text-xs text-text-muted">
                        <CalendarDays size={14} />
                        Início: {formatDate(subscription.startDate)}
                      </p>

                      <button
                        type="button"
                        onClick={() => void handleCancel(subscription.id)}
                        disabled={submitting}
                        className="mt-4 flex items-center gap-2 rounded-lg border border-danger-border px-3 py-2 text-sm font-semibold text-danger hover:bg-danger-light disabled:opacity-60"
                      >
                        <Trash2 size={15} />
                        Cancelar
                      </button>
                    </article>
                  ))}
                </div>
              )}
            </section>
          </div>
        )}
      </main>
  );
}
