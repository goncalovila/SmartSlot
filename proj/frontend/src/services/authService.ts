import api from "./api.ts";
import { handleApiError } from "./errorHandler.ts";

export type Role =
  | "CLIENT"
  | "MANAGER"
  | "ADMIN";

export type RegisterUserDTO = {
  name: string;
  email: string;
  password: string;
};

export type RegisterUserResponseDTO = {
  id: number;
  name: string;
  email: string;
  role: Role;
};

export type LoginRequestDTO = {
  email: string;
  password: string;
};

export type LoginResponseDTO = {
  id: number;
  email: string;
  role: Role;
};


export async function checkAuth() {
  try {
    const response = await api.get("/auth/me", {
        withCredentials: true,
    });

    return response.data;
  } catch (error) {
    handleApiError(error, "Erro ao verificar autenticação do utilizador.");
  }
}


export async function registerUser(
  userData: RegisterUserDTO
): Promise<RegisterUserResponseDTO> {
  try {
    const response = await api.post(
      "/auth/register",
      userData,
      {
        withCredentials: true,
      }
    );

    return response.data;
  } catch (error) {
    handleApiError(
      error,
      "Erro ao registar utilizador."
    );
  }
}


export async function loginUser(
  credentials: LoginRequestDTO
): Promise<LoginResponseDTO> {
  try {
    const response = await api.post(
      "/auth/login",
      credentials,
      {
        withCredentials: true,
      }
    );

    return response.data;
  } catch (error) {
    handleApiError(
      error,
      "Erro ao autenticar utilizador."
    );
  }
}


export async function logoutUser(): Promise<void> {
  try {
    await api.post(
      "/auth/logout",
      {},
      {
        withCredentials: true,
      }
    );
  } catch (error) {
    handleApiError(
      error,
      "Erro ao terminar sessão."
    );
  }
}