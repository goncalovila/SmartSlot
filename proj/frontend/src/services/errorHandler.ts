import axios, { AxiosError } from "axios";

export function handleApiError(
  error: unknown,
  defaultMessage: string
): never {
  if (axios.isAxiosError(error)) {
    const axiosError = error as AxiosError<{ message?: string }>;

    const status = axiosError.response?.status;
    const message = axiosError.response?.data?.message;

    switch (status) {
      case 400:
        throw new Error(message || "Pedido inválido.");

      case 401:
        throw new Error("Utilizador não autenticado.");

      case 403:
        throw new Error("Sem permissões para aceder a este recurso.");

      case 404:
        throw new Error("Parque não encontrado.");

      case 500:
        throw new Error("Erro interno do servidor.");

      default:
        throw new Error(message || defaultMessage);
    }
  }

  throw new Error(defaultMessage);
}