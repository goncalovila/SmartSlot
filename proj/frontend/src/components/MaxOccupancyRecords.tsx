import { useEffect, useState } from "react";
import { createPortal } from "react-dom";
import { X } from "lucide-react";
import { getMaxOccupancyRecords, type SpotType } from "../services/analyticsService";

type MaxOccupancyRecord         = { date: string; hour: string };
type MaxOccupancyRecordsResponse = { records: MaxOccupancyRecord[] };

type Props = {
  isOpen: boolean;
  type: SpotType | null;
  title: string;
  onClose: () => void;
};

export default function MaxOccupancyRecordsModal({ isOpen, type, title, onClose }: Props) {
  const [records, setRecords] = useState<MaxOccupancyRecord[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError]     = useState<string | null>(null);

  async function loadRecords() {
    try {
      setLoading(true);
      setError(null);
      const response = (await getMaxOccupancyRecords(type)) as MaxOccupancyRecordsResponse;
      setRecords(response.records ?? []);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Erro ao carregar registos de ocupação máxima.");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => { if (isOpen) loadRecords(); }, [isOpen, type]);

  if (!isOpen) return null;

  return createPortal(
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 px-4">
      <div className="w-full max-w-2xl rounded-2xl bg-white shadow-xl overflow-hidden">

        {/* Header */}
        <div className="flex items-start justify-between p-6 border-b border-gray-100">
          <div>
            <h2 className="text-xl font-semibold text-primary">
              Histórico de Ocupação Máxima — {title}
            </h2>
            <p className="status-loading mt-1">Datas e horários registados</p>
          </div>
          <button type="button" onClick={onClose} className="text-gray-400 hover:text-gray-600 transition">
            <X size={22} />
          </button>
        </div>

        {/* Body */}
        <div className="max-h-[520px] overflow-y-auto">
          {loading && <p className="p-6 status-loading">A carregar...</p>}
          {error   && <p className="p-6 status-error">{error}</p>}

          {!loading && !error && (
            <table className="w-full text-left">
              <thead className="bg-gray-50 text-xs uppercase text-gray-500">
                <tr>
                  <th className="px-6 py-4">#</th>
                  <th className="px-6 py-4">Data</th>
                  <th className="px-6 py-4">Hora</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-gray-100 text-sm text-gray-700">
                {records.length > 0 ? (
                  records.map((record, index) => (
                    <tr key={`${record.date}-${record.hour}-${index}`}>
                      <td className="px-6 py-4 text-gray-500">{index + 1}</td>
                      <td className="px-6 py-4 font-medium">{formatDate(record.date)}</td>
                      <td className="px-6 py-4 font-medium">{formatHour(record.hour)}</td>
                    </tr>
                  ))
                ) : (
                  <tr>
                    <td colSpan={3} className="px-6 py-8 text-center text-gray-400">
                      Sem registos para apresentar.
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          )}
        </div>
      </div>
    </div>,
    document.body
  );
}

function formatDate(date: string) {
  return new Date(date).toLocaleDateString("pt-PT", { day: "2-digit", month: "short", year: "numeric" });
}

function formatHour(hour: string) {
  return hour.slice(0, 5);
}
