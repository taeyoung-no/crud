import axios from "axios";
import { apiClient } from "./client";
import type { components } from "./generated/schema";

type UploadUrlResponse = components["schemas"]["UploadUrlResponse"];

export const ALLOWED_IMAGE_TYPES = ["image/jpeg", "image/png", "image/webp"];

export async function uploadImage(file: File): Promise<string> {
  const response = await apiClient.post<UploadUrlResponse>("/images/upload-url", { contentType: file.type });
  const { key, uploadUrl } = response.data;
  await axios.put(uploadUrl, file, { headers: { "Content-Type": file.type } });
  return key;
}
