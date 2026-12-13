import axios from "axios";

export const apiClient = axios.create({
  baseURL: "/api",
});

export function errorMessage(error: unknown, fallback: string): string {
  if (axios.isAxiosError(error) && error.response?.data?.detail) {
    return error.response.data.detail;
  }
  return fallback;
}
