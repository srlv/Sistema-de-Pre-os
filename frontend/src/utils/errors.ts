import axios from "axios";
import type { ApiError } from "../types/api";

export function getErrorMessage(error: unknown, fallback: string) {
  if (axios.isAxiosError<ApiError>(error)) {
    if (error.response?.data?.message) {
      return error.response.data.message;
    }
    if (!error.response) {
      return "Não foi possível conectar à API. Verifique a conexão e tente novamente.";
    }
  }
  return fallback;
}
