import { zodResolver } from "@hookform/resolvers/zod";
import { useForm } from "react-hook-form";
import { useNavigate } from "react-router-dom";
import { errorMessage } from "../api/client";
import { createComment, type CommentResponse } from "../api/comment";
import { createCommentSchema, type CreateCommentFormData } from "../schemas/comment";
import { useAuthStore } from "../store/authStore";

function CommentForm({ postId, onCreated }: { postId: number; onCreated: (comment: CommentResponse) => void }) {
  const navigate = useNavigate();
  const user = useAuthStore((state) => state.user);
  const {
    register,
    handleSubmit,
    reset,
    formState: { errors, isSubmitting },
  } = useForm<CreateCommentFormData>({ resolver: zodResolver(createCommentSchema) });

  const onSubmit = async (values: CreateCommentFormData) => {
    if (!user) {
      navigate("/login");
      return;
    }
    try {
      onCreated(await createComment(postId, values));
      reset();
    } catch (e) {
      alert(errorMessage(e, "댓글 작성 실패"));
    }
  };

  return (
    <form onSubmit={handleSubmit(onSubmit)} noValidate>
      <label htmlFor="comment-content" className="sr-only">
        댓글
      </label>
      <div className="flex items-center gap-2">
        <input
          id="comment-content"
          type="text"
          className="flex-1 min-w-0 px-4 py-3 border border-gray-300"
          {...register("content")}
        />
        <button
          type="submit"
          disabled={isSubmitting}
          className="shrink-0 cursor-pointer px-3 py-2 text-xl text-blue-800 hover:text-black hover:underline disabled:text-black disabled:cursor-default disabled:hover:no-underline"
        >
          {isSubmitting ? "등록하는 중..." : "등록"}
        </button>
      </div>
      <p className="min-h-6 text-red-500">{errors.content?.message}</p>
    </form>
  );
}

export default CommentForm;
