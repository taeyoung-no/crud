import { z } from "zod";

// TODO: 규모가 커지면 openapi-zod-client 등 사용해서 자동 생성되도록 할 것.
export const signupSchema = z
  .object({
    username: z.string().min(4, "짧아요").max(20, "길어요"),
    password: z.string().min(8, "짧아요").max(64, "길어요"),
    passwordConfirm: z.string().min(1, "비밀번호를 한 번 더 입력하세요"),
  })
  .refine((data) => data.password === data.passwordConfirm, {
    error: "비밀번호랑 다름",
    path: ["passwordConfirm"],
  });

export type SignupFormData = z.infer<typeof signupSchema>;
