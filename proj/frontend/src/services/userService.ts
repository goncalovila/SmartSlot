import api from "./api.ts";
import { handleApiError } from "./errorHandler.ts";

export type Role = "ADMIN" | "MANAGER" | "CLIENT";

export type UserResponseDTO= {
  id: number;
  name: string;
  email: string;
  role: Role;
}

export type UpdateUserDTO= {
  name?: string;
  email?: string;
}

export type UpdateUserPasswordDTO= {
  oldPassword: string;
  newPassword: string;
}

export type CreateVehicleDTO= {
  licensePlate: string;
}

export type VehicleResponseDTO= {
  id: number;
  licensePlate: string;
}

export async function getUserProfile(): Promise<UserResponseDTO> {
  try {
    const response = await api.get<UserResponseDTO>("/user/profile");

    return response.data;
  } catch (error) {
    handleApiError(error, "Erro ao obter perfil do utilizador.");
  }
}


export async function updateUserProfile(
  userData: UpdateUserDTO
): Promise<UserResponseDTO> {
  try {
    const response = await api.patch<UserResponseDTO>(
      "/user",
      userData
    );

    return response.data;
  } catch (error) {
    handleApiError(error, "Erro ao atualizar perfil do utilizador.");
  }
}


export async function deleteUser(): Promise<void> {
  try {
    await api.delete("/user");
  } catch (error) {
    handleApiError(error, "Erro ao eliminar utilizador.");
  }
}


export async function updateUserPassword(
  passwordData: UpdateUserPasswordDTO
): Promise<void> {
  try {
    await api.patch("/user/change-password", passwordData);
  } catch (error) {
    handleApiError(error, "Erro ao atualizar a password do utilizador.");
  }
}


export async function addVehicle(
  vehicleData: CreateVehicleDTO
): Promise<VehicleResponseDTO> {
  try {
    const response = await api.post<VehicleResponseDTO>(
      "/client/add-vehicle",
      vehicleData
    );

    return response.data;
  } catch (error) {
    handleApiError(error, "Erro ao adicionar veículo.");
  }
}


export async function deleteVehicle(vehicleId: number): Promise<void> {
  try {
    await api.delete(`/client/vehicle/${vehicleId}/remove`);
  } catch (error) {
    handleApiError(error, "Erro ao remover veículo.");
  }
}


export async function getVehicles(): Promise<VehicleResponseDTO[]> {
  try {
    const response = await api.get<VehicleResponseDTO[]>("/client/vehicles");

    return response.data;
  } catch (error) {
    handleApiError(error, "Erro ao obter veículos do cliente.");
  }
}