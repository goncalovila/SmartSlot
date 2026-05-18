import api from "./api.ts";
import { handleApiError } from "./errorHandler.ts";

export type ParkResponseDTO= {
  id: number;
  name: string;
  address: string;
  openTime: string;
  closureTime: string;
  manager_email: string;
  subscriptionValue: number;
}

export async function getParks(): Promise<ParkResponseDTO[]> {
  try {
    const response = await api.get<ParkResponseDTO[]>(
      "/admin/parks",
      {
        withCredentials: true,
      }
    );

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
    await api.delete(
      `/admin/park/${parkId}/remove`,
      {
        withCredentials: true,
      }
    );
  } catch (error) {
    handleApiError(
      error,
      "Erro ao remover o parque."
    );
  }
}