import { useEffect, useState } from "react";
import { getMaxOccupancy, type SpotType } from "../services/analyticsService";
import MaxOccupancyRecords from "./MaxOccupancyRecords";

type MaxOccupancyResponse = { maxOccupancy: Record<string, number> };

type MaxOccupancyItem = {
  key: SpotType | "TOTAL";
  label: string;
  colorClass: string;
};

const occupancyItems: MaxOccupancyItem[] = [
  { key: "TOTAL",            label: "Total",              colorClass: "text-gray-500"  },
  { key: "STANDARD",         label: "Standard",           colorClass: "text-standard"  },
  { key: "ELECTRIC",         label: "Elétricos",          colorClass: "text-electric"  },
  { key: "REDUCED_MOBILITY", label: "Mobilidade Reduzida", colorClass: "text-reduced"  },
  { key: "MOTO",             label: "Mota",               colorClass: "text-moto"      },
];

export default function MaxOccupancy() {
  const [maxOccupancy, setMaxOccupancy]           = useState<Record<string, number>>({});
  const [loading, setLoading]                     = useState(true);
  const [error, setError]                         = useState<string | null>(null);
  const [selectedRecordType, setSelectedRecordType] = useState<SpotType | null>(null);
  const [selectedRecordTitle, setSelectedRecordTitle] = useState("Total");
  const [isModalOpen, setIsModalOpen]             = useState(false);

  async function loadMaxOccupancy() {
    try {
      setLoading(true);
      setError(null);
      const response = (await getMaxOccupancy()) as MaxOccupancyResponse;
      setMaxOccupancy(response.maxOccupancy ?? {});
    } catch (err) {
      setError(err instanceof Error ? err.message : "Erro ao carregar ocupação máxima.");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => { loadMaxOccupancy(); }, []);

  return (
    <>
      <section className="card">
        <h2 className="section-title">Ocupação máxima</h2>

        {loading && <p className="status-loading">A carregar...</p>}
        {error   && <p className="status-error">{error}</p>}

        {!loading && !error && (
          <div className="flex flex-wrap justify-center gap-x-50 gap-y-8">
            {occupancyItems  
              .filter((item) => item.key === "TOTAL" || item.key in maxOccupancy)
              .map((item) => (
                <div key={item.key} className="flex flex-col items-center gap-3">
                  <span className={`text-sm font-medium ${item.colorClass}`}>{item.label}</span>
                  <span className={`text-3xl font-medium ${item.colorClass}`}>
                    {maxOccupancy[item.key] ?? 0}x
                  </span>
                  <button
                    type="button"
                    onClick={() => {
                      setSelectedRecordType(item.key === "TOTAL" ? null : item.key);
                      setSelectedRecordTitle(item.label);
                      setIsModalOpen(true);
                    }}
                    className="btn-sm"
                  >
                    Ver
                  </button>
                </div>
            ))}
          </div>
        )}
      </section>

      <MaxOccupancyRecords
        isOpen={isModalOpen}
        type={selectedRecordType}
        title={selectedRecordTitle}
        onClose={() => setIsModalOpen(false)}
      />
    </>
  );
}
