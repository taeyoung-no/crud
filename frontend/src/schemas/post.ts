import { z } from "zod";

export const createPostSchema = z.object({
  title: z.string().trim().min(1, "제목을 입력하세요").max(100, "길어요"),
  content: z.string().trim().min(1, "내용을 입력하세요"), // TODO: 백엔드에 길이 제한 추가하고 여기도 수정하기
});

export type CreatePostFormData = z.infer<typeof createPostSchema>;
