import api from "./api.ts";
import { handleApiError } from "./errorHandler.ts";
import type {
  ParkFullInfoDTO,
  SubscriptionResponseDTO,
  SubscriptionSpotDTO,
  UpdateParkSubscriptionPriceDTO,
} from "../types/subscription";

export async function subscribeToSpot(
  spotId: number
): Promise<SubscriptionResponseDTO> {
  try {
    const response = await api.post<SubscriptionResponseDTO>(`/client/subscribe/spot/${spotId}`);

    return response.data;
  } catch (error) {
    handleApiError(error, "Erro ao criar subscrição.");
  }
}

export async function subscribeToPark(
  parkId: number
): Promise<SubscriptionResponseDTO> {
  try {
    const response = await api.post<SubscriptionResponseDTO>(`/client/subscribe/park/${parkId}` );

    return response.data;
  } catch (error) {
    handleApiError(error, "Erro ao criar subscrição.");
  }
}

export async function getAvailableSubscriptionSpots(
  parkId: number
): Promise<SubscriptionSpotDTO[]> {
  try {
    const response = await api.get<SubscriptionSpotDTO[]>(`/client/parks/${parkId}/subscription-spots`);

    return response.data;
  } catch (error) {
    handleApiError(error, "Erro ao obter lugares disponíveis.");
  }
}

export async function getClientSubscriptions(): Promise<SubscriptionResponseDTO[]> {
  try {
    const response = await api.get<SubscriptionResponseDTO[]>("/client/subscription");

    return response.data;
  } catch (error) {
    handleApiError(error, "Erro ao obter subscrições.");
  }
}

export async function getManagerSubscriptions(): Promise<SubscriptionResponseDTO[]> {
  try {
    const response = await api.get<SubscriptionResponseDTO[]>("/gestor/park/subscription");

    return response.data;
  } catch (error) {
    handleApiError(error, "Erro ao obter subscrições do parque.");
  }
}

export async function cancelSubscription(subId: number): Promise<void> {
  try {
    await api.delete(`/user/remove/subscription/${subId}`);
  } catch (error) {
    handleApiError(error, "Erro ao cancelar subscrição.");
  }
}

export async function cancelManagerParkSubscriptions(): Promise<void> {
  try {
    await api.delete("/gestor/park/subscriptions");
  } catch (error) {
    handleApiError(error, "Erro ao cancelar subscrições do parque.");
  }
}

export async function getManagerParkInfo(): Promise<ParkFullInfoDTO> {
  try {
    const response = await api.get<ParkFullInfoDTO>("/gestor/park");

    return response.data;
  } catch (error) {
    handleApiError(error, "Erro ao obter informação do parque.");
  }
}

export async function updateManagerParkSubscriptionPrice(
  data: UpdateParkSubscriptionPriceDTO
): Promise<void> {
  try {
    await api.patch("/gestor/park", data);
  } catch (error) {
    handleApiError(error, "Erro ao atualizar preço da subscrição.");
  }
}
