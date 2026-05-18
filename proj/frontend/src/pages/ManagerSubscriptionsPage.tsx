import { useEffect, useMemo, useState } from "react";
import {
  CalendarDays,
  CreditCard,
  Euro,
  ParkingCircle,
  Settings,
  Trash2,
} from "lucide-react";
import {
  cancelManagerParkSubscriptions,
  cancelSubscription,
  getManagerParkInfo,
  getManagerSubscriptions,
  updateManagerParkSubscriptionPrice,
} from "../services/subscriptionService";
import type {
  ParkFullInfoDTO,
  SubscriptionResponseDTO,
  SubscriptionSpotDTO,
} from "../types/subscription";

function formatCurrency(value?: number | null) {
  if (value === null || value === undefined) return "Sem preço";

  return new Intl.NumberFormat("pt-PT", {
    style: "currency",
    currency: "EUR",
  }).format(value);
}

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

function countExclusiveSpots(park: ParkFullInfoDTO | null) {
  if (!park) return 0;

  return park.floors.reduce(
    (floorTotal, floor) =>
      floorTotal +
      floor.sections.reduce(
        (sectionTotal, section) =>
          sectionTotal + (section.spotsPerTypeAndBookable.BOOKABLE ?? 0),
        0
      ),
    0
  );
}

export default function ManagerSubscriptionsPage() {
  const [park, setPark] = useState<ParkFullInfoDTO | null>(null);
  const [subscriptions, setSubscriptions] = useState<SubscriptionResponseDTO[]>(
    []
  );
  const [priceDraft, setPriceDraft] = useState("");
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);

  const exclusiveSpotsCount = useMemo(() => countExclusiveSpots(park), [park]);
  const hasSubscriptionSetup =
    Boolean(park?.subscriptionValue !== null && park?.subscriptionValue !== undefined) ||
    subscriptions.length > 0 ||
    exclusiveSpotsCount > 0;

  async function loadData() {
    try {
      setLoading(true);
      setError(null);

      const [parkInfo, activeSubscriptions] = await Promise.all([
        getManagerParkInfo(),
        getManagerSubscriptions(),
      ]);

      setPark(parkInfo);
      setSubscriptions(activeSubscriptions);
      setPriceDraft(
        parkInfo.subscriptionValue === null
          ? ""
          : String(parkInfo.subscriptionValue)
      );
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

  async function handleUpdatePrice() {
    if (!park) return;

    const price = Number(priceDraft);

    if (Number.isNaN(price) || price < 0) {
      setError("Indique um preço válido para a subscrição.");
      return;
    }

    try {
      setSubmitting(true);
      setError(null);
      setSuccess(null);

      let oldValue = park.subscriptionValue;

      await updateManagerParkSubscriptionPrice({
        name: park.name,
        address: park.address,
        openTime: park.openTime,
        closureTime: park.closureTime,
        subscriptionValue: price,
      });

      // Don't show message if the price is the same
      if (oldValue !== price) {
        setSuccess("Preço de subscrição atualizado.");
        await loadData();
      }

    } catch (updateError) {
      setError(
        updateError instanceof Error
          ? updateError.message
          : "Não foi possível atualizar o preço."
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

  async function handleCancelParkSubscriptions() {
    if (!park) return;

    const confirmed = window.confirm(
      "Tem a certeza que quer cancelar todas as subscrições deste parque?"
    );

    if (!confirmed) return;

    try {
      setSubmitting(true);
      setError(null);
      setSuccess(null);

      await cancelManagerParkSubscriptions();

      setSuccess("Subscrições do parque canceladas com sucesso.");
      await loadData();
    } catch (cancelError) {
      setError(
        cancelError instanceof Error
          ? cancelError.message
          : "Não foi possível cancelar as subscrições do parque."
      );
    } finally {
      setSubmitting(false);
    }
  }

  return (
      <div className="mx-auto flex w-full max-w-7xl flex-col gap-6">
        <div>
          <h1 className="text-2xl font-bold text-primary">
            Subscrições do Parque
          </h1>
          <p className="text-sm text-text-muted">
            Consulte e cancele subscrições ativas do seu parque.
          </p>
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
          <>
            <section className="grid gap-4 md:grid-cols-3">
              <div className="card">
                <div className="flex items-center justify-between">
                  <div>
                    <p className="text-sm font-semibold text-text-muted">
                      Preço mensal
                    </p>
                    <p className="mt-2 text-3xl font-semibold text-primary">
                      {formatCurrency(park?.subscriptionValue)}
                    </p>
                  </div>
                  <Euro className="text-primary" size={28} />
                </div>
              </div>

              <div className="card">
                <div className="flex items-center justify-between">
                  <div>
                    <p className="text-sm font-semibold text-text-muted">
                      Subscrições ativas
                    </p>
                    <p className="mt-2 text-3xl font-semibold text-primary">
                      {subscriptions.length}
                    </p>
                  </div>
                  <CreditCard className="text-primary" size={28} />
                </div>
              </div>

              <div className="card">
                <div className="flex items-center justify-between">
                  <div>
                    <p className="text-sm font-semibold text-text-muted">
                      Lugares reserváveis
                    </p>
                    <p className="mt-2 text-3xl font-semibold text-primary">
                      {exclusiveSpotsCount}
                    </p>
                  </div>
                  <ParkingCircle className="text-primary" size={28} />
                </div>
              </div>
            </section>

            <section className="grid gap-6 lg:grid-cols-[0.8fr_1.2fr]">
              <div className="card">
                <div className="mb-5 flex items-center gap-3">
                  <Settings className="text-primary" size={22} />
                  <h2 className="text-lg font-semibold text-primary">
                    Configuração de subscrições
                  </h2>
                </div>

                {park?.subscriptionValue === null && (
                  <p className="mb-4 rounded-xl bg-amber-50 p-4 text-sm font-semibold text-amber-700">
                    Este parque ainda não tem preço de subscrição mensal.
                  </p>
                )}

                {exclusiveSpotsCount === 0 && (
                  <p className="mb-4 rounded-xl bg-gray-50 p-4 text-sm text-text-muted">
                    Não existem lugares reserváveis configurados. Configure-os na gestão de infraestrutura.
                  </p>
                )}

                <label className="block">
                  <span className="mb-2 block text-sm font-semibold text-text">
                    Preço mensal
                  </span>
                  <input
                    type="number"
                    min={0}
                    value={priceDraft}
                    onChange={(event) => setPriceDraft(event.target.value)}
                    className="h-11 w-full rounded-xl border border-border px-3 text-sm outline-none focus:border-primary"
                    placeholder="Ex: 30"
                  />
                </label>

                <button
                  type="button"
                  onClick={handleUpdatePrice}
                  disabled={submitting || !park}
                  className="btn-primary mt-4"
                >
                  Guardar preço
                </button>

                <div className="mt-5 border-t border-border pt-5">
                  <p className="text-sm font-semibold text-text">
                    Subscrições do parque
                  </p>
                  <p className="mt-1 text-sm text-text-muted">
                    Cancela as subscrições ativas e deixa de permitir novas subscrições neste parque.
                  </p>
                  <button
                    type="button"
                    onClick={handleCancelParkSubscriptions}
                    disabled={submitting || !park || !hasSubscriptionSetup}
                    className="mt-3 inline-flex items-center justify-center gap-2 rounded-lg border border-danger-border px-3 py-2 text-sm font-semibold text-danger hover:bg-danger-light disabled:cursor-not-allowed disabled:opacity-60"
                  >
                    <Trash2 size={15} />
                    Cancelar subscrições do parque
                  </button>
                </div>
              </div>

              <div className="card">
                <h2 className="mb-5 text-lg font-semibold text-primary">
                  Subscrições ativas
                </h2>

                {subscriptions.length === 0 ? (
                  <p className="rounded-xl bg-gray-50 p-5 text-sm text-text-muted">
                    Ainda não existem subscrições ativas neste parque.
                  </p>
                ) : (
                  <div className="overflow-hidden rounded-xl border border-border">
                    <table className="w-full text-left text-sm">
                      <thead className="bg-gray-50 text-xs uppercase text-text-muted">
                        <tr>
                          <th className="px-4 py-3">Subscrição</th>
                          <th className="px-4 py-3">Lugar</th>
                          <th className="px-4 py-3">Início</th>
                          <th className="px-4 py-3 text-right">Ação</th>
                        </tr>
                      </thead>

                      <tbody className="divide-y divide-border">
                        {subscriptions.map((subscription) => (
                          <tr key={subscription.id}>
                            <td className="px-4 py-4 font-semibold text-text">
                              #{subscription.id}
                            </td>

                            <td className="px-4 py-4">
                              <span className="rounded-full bg-primary-light px-2 py-1 text-xs font-bold text-primary">
                                {subscription.spot.name} · {formatSpotType(subscription.spot.type)}
                              </span>
                            </td>

                            <td className="px-4 py-4 text-text-muted">
                              <span className="flex items-center gap-2">
                                <CalendarDays size={14} />
                                {formatDate(subscription.startDate)}
                              </span>
                            </td>

                            <td className="px-4 py-4 text-right">
                              <button
                                type="button"
                                onClick={() =>
                                  void handleCancel(subscription.id)
                                }
                                disabled={submitting}
                                className="inline-flex items-center gap-2 rounded-lg border border-danger-border px-3 py-2 font-semibold text-danger hover:bg-danger-light disabled:opacity-60"
                              >
                                <Trash2 size={14} />
                                Cancelar
                              </button>
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                )}
              </div>
            </section>
          </>
        )}
      </div>
  );
}
