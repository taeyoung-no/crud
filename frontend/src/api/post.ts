import { apiClient } from "./client";
import type { components } from "./generated/schema";

export type PostResponse = components["schemas"]["PostResponse"];
export type CursorPosts = components["schemas"]["CursorResponsePostResponse"];
export type CreatePostRequest = components["schemas"]["CreatePostRequest"];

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

export async function createPost(request: CreatePostRequest): Promise<PostResponse> {
  const response = await apiClient.post<PostResponse>("/posts", request);
  return response.data;
}

export async function likePost(id: number): Promise<void> {
  await apiClient.post(`/posts/${id}/likes`);
}
