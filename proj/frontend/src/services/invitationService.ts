import api from "./api.ts";
import { handleApiError } from "./errorHandler.ts";
import { type SpotType } from "./analyticsService.ts";

export type CreateInviteDTO = {
  email: string;
}

export type InviteStatus = "PENDING" | "ACCEPTED" | "EXPIRED" | "CANCELLED";

export type Visibility= "PUBLIC" | "PRIVATE";

export type SendInviteDTO = {
  id: number;
  status: InviteStatus;
  creationDate: string;
  expireDate: string;
  manager_email: string;
};

export type ValidateTokenDTO = {
  valid: boolean;
};

export type CreateParkingSpotDTO = {
  name: string;
  type: SpotType;
  bookable: boolean;
};

export type CreateSectionDTO = {
  name: string;
  spots: CreateParkingSpotDTO[];
};

export type CreateFloorDTO = {
  name: string;
  sections: CreateSectionDTO[];
};

export type CreateParkDTO = {
  name: string;
  address: string;
  openTime: string; // ex: "08:00:00"
  closureTime: string; // ex: "22:00:00"
  subscriptionValue: number;
  visibility: Visibility;
  floors: CreateFloorDTO[];
};

export type CreateUserDTO = {
  name: string;
  email: string;
  password: string;
};

export type AcceptInviteDTO = {
  manager: CreateUserDTO;
  park: CreateParkDTO;
};


export async function createInvite(
  inviteData: CreateInviteDTO
): Promise<string> {
  try {
    const response = await api.post(
      "/admin/invite",
      inviteData,
      {
        withCredentials: true,
      }
    );

    return response.data;
  } catch (error) {
    handleApiError(
      error,
      "Erro ao criar e enviar convite."
    );
  }
}


export async function getInvites(): Promise<SendInviteDTO[]> {
  try {
    const response = await api.get<SendInviteDTO[]>(
      "/admin/invite",
      {
        withCredentials: true,
      }
    );

    return response.data;
  } catch (error) {
    handleApiError(
      error,
      "Erro ao obter lista de convites."
    );
  }
}


export async function cancelInvite(
  id: number,
): Promise<void> {
  try {
    await api.patch(
      `/admin/invite/${id}/cancel`,
      {},
      {
        withCredentials: true,
      }
    );
  } catch (error) {
    handleApiError(
      error,
      "Erro ao atualizar estado do convite."
    );
  }
}


export async function validateInviteToken(
  token: string
): Promise<ValidateTokenDTO> {
  try {
    const response = await api.get<ValidateTokenDTO>(
      `/invite/token/${token}/validate`,
      {
        withCredentials: true,
      }
    );

    return response.data;
  } catch (error) {
    handleApiError(
      error,
      "Erro ao validar token do convite."
    );
  }
}


export async function acceptInvite(
  token: string,
  acceptInviteData: AcceptInviteDTO
): Promise<string> {
  try {
    const response = await api.post<string>(
      `/invite/token/${token}/accept`,
      acceptInviteData,
      {
        withCredentials: true,
      }
    );

    return response.data;
  } catch (error) {
    handleApiError(
      error,
      "Erro ao aceitar convite."
    );
  }
}