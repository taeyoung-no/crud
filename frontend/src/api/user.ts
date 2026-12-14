import { apiClient } from "./client";
import type { components } from "./generated/schema";

export type SignupRequest = components["schemas"]["SignupRequest"];
export type LoginRequest = components["schemas"]["LoginRequest"];
export type UserResponse = components["schemas"]["UserResponse"];

export async function signup(request: SignupRequest): Promise<UserResponse> {
  const response = await apiClient.post<UserResponse>("/users/signup", request);
  return response.data;
}

export async function login(request: LoginRequest): Promise<void> {
  await apiClient.post("/users/login", request);
}

export async function logout(): Promise<void> {
  await apiClient.post("/users/logout");
}

export async function getMe(): Promise<UserResponse> {
  const response = await apiClient.get<UserResponse>("/users/me");
  return response.data;
}
