import { z } from "zod";

export const createCommentSchema = z.object({
  content: z.string().trim().min(1, "댓글을 입력하세요"), // TODO: 백엔드에 길이 제한 추가하고 여기도 수정하기
});

export type CreateCommentFormData = z.infer<typeof createCommentSchema>;
