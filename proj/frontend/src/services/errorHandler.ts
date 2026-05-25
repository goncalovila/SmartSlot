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
        localStorage.removeItem("token");
        throw new Error(message || "Sessão expirada. Faça login novamente.");

      case 403:
        throw new Error(message || "Sem permissões para aceder a este recurso.");

      case 404:
        throw new Error(message || "Recurso não encontrado.");

      case 409:
        throw new Error(message || "Conflito entre recursos")

      case 500:
        throw new Error(message || "Erro interno do servidor.");

      default:
        throw new Error(message || defaultMessage);
    }
  }

  throw new Error(defaultMessage);
}