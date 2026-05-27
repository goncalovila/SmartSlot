import api from "./api.ts";
import { handleApiError } from "./errorHandler.ts";

export type SpotType =
  | "STANDARD"
  | "ELECTRIC"
  | "REDUCED_MOBILITY"
  | "MOTO"

type DateParam = string | Date;

type OccupancyHistoryParams = {
  type?: SpotType;
  startDate: string;
  endDate?: string;
  live: boolean;
};

export async function getOccupancyHistory(
  type: SpotType | null,
  startDate: DateParam,
  endDate?: DateParam,
  live = false
) {
  if (!startDate) {
    throw new Error("O parâmetro startDate é obrigatório.");
  }

  if (!(startDate instanceof Date) && typeof startDate !== "string") {
    throw new Error("startDate deve ser uma string ou Date.");
  }

  if (endDate && !(endDate instanceof Date) && typeof endDate !== "string") {
    throw new Error("endDate deve ser uma string ou Date.");
  }

  if (typeof live !== "boolean") {
    throw new Error("live deve ser boolean: true ou false.");
  }

  const formatDate = (date: DateParam): string => {
    if (date instanceof Date) {
      return date.toISOString().split("T")[0];
    }

    return date;
  };

  const params: OccupancyHistoryParams = {
    startDate: formatDate(startDate),
    live,
  };

  if (type) {
    params.type = type;
  }

  if (endDate) {
    params.endDate = formatDate(endDate);
  }

  try {
    const response = await api.get("/gestor/parks/occupancy-history", {
      params,
    });

    return response.data;
  } catch (error) {
    handleApiError(error, "Erro ao obter histórico de ocupação.");
  }
}

export async function getLiveOccupancyHistory(
  parkId: number
) {
  try {
    const response = await api.get(
      `/parks/${parkId}/occupancy-history/live`);

    return response.data;
  } catch (error) {
    handleApiError(error, "Erro ao obter histórico live de ocupação.");
  }
}

export async function getCurrentOccupancy(
  parkId: number
) {
  try {
    const response = await api.get(`/parks/${parkId}/occupancy/current`);

    return response.data;
  } catch (error) {
    handleApiError(error, "Erro ao obter ocupação atual.");
  }
}


export async function getDetailedDashboardSummary() {
  try {
    const response = await api.get("/gestor/parks/history-dashboard/summary");

    return response.data;
  } catch (error) {
    handleApiError(error, "Erro ao obter resumo do dashboard.");
  }
}


export async function getPeakTimes() {
  try {
    const response = await api.get("/gestor/parks/peak-times");

    return response.data;
  } catch (error) {
    handleApiError(error, "Erro ao obter horários de pico.");
  }
}


export async function getMaxOccupancy() {
  try {
    const response = await api.get("/gestor/parks/occupancy/max");

    return response.data;
  } catch (error) {
    handleApiError(error, "Erro ao obter dados de ocupação máxima.");
  }
}


export async function getMaxOccupancyRecords(type: SpotType | null = null) {
  if (type !== null && typeof type !== "string") {
    throw new Error("type deve ser uma string ou null.");
  }

  const params: { type?: SpotType } = {};
  if (type) {
    params.type = type;
  }

  try {
    const response = await api.get("/gestor/parks/occupancy/max/records", {
      params,
    });

    return response.data;
  } catch (error) {
    handleApiError(
      error,
      "Erro ao obter registos de ocupação máxima."
    );
  }
}

export async function getAvailableSpots() {
  try {
    const response = await api.get("/gestor/parks/available/spots/type");

    return response.data;
  } catch (error) {
    handleApiError(error, "Erro ao obter tipos de lugares do parque");
  }
}

