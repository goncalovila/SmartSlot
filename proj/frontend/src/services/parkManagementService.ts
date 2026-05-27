import api from "./api.ts";
import { handleApiError } from "./errorHandler.ts";
import type {
  ParkFullInfoDTO,
  SpotType,
  Visibility
} from "../types/subscription.ts";
import type { OccupancySummaryDTO } from "../types/occupancy.ts";
import type { AuthorizedClientDTO } from "../types/clientAuthorization.ts";
import type { ParkResponseDTO } from "./parkService.ts";

export type UpdateParkDTO = {
  name?: string;
  address?: string;
  openTime?: string;
  closureTime?: string;
  subscriptionValue?: number | null;
  visibility?: Visibility;
};

export type CreateFloorDTO = {
  name: string;
  sections: CreateSectionDTO[];
};

export type UpdateFloorDTO = {
  name: string;
};

export type CreateSectionDTO = {
  name: string;
  spots: CreateParkingSpotDTO[];
};

export type UpdateSectionDTO = {
  name: string;
};

export type CreateParkingSpotDTO = {
  name: string;
  type: SpotType;
  bookable: boolean;
};

export async function getManagerPark(): Promise<ParkFullInfoDTO> {
  try {
    const response = await api.get<ParkFullInfoDTO>("/gestor/park");

    return response.data;
  } catch (error) {
    handleApiError(error, "Erro ao obter informação do parque.");
  }
}

export async function updateManagerPark(data: UpdateParkDTO): Promise<ParkResponseDTO> {
  try {
    const response = await api.patch<ParkResponseDTO>("/gestor/park", data);

    return response.data;
  } catch (error) {
    handleApiError(error, "Erro ao atualizar informação do parque.");
  }
}

export async function addFloor(data: CreateFloorDTO): Promise<void> {
  try {
    await api.post("/gestor/parks/floors", data);
  } catch (error) {
    handleApiError(error, "Erro ao adicionar piso.");
  }
}

export async function updateFloor(
  floorId: number,
  data: UpdateFloorDTO
): Promise<void> {
  try {
    await api.patch(`/gestor/floors/${floorId}`, data);
  } catch (error) {
    handleApiError(error, "Erro ao atualizar piso.");
  }
}

export async function deleteFloor(floorId: number): Promise<void> {
  try {
    await api.delete(`/gestor/floors/${floorId}`);
  } catch (error) {
    handleApiError(error, "Erro ao remover piso.");
  }
}

export async function addSection(
  floorId: number,
  data: CreateSectionDTO
): Promise<void> {
  try {
    await api.post(`/gestor/floors/${floorId}/sections`, data);
  } catch (error) {
    handleApiError(error, "Erro ao adicionar secção.");
  }
}

export async function updateSection(
  sectionId: number,
  data: UpdateSectionDTO
): Promise<void> {
  try {
    await api.patch(`/gestor/sections/${sectionId}`, data);
  } catch (error) {
    handleApiError(error, "Erro ao atualizar secção.");
  }
}

export async function deleteSection(sectionId: number): Promise<void> {
  try {
    await api.delete(`/gestor/sections/${sectionId}`);
  } catch (error) {
    handleApiError(error, "Erro ao remover secção.");
  }
}

export async function addSpotsToSection(
  sectionId: number,
  spots: CreateParkingSpotDTO[]
): Promise<void> {
  try {
    await api.post(`/gestor/sections/${sectionId}/spots`, spots);
  } catch (error) {
    handleApiError(error, "Erro ao adicionar lugares.");
  }
}

export async function addAuthorizedClient(
  clientEmail: string
): Promise<void> {
  try {
    await api.post(
      `/gestor/parks/authorized-clients`,
      null,
      { params: { clientEmail }}
    );
  } catch (error) {
    handleApiError(error, "Erro ao adicionar cliente autorizado.");
  }
}

export async function removeAuthorizedClient(
  clientId: number
): Promise<void> {
  try {
    await api.delete(`/gestor/parks/authorized-clients/${clientId}`);
  } catch (error) {
    handleApiError(error, "Erro ao remover cliente autorizado.");
  }
}

export async function getAuthorizedClients(
): Promise<AuthorizedClientDTO[]> {
  try {
    const response = await api.get<AuthorizedClientDTO[]>(`/gestor/parks/authorized-clients`);
    return response.data;
  } catch (error) {
    handleApiError(error, "Erro ao carregar clientes autorizados.");
  }
}

export async function getAccessibleParks(type?: string | null): Promise<OccupancySummaryDTO[]> {
  try {
    const response = await api.get<OccupancySummaryDTO[]>(`/client/parks/access`, {
      params: type ? { type } : {},
    });
    return response.data;
  } catch (error) {
    handleApiError(error, "Erro ao carregar clientes autorizados.");
  }
}


export async function removeMyAccess(parkId: number): Promise<void> {
  try {
    await api.delete(`/client/parks/${parkId}/access`);
  } catch (error) {
    handleApiError(error, "Erro ao remover o seu acesso ao parque.");
  }
}
