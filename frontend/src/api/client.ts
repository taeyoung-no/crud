import axios, { type InternalAxiosRequestConfig } from "axios";

export const apiClient = axios.create({
  baseURL: "/api",
});

export function errorMessage(error: unknown, fallback: string): string {
  if (axios.isAxiosError(error) && error.response?.data?.detail) {
    return error.response.data.detail;
  }
  return fallback;
}

let refreshing: Promise<void> | null = null;

function refreshTokens(): Promise<void> {
  if (!refreshing) {
    refreshing = apiClient
      .post("/users/refresh")
      .then(() => undefined)
      .finally(() => {
        refreshing = null;
      });
  }
  return refreshing;
}

let onSessionExpired = () => {};

export function setOnSessionExpired(callback: () => void) {
  onSessionExpired = callback;
}

type RetryableRequest = InternalAxiosRequestConfig & { retried?: boolean };

apiClient.interceptors.response.use(
  (response) => response,
  async (error) => {
    const request: RetryableRequest | undefined = error.config;
    const isAuthRequest = request?.url === "/users/login" || request?.url === "/users/refresh";
    if (error.response?.status !== 401 || !request || request.retried || isAuthRequest) {
      throw error;
    }
    request.retried = true;
    try {
      await refreshTokens();
    } catch {
      onSessionExpired();
      throw error;
    }
    return apiClient(request);
  },
);
