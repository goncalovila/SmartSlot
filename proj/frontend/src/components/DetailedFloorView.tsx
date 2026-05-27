import { useState, useEffect, useRef } from "react";
import { ChevronDown, X, Save, Loader2 } from "lucide-react";
import {
    getManagerFloors,
    getManagerFloorSpots,
    updateSpotType,
    updateSpotState,
    updateSpotBookable
} from "../services/OccupancyService";
import type { FloorDTO, FloorSpotDTO, SpotType, SpotState, OccupancyDashboardDTO } from "../types/occupancy";

interface DetailedFloorViewProps {
    onSpotUpdated?: () => void;
    liveData?: OccupancyDashboardDTO | null;
}

export default function DetailedFloorView({ onSpotUpdated, liveData }: DetailedFloorViewProps){
    const [floors, setFloors] = useState<FloorDTO[]>([]);
    const [selectedFloorId, setSelectedFloorId] = useState<number | null>(null);
    const [spots, setSpots] = useState<FloorSpotDTO[]>([]);
    const [loadingFloors, setLoadingFloors] = useState(true);
    const [loadingSpots, setLoadingSpots] = useState(false);
    const [floorsError, setFloorsError] = useState<string | null>(null);
    const [spotsError, setSpotsError] = useState<string | null>(null);

    // Custom dropdown state
    const [isDropdownOpen, setIsDropdownOpen] = useState(false);
    const dropdownRef = useRef<HTMLDivElement>(null);

    // Edit Panel State
    const [selectedSpot, setSelectedSpot] = useState<FloorSpotDTO | null>(null);
    const [isUpdating, setIsUpdating] = useState(false);

    // Form State (tracks unsaved changes)
    const [editType, setEditType] = useState<SpotType | null>(null);
    const [editState, setEditState] = useState<SpotState | null>(null);
    const [editBookable, setEditBookable] = useState<boolean | null>(null);
    const bookableWasAutoSet = useRef(false);

    // Close dropdown when clicking outside
    useEffect(() => {
        function handleClickOutside(event: MouseEvent) {
            if (dropdownRef.current && !dropdownRef.current.contains(event.target as Node)) {
                setIsDropdownOpen(false);
            }
        }
        document.addEventListener("mousedown", handleClickOutside);
        return () => document.removeEventListener("mousedown", handleClickOutside);
    }, []);

    useEffect(() => {
        getManagerFloors()
            .then((data) => {
                setFloors(data);
                if (data.length > 0) setSelectedFloorId(data[0].floorId);
            })
            .catch(() => {
                setFloors([]);
                setSelectedFloorId(null);
                setFloorsError("Não foi possível carregar os pisos.");
            })
            .finally(() => setLoadingFloors(false));
    }, []);

    const fetchSpots = (floorId: number) => {
        setLoadingSpots(true);
        setSpotsError(null);
        getManagerFloorSpots(floorId)
            .then(setSpots)
            .catch(() => {
                setSpots([]);
                setSpotsError("Não foi possível carregar os lugares deste piso.");
            })
            .finally(() => setLoadingSpots(false));
    };

    useEffect(() => {
        if (selectedFloorId) fetchSpots(selectedFloorId);
    }, [selectedFloorId]);

    useEffect(() => {
        if (!liveData || !selectedFloorId) return;
        getManagerFloorSpots(selectedFloorId).then(newSpots => {
            setSpots(newSpots);
            setSelectedSpot(prev => prev ? (newSpots.find(s => s.id === prev.id) ?? null) : null);
        }).catch(() => {});
    }, [liveData]);

    const handleSpotClick = (spot: FloorSpotDTO) => {
        setSelectedSpot(spot);
        setEditType(spot.type);
        setEditState(spot.state);
        setEditBookable(spot.bookable);
        bookableWasAutoSet.current = false;
    };

    const closePanel = () => {
        setSelectedSpot(null);
        setEditType(null);
        setEditState(null);
        setEditBookable(null);
        bookableWasAutoSet.current = false;
    };

    const handleSaveChanges = async () => {
        if (!selectedSpot || !selectedFloorId) return;
        setIsUpdating(true);
        setSpotsError(null);

        try {
            if (editBookable !== selectedSpot.bookable && editBookable === true) {
                await updateSpotBookable(selectedSpot.id, true);
            }
            if (editType !== selectedSpot.type) {
                await updateSpotType(selectedSpot.id, editType!);
            }
            if (editState !== selectedSpot.state) {
                await updateSpotState(selectedSpot.id, editState!);
            }
            if (editBookable !== selectedSpot.bookable && editBookable === false) {
                await updateSpotBookable(selectedSpot.id, false);
            }

            fetchSpots(selectedFloorId);

            if (onSpotUpdated) {
                onSpotUpdated();
            }

            closePanel();
        } catch (error) {
            console.error("Failed to update spot", error);
            setSpotsError("Falha ao guardar as alterações. Verifique as regras de negócio.");
        } finally {
            setIsUpdating(false);
        }
    };

    if (loadingFloors) {
        return <div className="card w-full p-6 text-sm text-text-subtle">A carregar pisos...</div>;
    }
    if (floorsError) {
        return <div className="card w-full p-6 text-sm text-danger">{floorsError}</div>;
    }

    const selectedFloor = floors.find(f => f.floorId === selectedFloorId);

    return (
        <div className="card w-full flex flex-col gap-6 transition-all duration-300">
            <div className="flex items-center justify-between">
                {/* Custom Dropdown */}
                <div className="relative" ref={dropdownRef}>
                    <button
                        type="button"
                        onClick={() => setIsDropdownOpen(!isDropdownOpen)}
                        className="flex items-center gap-2 text-2xl font-bold text-primary hover:text-primary-hover transition-colors outline-none"
                    >
                        {selectedFloor?.floorName || "Selecione o Piso"}
                        <ChevronDown
                            size={24}
                            className={`transition-transform duration-200 ${isDropdownOpen ? "rotate-180" : ""}`}
                        />
                    </button>

                    {isDropdownOpen && (
                        <div className="absolute top-full left-0 mt-2 w-48 bg-surface border border-border rounded-xl shadow-lg z-10 py-2 overflow-hidden animate-in fade-in slide-in-from-top-2 duration-200">
                            {floors.map((f) => {
                                const isSelected = f.floorId === selectedFloorId;
                                return (
                                    <button
                                        key={f.floorId}
                                        type="button"
                                        onClick={() => {
                                            setSelectedFloorId(f.floorId);
                                            setIsDropdownOpen(false);
                                            closePanel();
                                        }}
                                        className={`w-full text-left px-4 py-2.5 text-sm font-semibold transition-colors hover:bg-gray-50
                                            ${isSelected ? "text-primary bg-primary-subtle hover:bg-primary-subtle" : "text-text"}`}
                                    >
                                        {f.floorName}
                                    </button>
                                );
                            })}
                        </div>
                    )}
                </div>

                <div className="items-center gap-4 text-sm font-medium text-text-muted hidden sm:flex">
                    <span className="flex items-center gap-1.5"><span className="w-3.5 h-3.5 rounded-sm bg-standard" /> Standard</span>
                    <span className="flex items-center gap-1.5"><span className="w-3.5 h-3.5 rounded-sm bg-electric" /> Elétricos</span>
                    <span className="flex items-center gap-1.5"><span className="w-3.5 h-3.5 rounded-sm bg-reduced" /> Mobilidade R.</span>
                    <span className="flex items-center gap-1.5"><span className="w-3.5 h-3.5 rounded-sm bg-moto" /> Mota</span>
                    <span className="flex items-center gap-1.5"><span className="w-3.5 h-3.5 rounded-sm bg-booked" /> Exclusivos</span>
                    <span className="flex items-center gap-1.5"><span className="w-3.5 h-3.5 rounded-sm bg-gray-300" /> Inativos</span>
                </div>
            </div>

            {loadingSpots ? (
                <div className="py-12 text-center text-text-subtle">A carregar lugares...</div>
            ) : spotsError ? (
                <div className="py-12 text-center text-danger">{spotsError}</div>
            ) : (
                <div className="grid grid-cols-2 sm:grid-cols-4 md:grid-cols-6 lg:grid-cols-9 gap-3">
                    {spots.map((spot) => {
                        const isBooked = spot.state === "BOOKED";
                        const isInactive = spot.state === "INACTIVE";
                        const isOccupied = spot.occupied;
                        const fill = isBooked || isOccupied || isInactive;
                        const isSelected = selectedSpot?.id === spot.id;

                        let bgClass = "bg-surface hover:bg-gray-50";
                        let textClass = "text-text-muted";
                        let detailClass = "text-transparent";

                        if (fill) {
                            if (isInactive) {
                                bgClass = "bg-gray-300 hover:bg-gray-400";
                                textClass = "text-gray-700";
                                detailClass = "text-gray-600";
                            } else {
                                textClass = "text-white";
                                detailClass = "text-white/90";

                                // Added hover:opacity-90 for a universal interactive feel
                                if (isBooked) bgClass = "bg-booked hover:opacity-90";
                                else if (spot.type === "STANDARD") bgClass = "bg-standard hover:opacity-90";
                                else if (spot.type === "ELECTRIC") bgClass = "bg-electric hover:opacity-90";
                                else if (spot.type === "REDUCED_MOBILITY") bgClass = "bg-reduced hover:opacity-90";
                                else if (spot.type === "MOTO") bgClass = "bg-moto hover:opacity-90";
                            }
                        }

                        let borderClass = isSelected
                            ? "ring-2 ring-primary ring-offset-2 border-transparent"
                            : (fill ? "border-transparent" : "border border-border");

                        return (
                            <button
                                key={spot.id}
                                type="button"
                                onClick={() => handleSpotClick(spot)}
                                className={`flex flex-col items-center justify-center h-24 rounded-xl shadow-sm transition-all cursor-pointer focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-primary focus-visible:ring-offset-2 ${bgClass} ${borderClass}`}
                            >
                                <span className={`text-base font-bold ${textClass}`}>
                                    {spot.name}
                                </span>
                                <span className={`text-[11px] mt-1 font-medium tracking-wide ${detailClass}`}>
                                    {isInactive ? "Inativo" : (spot.licensePlate || "\u00A0")}
                                </span>
                            </button>
                        );
                    })}
                </div>
            )}

            {/* Edit Panel (Inline Bottom) */}
            {selectedSpot && (
                <div className="mt-2 pt-6 border-t border-border animate-in fade-in slide-in-from-bottom-4 duration-200">
                    <div className="flex items-center justify-between mb-5">
                        <h3 className="text-lg font-bold text-text">Configurar Lugar {selectedSpot.name}</h3>
                        <button type="button" onClick={closePanel} className="text-text-muted hover:text-text transition-colors outline-none">
                            <X size={20} />
                        </button>
                    </div>

                    <div className="flex flex-wrap items-end gap-5 bg-gray-50 p-5 rounded-xl border border-border">
                        {/* Type Selection */}
                        <div className="flex-1 min-w-[200px] space-y-2">
                            <label className="text-sm font-semibold text-text-muted block">Tipo de Lugar</label>
                            <select
                                value={editType || ""}
                                onChange={(e) => setEditType(e.target.value as SpotType)}
                                className="w-full border border-border rounded-lg p-2.5 text-sm bg-white outline-none focus:border-primary transition-colors"
                            >
                                <option value="STANDARD">Standard</option>
                                <option value="ELECTRIC">Elétrico</option>
                                <option value="REDUCED_MOBILITY">Mobilidade Reduzida</option>
                                <option value="MOTO">Mota</option>
                            </select>
                        </div>

                        {/* State Selection */}
                        <div className="flex-1 min-w-[200px] space-y-2">
                            <label className="text-sm font-semibold text-text-muted block">Estado Operacional</label>
                            <select
                                value={editState || ""}
                                onChange={(e) => {
                                    const newState = e.target.value as SpotState;
                                    setEditState(newState);
                                    if (newState === "BOOKED" && !editBookable) {
                                        setEditBookable(true);
                                        bookableWasAutoSet.current = true;
                                    } else if (newState !== "BOOKED") {
                                        if (bookableWasAutoSet.current) {
                                            setEditBookable(selectedSpot!.bookable);
                                        }
                                        bookableWasAutoSet.current = false;
                                    }
                                }}
                                className="w-full border border-border rounded-lg p-2.5 text-sm bg-white outline-none focus:border-primary transition-colors"
                            >
                                <option value="ACTIVE">Ativo</option>
                                <option value="INACTIVE">Inativo (Manutenção)</option>
                                <option value="BOOKED">Reservado (Exclusivo)</option>
                            </select>
                        </div>

                        {/* Bookable Toggle */}
                        <div className="flex-1 min-w-[200px] flex items-center justify-between bg-white border border-border p-2.5 rounded-lg h-[42px]">
                            <span className="text-sm font-semibold text-text">Permitir Reservas</span>
                            <button
                                type="button"
                                disabled={editState === "BOOKED"}
                                onClick={() => setEditBookable(!editBookable)}
                                className={`w-11 h-6 rounded-full transition-colors relative flex items-center outline-none shrink-0
                                    ${editBookable ? (editState === "BOOKED" ? "bg-primary/50" : "bg-primary") : "bg-gray-300"}
                                    ${editState === "BOOKED" ? "cursor-not-allowed opacity-70" : "cursor-pointer"}`}
                            >
                                <span className={`w-4 h-4 bg-white rounded-full absolute transition-transform 
                                    ${editBookable ? "translate-x-6" : "translate-x-1"}`}
                                />
                            </button>
                        </div>

                        {/* Occupancy Status (Read-only) */}
                        <div className="min-w-[150px] flex items-center justify-center bg-white border border-border p-2.5 rounded-lg h-[42px]">
                            {selectedSpot.state === "INACTIVE" ? (
                                <span className="text-sm font-bold text-gray-600">Inativo</span>
                            ) : selectedSpot.occupied ? (
                                <span className="text-sm font-bold text-danger">Ocupado ({selectedSpot.licensePlate})</span>
                            ) : (
                                <span className="text-sm font-bold text-primary">Livre</span>
                            )}
                        </div>

                        {/* Actions */}
                        <div className="w-full lg:w-auto mt-2 lg:mt-0">
                            <button
                                type="button"
                                onClick={handleSaveChanges}
                                disabled={isUpdating}
                                className="w-full lg:w-auto btn-primary py-2.5 px-6 rounded-lg flex items-center justify-center gap-2 h-[42px]"
                            >
                                {isUpdating ? (
                                    <Loader2 size={18} className="animate-spin" />
                                ) : (
                                    <Save size={18} />
                                )}
                                <span className="text-sm">Guardar</span>
                            </button>
                        </div>
                    </div>
                </div>
            )}
        </div>
    );
}