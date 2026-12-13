import { apiClient } from "./client";
import type { components } from "./generated/schema";

export type CommentResponse = components["schemas"]["CommentResponse"];

export async function getComments(postId: number): Promise<CommentResponse[]> {
  const response = await apiClient.get<CommentResponse[]>(`/posts/${postId}/comments`);
  return response.data;
}
