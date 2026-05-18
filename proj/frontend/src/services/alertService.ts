import api from "./api.ts";
import { handleApiError } from "./errorHandler.ts";
import type { AlertDTO } from "../types/alert.ts";

export async function getManagerAlerts(): Promise<AlertDTO[]> {
  try {
    const response = await api.get<AlertDTO[]>("/gestor/parks/alerts", {
      withCredentials: true,
    });

    return response.data;
  } catch (error) {
    handleApiError(error, "Erro ao obter alertas.");
  }
}

export async function getManagerActiveAlerts(): Promise<AlertDTO[]> {
  try {
    const response = await api.get<AlertDTO[]>("/gestor/parks/alerts/active", {
      withCredentials: true,
    });

    return response.data;
  } catch (error) {
    handleApiError(error, "Erro ao obter alertas ativos.");
  }
}

export async function resolveManagerAlert(alertId: number): Promise<AlertDTO> {
  try {
    const response = await api.patch<AlertDTO>(
      `/gestor/alerts/${alertId}/resolve`,
      {},
      { withCredentials: true }
    );

    return response.data;
  } catch (error) {
    handleApiError(error, "Erro ao resolver alerta.");
  }
}
