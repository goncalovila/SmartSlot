  import {
    Accessibility,
    Bike,
    ChevronDown,
    ChevronUp,
    Trash2,
    Users,
    Zap,
  } from "lucide-react";
  import { useState } from "react";

  export type SpotType =
    | "STANDARD"
    | "ELECTRIC"
    | "REDUCED_MOBILITY"
    | "MOTO";

  export type SpotRange = {
    id: string;
    type: SpotType;
    start: number;
    end: number;
  };

  export type ReservableRange = {
    id: string;
    start: number;
    end: number;
  };

  export type ParkingSection = {
    id: string;
    name: string;
    startSpot: number;
    endSpot: number;
    spotRanges: SpotRange[];
    reservableRanges: ReservableRange[];
  };

  type ParkingSectionConfigProps = {
    section: ParkingSection;
    subscriptionValue: number;
    onChange: (section: ParkingSection) => void;
    onRemove: () => void;
  };

  const spotTypeLabels: Record<SpotType, string> = {
    STANDARD: "Normal",
    ELECTRIC: "Elétricos",
    REDUCED_MOBILITY: "Mob. Red.",
    MOTO: "Motas",
  };

  function rangesOverlap(
    aStart: number,
    aEnd: number,
    bStart: number,
    bEnd: number
  ) {
    return aStart <= bEnd && bStart <= aEnd;
  }

  export default function SectionConfig({
    section,
    subscriptionValue,
    onChange,
    onRemove,
  }: ParkingSectionConfigProps) {
    const [showSpecialSpots, setShowSpecialSpots] = useState(true);

    const updateSection = (data: Partial<ParkingSection>) => {
      onChange({
        ...section,
        ...data,
      });
    };

    const getFirstAvailableSpot = () => {
      for (let spot = section.startSpot; spot <= section.endSpot; spot++) {
        const isOccupied = section.spotRanges.some((range) =>
          rangesOverlap(spot, spot, range.start, range.end)
        );

        if (!isOccupied) {
          return spot;
        }
      }

      return null;
    };

    const clampSpotRange = (range: SpotRange): SpotRange => {
      let start = Math.max(section.startSpot, range.start);
      let end = Math.min(section.endSpot, range.end);

      if (start > end) {
        end = start;
      }

      const hasOverlap = section.spotRanges.some((otherRange) => {
        if (otherRange.id === range.id) return false;

        return rangesOverlap(start, end, otherRange.start, otherRange.end);
      });

      if (hasOverlap) {
        return range;
      }

      return {
        ...range,
        start,
        end,
      };
    };

    const addSpotRange = (type: SpotType) => {
      const firstAvailableSpot = getFirstAvailableSpot();

      if (firstAvailableSpot === null) {
        return;
      }

      updateSection({
        spotRanges: [
          ...section.spotRanges,
          {
            id: crypto.randomUUID(),
            type,
            start: firstAvailableSpot,
            end: firstAvailableSpot,
          },
        ],
      });
    };

    const addReservableRange = () => {
      updateSection({
        reservableRanges: [
          ...section.reservableRanges,
          {
            id: crypto.randomUUID(),
            start: section.startSpot,
            end: section.startSpot,
          },
        ],
      });
    };

    const updateSpotRange = (
      rangeId: string,
      data: Partial<SpotRange>
    ) => {
      updateSection({
        spotRanges: section.spotRanges.map((range) =>
          range.id === rangeId ? { ...range, ...data } : range
        ),
      });
    };

    const updateReservableRange = (
      rangeId: string,
      data: Partial<ReservableRange>
    ) => {
      updateSection({
        reservableRanges: section.reservableRanges.map((range) =>
          range.id === rangeId ? { ...range, ...data } : range
        ),
      });
    };

    const removeSpotRange = (rangeId: string) => {
      updateSection({
        spotRanges: section.spotRanges.filter((range) => range.id !== rangeId),
      });
    };

    const removeReservableRange = (rangeId: string) => {
      updateSection({
        reservableRanges: section.reservableRanges.filter(
          (range) => range.id !== rangeId
        ),
      });
    };

    const isInsideSectionLimits = (value: number) => {
      return value >= section.startSpot && value <= section.endSpot;
    };

    const getOccupiedSpotNumbers = () => {
      const occupied = new Set<number>();

      section.spotRanges.forEach((range) => {
        for (let spot = range.start; spot <= range.end; spot++) {
          occupied.add(spot);
        }
      });

      return occupied;
    };

    const totalSectionSpots =
      section.endSpot >= section.startSpot
        ? section.endSpot - section.startSpot + 1
        : 0;

    const occupiedSpecialSpots = getOccupiedSpotNumbers().size;

    const allSpotsHaveSpecialType =
      totalSectionSpots > 0 && occupiedSpecialSpots >= totalSectionSpots;

    return (
      <div className="rounded-2xl border border-slate-200 bg-gray-50 p-5">
        <div className="grid grid-cols-1 gap-4 md:grid-cols-[1fr_1fr_1fr_auto]">
          <div>
            <label className="mb-2 block font-semibold text-slate-600">
              Nome da Secção
            </label>

            <input
              type="text"
              value={section.name}
              onChange={(event) => updateSection({ name: event.target.value })}
              placeholder="A"
              className="h-12 w-full rounded-xl border border-slate-300 bg-white px-4 text-lg outline-none focus:border-emerald-600"
            />
          </div>

          <div>
            <label className="mb-2 block font-semibold text-slate-600">
              Lugar Inicial
            </label>

            <input
              type="number"
              min={0}
              step={1}
              value={section.startSpot}
              onChange={(event) => {
                const value = Number(event.target.value);

                if (value <= section.endSpot) {
                  updateSection({ startSpot: value });
                }
              }}
              className="h-12 w-full rounded-xl border border-slate-300 bg-white px-4 text-lg outline-none focus:border-emerald-600"
            />
          </div>

          <div>
            <label className="mb-2 block font-semibold text-slate-600">
              Lugar Final
            </label>

            <input
              type="number"
              min={section.startSpot}
              step={1}
              value={section.endSpot}
              onChange={(event) => {
                const value = Number(event.target.value);

                if (value >= section.startSpot) {
                  updateSection({ endSpot: value });
                }
              }}
              className="h-12 w-full rounded-xl border border-slate-300 bg-white px-4 text-lg outline-none focus:border-emerald-600"
            />
          </div>
          
          <button
            type="button"
            onClick={onRemove}
            className="mt-8 rounded-lg p-2 text-red-500 hover:bg-red-50"
          >
            <Trash2 className="h-5 w-5" />
          </button>
        </div>

        <button
          type="button"
          onClick={() => setShowSpecialSpots(!showSpecialSpots)}
          className="mt-4 flex h-12 w-full items-center justify-between rounded-xl border border-slate-300 bg-white px-5 font-semibold text-slate-700"
        >
          Definir lugares especiais nesta secção

          {showSpecialSpots ? (
            <ChevronUp className="h-5 w-5" />
          ) : (
            <ChevronDown className="h-5 w-5" />
          )}
        </button>

        {showSpecialSpots && (
          <div className="mt-4 rounded-2xl border border-slate-200 bg-white p-5">
            <div className="space-y-4">
              {section.spotRanges.map((range) => (
                <div
                  key={range.id}
                  className="grid grid-cols-1 items-center gap-3 md:grid-cols-[140px_40px_1fr_40px_1fr_auto]"
                >
                  <div className="flex items-center gap-2 font-semibold text-slate-600">
                    {range.type === "ELECTRIC" && <Zap className="h-4 w-4" />}
                    {range.type === "MOTO" && <Bike className="h-4 w-4" />}
                    {range.type === "REDUCED_MOBILITY" && (
                      <Accessibility className="h-4 w-4" />
                    )}

                    {spotTypeLabels[range.type]}
                  </div>

                  <span className="font-semibold text-slate-600">De</span>

                  <input
                    type="number"
                    min={section.startSpot}
                    max={section.endSpot}
                    step={1}
                    value={range.start}
                    onChange={(event) =>
                      updateSpotRange(range.id, {
                        start: Number(event.target.value),
                      })
                    }
                    onBlur={() => {
                      const currentRange = section.spotRanges.find(
                        (spotRange) => spotRange.id === range.id
                      );

                      if (currentRange) {
                        updateSpotRange(range.id, clampSpotRange(currentRange));
                      }
                    }}
                    className="h-10 rounded-lg border border-slate-300 px-3 outline-none focus:border-emerald-600"
                  />

                  <span className="font-semibold text-slate-600">Até</span>

                  <input
                    type="number"
                    min={section.startSpot}
                    max={section.endSpot}
                    step={1}
                    value={range.end}
                    onChange={(event) =>
                      updateSpotRange(range.id, {
                        end: Number(event.target.value),
                      })
                    }
                    onBlur={() => {
                      const currentRange = section.spotRanges.find(
                        (spotRange) => spotRange.id === range.id
                      );

                      if (currentRange) {
                        updateSpotRange(range.id, clampSpotRange(currentRange));
                      }
                    }}
                    className="h-10 rounded-lg border border-slate-300 px-3 outline-none focus:border-emerald-600"
                  />

                  <button
                    type="button"
                    onClick={() => removeSpotRange(range.id)}
                    className="rounded-lg p-2 text-red-500 hover:bg-red-50"
                  >
                    <Trash2 className="h-4 w-4" />
                  </button>
                </div>
              ))}

              {section.reservableRanges.map((range) => (
                <div
                  key={range.id}
                  className="grid grid-cols-1 items-center gap-3 md:grid-cols-[140px_40px_1fr_40px_1fr_auto]"
                >
                  <div className="flex items-center gap-2 font-semibold text-purple-600">
                    <Users className="h-4 w-4" />
                    Exclusivo
                  </div>

                  <span className="font-semibold text-slate-600">De</span>

                  <input
                    type="number"
                    min={section.startSpot}
                    max={section.endSpot}
                    step={1}
                    value={range.start}
                    onChange={(event) => {
                      const value = Number(event.target.value);

                      if (isInsideSectionLimits(value) && value <= range.end) {
                        updateReservableRange(range.id, {
                          start: value,
                        });
                      }
                    }}
                    className="h-10 rounded-lg border border-slate-300 px-3 outline-none focus:border-purple-600"
                  />

                  <span className="font-semibold text-slate-600">Até</span>

                  <input
                    type="number"
                    min={section.startSpot}
                    max={section.endSpot}
                    step={1}
                    value={range.end}
                    onChange={(event) => {
                      const value = Number(event.target.value);

                      if (isInsideSectionLimits(value) && value >= range.start) {
                        updateReservableRange(range.id, {
                          end: value,
                        });
                      }
                    }}
                    className="h-10 rounded-lg border border-slate-300 px-3 outline-none focus:border-purple-600"
                  />

                  <button
                    type="button"
                    onClick={() => removeReservableRange(range.id)}
                    className="rounded-lg p-2 text-red-500 hover:bg-red-50"
                  >
                    <Trash2 className="h-4 w-4" />
                  </button>
                </div>
              ))}
            </div>

            <div className="mt-5 grid grid-cols-1 gap-3 border-t pt-4 md:grid-cols-4">
              <button
                type="button"
                disabled={allSpotsHaveSpecialType}
                onClick={() => addSpotRange("ELECTRIC")}
                className="h-10 rounded-lg border border-dashed border-yellow-400 font-semibold text-yellow-500 hover:bg-yellow-50 disabled:opacity-50"
              >
                ⚡ Elétrico
              </button>

              <button
                type="button"
                disabled={allSpotsHaveSpecialType}
                onClick={() => addSpotRange("REDUCED_MOBILITY")}
                className="h-10 rounded-lg border border-dashed border-blue-500 font-semibold text-blue-600 hover:bg-blue-50 disabled:opacity-50"
              >
                ♿ Mob. Red.
              </button>

              <button
                type="button"
                disabled={allSpotsHaveSpecialType}
                onClick={() => addSpotRange("MOTO")}
                className="h-10 rounded-lg border border-dashed border-orange-400 font-semibold text-orange-500 hover:bg-orange-50 disabled:opacity-50"
              >
                🏍️ Mota
              </button>

              {subscriptionValue > 0 && (
                <button
                  type="button"
                  onClick={addReservableRange}
                  className="h-10 rounded-lg border border-dashed border-purple-500 font-semibold text-purple-600 hover:bg-purple-50"
                >
                  👥 Exclusivo
                </button>
              )}
            </div>
          </div>
        )}
      </div>
    );
  }