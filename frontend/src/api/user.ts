import { apiClient } from "./client";
import type { components } from "./generated/schema";

export type SignupRequest = components["schemas"]["SignupRequest"];
export type UserResponse = components["schemas"]["UserResponse"];

export async function signup(request: SignupRequest): Promise<UserResponse> {
  const response = await apiClient.post<UserResponse>("/users/signup", request);
  return response.data;
}
