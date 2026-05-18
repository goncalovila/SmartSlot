import { useEffect, useState, useCallback } from "react";
import {getParks} from "../services/OccupancyService.ts";
import type {OccupancySummaryDTO, } from "../types/occupancy.ts";
import { getAccessibleParks } from "../services/parkManagementService";
import { useParksLive } from "../hooks/useParksLive";

type SpotType = "ELECTRIC" | "REDUCED_MOBILITY" | "MOTO" | null;

interface ParkListProps {
  onSelectPark: (parkId: number) => void;
  selectedParkId?: number | null;
  includeAccessiblePrivateParks?: boolean;
}

const FILTER_TABS: { label: string; value: SpotType }[] = [
  { label: "Todos",         value: null },
  { label: "Elétricos",     value: "ELECTRIC" },
  { label: "Mobilidade R.", value: "REDUCED_MOBILITY" },
  { label: "Mota",          value: "MOTO" },
];

function availabilityPercent(dto: OccupancySummaryDTO): number {
  if (dto.activeCount === 0) return 0;
  return Math.round((dto.available / dto.activeCount) * 100);
}

function ProgressBar({ percent, selected }: { percent: number; selected: boolean }) {
  return (
    <div className="progress-track">
      <div
        className="h-full rounded-full transition-[width] duration-300"
        style={{
          width: `${percent}%`,
          backgroundColor: selected ? "rgba(255,255,255,0.8)" : "#15803d",
        }}
      />
    </div>
  );
}

function ParkCard({
  park,
  selected,
  onClick,
}: {
  park: OccupancySummaryDTO;
  selected: boolean;
  onClick: () => void;
}) {
  const pct = availabilityPercent(park);
  const isAvailable = park.available > 0;

  return (
    <button
      className={`park-card ${selected ? "park-card--selected" : ""}`}
      onClick={onClick}
      aria-pressed={selected}
    >
      {/* Header row */}
      <div className="flex justify-between items-start gap-2">
        <span className="text-[15px] font-semibold leading-snug">{park.name}</span>
        <span className={`park-badge ${
          selected
            ? "park-badge--selected"
            : isAvailable
            ? "park-badge--available"
            : "park-badge--full"
        }`}>
          {selected ? "SELECIONADO" : isAvailable ? "DISPONÍVEL" : "LOTADO"}
        </span>
      </div>

      {/* Address */}
      <p className="flex items-center gap-1 text-xs opacity-70 truncate">
        <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
          <path d="M12 2C8.13 2 5 5.13 5 9c0 5.25 7 13 7 13s7-7.75 7-13c0-3.87-3.13-7-7-7z" />
          <circle cx="12" cy="9" r="2.5" />
        </svg>
        {park.address}
      </p>

      {/* Stats row */}
      <div className="flex justify-between items-baseline text-[13px]">
        <span className="font-medium">{park.available}/{park.activeCount}</span>
      </div>

      <ProgressBar percent={pct} selected={selected} />
    </button>
  );
}

export default function ParkList({ onSelectPark, selectedParkId, includeAccessiblePrivateParks = false }: ParkListProps) {
  const [parks, setParks]               = useState<OccupancySummaryDTO[]>([]);
  const [activeFilter, setActiveFilter] = useState<SpotType>(null);
  const [loading, setLoading]           = useState(true);
  const [error, setError]               = useState<string | null>(null);

  const fetchParks = useCallback(async () => {
    try {
      const publicParks = await getParks(activeFilter);

      if (!includeAccessiblePrivateParks) {
        setParks(publicParks);
        setError(null);
        return;
      }

      const accessiblePrivateParks = await getAccessibleParks();

      const parksById = new Map<number, OccupancySummaryDTO>();

      publicParks.forEach((park) => {
        parksById.set(park.id, park);
      });

      accessiblePrivateParks.forEach((park) => {
        parksById.set(park.id, park);
      });

      setParks(Array.from(parksById.values()));
      setError(null);
    } catch {
      setError("Não foi possível carregar os estacionamentos.");
    } finally {
      setLoading(false);
    }
  }, [activeFilter, includeAccessiblePrivateParks]);

  useEffect(() => {
    setLoading(true);
    void fetchParks();
  }, [fetchParks]);
  
  const liveParks = useParksLive(parks);

  return (
    <div className="flex flex-col w-full h-full bg-white">

      {/* Search */}
      <div className="px-4 pt-4 pb-3">
        <label className="park-search">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" className="text-gray-400 shrink-0">
            <circle cx="11" cy="11" r="8" />
            <path d="m21 21-4.35-4.35" />
          </svg>
          <input
            type="search"
            placeholder="Pesquisar estacionamentos..."
            disabled
            title="Funcionalidade em breve"
          />
        </label>
      </div>

      {/* Filter pills */}
      <div
          className="flex justify-between px-4 py-3 border-b border-border-light"
          role="tablist"
          aria-label="Filtrar por tipo"
      >
        {FILTER_TABS.map((tab) => (
          <button
            key={tab.label}
            role="tab"
            aria-selected={activeFilter === tab.value}
            className={`filter-pill ${activeFilter === tab.value ? "filter-pill--active" : ""}`}
            onClick={() => setActiveFilter(tab.value)}
          >
            {tab.label}
          </button>
        ))}
      </div>

      {/* Cards */}
      <div
        className="flex flex-col flex-1 overflow-y-auto gap-2.5 p-3"
        role="list"
        aria-label="Estacionamentos"
      >
        {loading ? (
          <div className="flex flex-col items-center justify-center gap-3 py-10 text-sm text-gray-400">
            <div className="w-7 h-7 rounded-full border-2 border-gray-200 border-t-primary animate-spin" />
            A carregar estacionamentos…
          </div>
        ) : error ? (
          <p className="py-10 text-center status-error">{error}</p>
        ) : liveParks.length === 0 ? (
          <p className="py-10 text-center status-loading">Nenhum estacionamento encontrado.</p>
        ) : (
          liveParks.map((park) => (
            <ParkCard
              key={park.id}
              park={park}
              selected={park.id === selectedParkId}
              onClick={() => onSelectPark(park.id)}
            />
          ))
        )}
      </div>
    </div>
  );
}
