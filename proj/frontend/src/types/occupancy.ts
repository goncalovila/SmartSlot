export interface OccupancySummaryDTO {
    id: number;
    name: string;
    address: string;
    activeCount: number;
    occupiedCount: number;
    available: number;
}

export interface SpotTypeStats {
    activeCount: number;
    occupied: number;
    available: boolean;
    availableCount: number;
    inactiveCount: number;
}

export interface OccupancyDashboardDTO {
    id: number;
    name: string;
    address: string;
    standard: SpotTypeStats;
    electric: SpotTypeStats;
    reducedMobility: SpotTypeStats;
    moto: SpotTypeStats;
    booked?: SpotTypeStats | null;
}

export interface FloorDTO {
    floorName: string;
    floorId: number;
}

export type SpotState = "ACTIVE" | "BOOKED" | "INACTIVE";
export type SpotType = "STANDARD" | "ELECTRIC" | "MOTO" | "REDUCED_MOBILITY";

export interface FloorSpotDTO {
    id: number;
    name: string;
    licensePlate: string | null;
    occupied: boolean;
    bookable: boolean;
    state: SpotState;
    type: SpotType;
}