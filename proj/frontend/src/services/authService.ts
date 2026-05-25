import api from "./api.ts";
import { handleApiError } from "./errorHandler.ts";
import { isValidJwt } from "../services/api.ts";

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
  token: string;
};


export async function checkAuth() {
  try {
    const token = localStorage.getItem("token");

    if (isValidJwt(token)) {
      const response = await api.get("/auth/me");
      // guardar utilizador, atualizar estado, etc.

    return response.data;
    } else {
      localStorage.removeItem("token");
      // não chamas /auth/me
      return null;
    }

  } catch (error) {
    localStorage.removeItem("token");
    handleApiError(error, "Erro ao verificar autenticação do utilizador.");
  }
}


export async function registerUser(
  userData: RegisterUserDTO
): Promise<RegisterUserResponseDTO> {
  try {
    const response = await api.post(
      "/auth/register",
      userData);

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
      credentials
    );

    const data: LoginResponseDTO = response.data;

    localStorage.setItem("token", data.token);

    return data;
  } catch (error) {
    handleApiError(
      error,
      "Erro ao autenticar utilizador."
    );
  }
}

export async function logoutUser(): Promise<void> {
  localStorage.removeItem("token");
}