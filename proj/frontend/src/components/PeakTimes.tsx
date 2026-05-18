import { useEffect, useState } from "react";
import { getPeakTimes } from "../services/analyticsService";

type PeakTimesResponse = { peakTimes: Record<string, string> };
type DayItem           = { key: string; label: string };

const days: DayItem[] = [
  { key: "SUNDAY",    label: "Domingo"       },
  { key: "MONDAY",    label: "Segunda-Feira" },
  { key: "TUESDAY",   label: "Terça-Feira"   },
  { key: "WEDNESDAY", label: "Quarta-Feira"  },
  { key: "THURSDAY",  label: "Quinta-Feira"  },
  { key: "FRIDAY",    label: "Sexta-Feira"   },
  { key: "SATURDAY",  label: "Sábado"        },
];

export default function PeakTimes() {
  const [peakTimes, setPeakTimes] = useState<Record<string, string>>({});
  const [loading, setLoading]     = useState(true);
  const [error, setError]         = useState<string | null>(null);

  async function loadPeakTimes() {
    try {
      setLoading(true);
      setError(null);
      const response = (await getPeakTimes()) as PeakTimesResponse;
      setPeakTimes(response.peakTimes ?? {});
    } catch (err) {
      setError(err instanceof Error ? err.message : "Erro ao carregar horários de pico.");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => { loadPeakTimes(); }, []);

  return (
    <section className="card">
      <h2 className="section-title">Horários de pico</h2>

      {loading && <p className="status-loading">A carregar...</p>}
      {error   && <p className="status-error">{error}</p>}

      {!loading && !error && (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-7 gap-6">
          {days.map((day) => (
            <div key={day.key} className="flex flex-col items-center gap-2">
              <span className="text-sm font-semibold text-gray-400">{day.label}</span>
              <span className="text-lg font-medium text-primary">
                {formatHour(peakTimes[day.key])}
              </span>
            </div>
          ))}
        </div>
      )}
    </section>
  );
}

function formatHour(hour?: string) {
  if (!hour) return "--:--";
  return hour.slice(0, 5);
}
