import { apiClient } from "./client";
import type { components } from "./generated/schema";

export type CommentResponse = components["schemas"]["CommentResponse"];
export type CreateCommentRequest = components["schemas"]["CreateCommentRequest"];
export type UpdateCommentRequest = components["schemas"]["UpdateCommentRequest"];

export async function getComments(postId: number): Promise<CommentResponse[]> {
  const response = await apiClient.get<CommentResponse[]>(`/posts/${postId}/comments`);
  return response.data;
}

export async function createComment(postId: number, request: CreateCommentRequest): Promise<CommentResponse> {
  const response = await apiClient.post<CommentResponse>(`/posts/${postId}/comments`, request);
  return response.data;
}

export async function updateComment(
  postId: number,
  commentId: number,
  request: UpdateCommentRequest,
): Promise<CommentResponse> {
  const response = await apiClient.put<CommentResponse>(`/posts/${postId}/comments/${commentId}`, request);
  return response.data;
}

export async function deleteComment(postId: number, commentId: number): Promise<void> {
  await apiClient.delete(`/posts/${postId}/comments/${commentId}`);
}
