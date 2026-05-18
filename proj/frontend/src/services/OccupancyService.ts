import api from "./api";
import type {
    OccupancySummaryDTO,
    OccupancyDashboardDTO,
    FloorDTO,
    FloorSpotDTO,
    SpotType,
    SpotState
} from '../types/occupancy.ts';

export async function getParks(type?: string | null): Promise<OccupancySummaryDTO[]> {
    const res = await api.get("/parks/public", {
        params: type ? { type } : {},
    });

    return res.data;
}

export async function getParkOccupancyDashboard(parkId: number): Promise<OccupancyDashboardDTO> {
    const res = await api.get(`/parks/${parkId}/dashboard`);

    return res.data;
}

export async function getManagerParkOccupancyDashboard(): Promise<OccupancyDashboardDTO> {
    const res = await api.get(`/gestor/dashboard`, {
        withCredentials: true,
    });

    return res.data;
}

export async function getManagerFloors(): Promise<FloorDTO[]> {
    const res = await api.get(`/gestor/floors`, {
        withCredentials: true,
    });

    return res.data;
}

export async function getManagerFloorSpots(floorId: number): Promise<FloorSpotDTO[]> {
    const res = await api.get(`/gestor/floor/${floorId}`, {
        withCredentials: true,
    });

    return res.data;
}

// US 06
export async function updateSpotType(id: number, type: SpotType): Promise<void> {
    await api.patch(`/gestor/spot/${id}/type`, null, {
        params: { type },
        withCredentials: true,
    });
}

export async function updateSpotState(id: number, state: SpotState): Promise<void> {
    await api.patch(`/gestor/spot/${id}/state`, null, {
        params: { state },
        withCredentials: true,
    });
}

export async function updateSpotBookable(id: number, bookable: boolean): Promise<void> {
    await api.patch(`/gestor/spot/${id}/bookable`, null, {
        params: { bookable },
        withCredentials: true,
    });
}