import axios from "axios";

const apiBaseUrl = import.meta.env.VITE_API_URL?.trim();

if (import.meta.env.PROD && !apiBaseUrl) {
  throw new Error("VITE_API_URL precisa estar configurada para o build de produção.");
}

const api = axios.create({
  baseURL: apiBaseUrl || "http://localhost:8080/api",
  headers: {
    Accept: "application/json",
    "Content-Type": "application/json",
  },
  timeout: 15000,
});

export default api;
