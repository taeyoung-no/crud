import { apiClient } from "./client";
import type { components } from "./generated/schema";

export type PostResponse = components["schemas"]["PostResponse"];
export type CursorPosts = components["schemas"]["CursorResponsePostResponse"];

export async function getPosts(cursor?: number): Promise<CursorPosts> {
  const response = await apiClient.get<CursorPosts>("/posts", { params: { cursor } });
  return response.data;
}

export async function getPopularPosts(): Promise<PostResponse[]> {
  const response = await apiClient.get<PostResponse[]>("/posts/popular");
  return response.data;
}

export async function getPost(id: string): Promise<PostResponse> {
  const response = await apiClient.get<PostResponse>(`/posts/${id}`);
  return response.data;
}
