import api from "./api.ts";
import { handleApiError } from "./errorHandler.ts";
import type { Visibility } from "./invitationService.ts";

export type ParkResponseDTO= {
  id: number;
  name: string;
  address: string;
  openTime: string;
  closureTime: string;
  manager_email: string;
  subscriptionValue: number;
  visibility: Visibility;
}

export async function getParks(): Promise<ParkResponseDTO[]> {
  try {
    const response = await api.get<ParkResponseDTO[]>(
      "/admin/parks");

    return response.data;
  } catch (error) {
    handleApiError(
      error,
      "Erro ao obter lista de parques."
    );
  }
}

export async function deletePark(parkId: number): Promise<void> {
  try {
    await api.delete(`/admin/park/${parkId}/remove`);
  } catch (error) {
    handleApiError(
      error,
      "Erro ao remover o parque."
    );
  }
}