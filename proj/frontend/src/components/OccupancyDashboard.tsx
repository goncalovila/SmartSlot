import { CarFront, EvCharger, Accessibility, Bike, BadgeCheck } from "lucide-react";
import type { ReactNode } from "react";
import type { SpotTypeStats, OccupancyDashboardDTO } from "../types/occupancy.ts";

interface OccupancyDashboardProps {
    data: OccupancyDashboardDTO;
}

const SPOT_TYPES = [
    {
        key: "standard" as const,
        label: "STANDARD",
        color: "#15803d",
        bgColor: "#dcfce7",
        icon: <CarFront />,
    },
    {
        key: "electric" as const,
        label: "ELÉTRICOS",
        color: "#2563eb",
        bgColor: "#dbeafe",
        icon: <EvCharger />,
    },
    {
        key: "reducedMobility" as const,
        label: "MOBILIDADE REDUZIDA",
        color: "#60a5fa",
        bgColor: "#eff6ff",
        icon: <Accessibility />
    },
    {
        key: "moto" as const,
        label: "MOTA",
        color: "#f97316",
        bgColor: "#ffedd5",
        icon: <Bike />,
    },
] as const;

function SpotCard({ stats, label, color, bgColor, icon, showInactive = false }: {
    stats: SpotTypeStats;
    label: string;
    color: string;
    bgColor: string;
    icon: ReactNode;
    showInactive?: boolean;
}) {
    const availabilityPct = stats.activeCount > 0
        ? Math.round((stats.availableCount / stats.activeCount) * 100)
        : 0;

    return (
        <div className="flex flex-col gap-2 rounded-2xl border border-gray-200 shadow-sm p-3 sm:p-6 sm:gap-3 bg-white">
            {/* Icon + label row */}
            <div className="flex items-center justify-between">
                <div className="w-8 h-8 sm:w-10 sm:h-10 rounded-xl flex items-center justify-center shrink-0" style={{ backgroundColor: bgColor, color }}>
                    {icon}
                </div>
                <span className="text-[10px] sm:text-xs font-semibold tracking-wider" style={{ color }}>
                    {label}
                </span>
            </div>

            {/* Count */}
            <div className="flex items-baseline gap-1">
                <span className="text-2xl sm:text-4xl font-semibold" style={{ color }}>
                    {stats.availableCount}
                </span>
                <span className="text-sm sm:text-lg text-gray-400">/ {stats.activeCount}</span>
            </div>

            {/* Status */}
            {stats.activeCount === 0 ? (
                <span className="text-xs sm:text-sm font-medium" style={{ color: "#9ca3af" }}>
                    Indisponível
                </span>
            ) : (
                <span className="text-xs sm:text-sm font-medium" style={{ color: stats.available ? "#15803d" : "#dc2626" }}>
                    {stats.available ? "Disponível" : "Cheio"}
                </span>
            )}

            {/* Progress bar */}
            <div className="progress-track">
                <div
                    className="h-full rounded-full transition-[width] duration-500"
                    style={{ width: `${availabilityPct}%`, backgroundColor: color }}
                />
            </div>

            {/* Inactive count — only shown on manager's detailed view */}
            {showInactive && stats.inactiveCount > 0 && (
                <span className="text-xs text-gray-400">
                    {stats.inactiveCount} inativo{stats.inactiveCount !== 1 ? "s" : ""}
                </span>
            )}
        </div>
    );
}

export default function OccupancyDashboard({ data }: OccupancyDashboardProps) {
    const isManagerView = data.booked != null;

    // Clients don't see cards for types that have no active spots (park has none, or all inactive)
    const visibleTypes = isManagerView
        ? SPOT_TYPES
        : SPOT_TYPES.filter((type) => data[type.key].activeCount > 0);

    const totalCards = visibleTypes.length + (isManagerView ? 1 : 0);
    const gridColsClass: Record<number, string> = {
        1: "xl:grid-cols-1",
        2: "xl:grid-cols-2",
        3: "xl:grid-cols-3",
        4: "xl:grid-cols-4",
        5: "xl:grid-cols-5",
    };

    const totalActiveSpots =
        data.standard.activeCount +
        data.electric.activeCount +
        data.reducedMobility.activeCount +
        data.moto.activeCount +
        (data.booked ? data.booked.activeCount : 0);

    const isOverallAvailable =
        data.standard.available ||
        data.electric.available ||
        data.reducedMobility.available ||
        data.moto.available ||
        (data.booked ? data.booked.available : false);

    return (
        <div className="flex flex-col gap-4 p-4 sm:gap-6 sm:p-6">
            {/* ── Header ── */}
            <div className="flex items-start justify-between gap-2">
                <div className="flex flex-col gap-0.5 min-w-0">
                    <div className="flex items-center gap-2 flex-wrap">
                        <h1 className="text-lg sm:text-2xl font-bold text-primary truncate">{data.name}</h1>
                        <span className="flex items-center gap-1 border border-red-300 text-red-500 text-[10px] sm:text-xs font-semibold px-2 py-0.5 rounded-full shrink-0">
                            <span className="w-1 h-1 rounded-full bg-red-500 animate-pulse" />
                            LIVE
                        </span>
                    </div>
                    <p className="text-xs sm:text-sm text-text-muted truncate">
                        {data.address}
                        <span className="mx-1">•</span>
                        <span style={{ color: totalActiveSpots === 0 ? "#9ca3af" : isOverallAvailable ? "#15803d" : "#dc2626" }}>
                            {totalActiveSpots === 0 ? "Indisponível" : isOverallAvailable ? "Disponível" : "Cheio"}
                        </span>
                    </p>
                </div>

            </div>

            {/* ── Spot type cards ── */}
            {!isManagerView && visibleTypes.length === 0 ? (
                <p className="text-sm text-text-muted">Sem lugares disponíveis de momento.</p>
            ) : (
            <div className={`grid grid-cols-2 ${gridColsClass[Math.min(totalCards, 5)] ?? "xl:grid-cols-4"} gap-3 sm:gap-4`}>
                {visibleTypes.map((type) => (
                    <SpotCard
                        key={type.key}
                        stats={data[type.key]}
                        label={type.label}
                        color={type.color}
                        bgColor={type.bgColor}
                        icon={type.icon}
                        showInactive={isManagerView}
                    />
                ))}

                {/* Manager-only Booked Card */}
                {data.booked && (
                    <SpotCard
                        stats={data.booked}
                        label="EXCLUSIVOS"
                        color="#a855f7"
                        bgColor="#f3e8ff"
                        icon={<BadgeCheck />}
                    />
                )}
            </div>
            )}
        </div>
    );
}