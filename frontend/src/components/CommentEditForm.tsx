import { zodResolver } from "@hookform/resolvers/zod";
import { useForm } from "react-hook-form";
import { errorMessage } from "../api/client";
import { updateComment, type CommentResponse } from "../api/comment";
import { createCommentSchema, type CreateCommentFormData } from "../schemas/comment";

function CommentEditForm({
  postId,
  comment,
  onUpdated,
  onCancel,
}: {
  postId: number;
  comment: CommentResponse;
  onUpdated: (comment: CommentResponse) => void;
  onCancel: () => void;
}) {
  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<CreateCommentFormData>({
    resolver: zodResolver(createCommentSchema),
    defaultValues: { content: comment.content },
  });

  const onSubmit = async (values: CreateCommentFormData) => {
    try {
      onUpdated(await updateComment(postId, comment.id, values));
    } catch (e) {
      alert(errorMessage(e, "댓글 수정 실패"));
    }
  };

  return (
    <form onSubmit={handleSubmit(onSubmit)} noValidate className="mt-1">
      <label htmlFor={`comment-edit-${comment.id}`} className="sr-only">
        댓글 수정
      </label>
      <div className="flex items-center gap-2">
        <input
          id={`comment-edit-${comment.id}`}
          type="text"
          className="flex-1 min-w-0 px-4 py-3 border border-gray-300"
          {...register("content")}
        />
        <button
          type="button"
          onClick={onCancel}
          className="shrink-0 cursor-pointer px-3 py-2 text-blue-800 hover:text-black hover:underline"
        >
          취소
        </button>
        <button
          type="submit"
          disabled={isSubmitting}
          className="shrink-0 cursor-pointer px-3 py-2 text-blue-800 hover:text-black hover:underline disabled:text-black disabled:cursor-default disabled:hover:no-underline"
        >
          {isSubmitting ? "저장하는 중..." : "저장"}
        </button>
      </div>
      <p className="min-h-6 text-red-500">{errors.content?.message}</p>
    </form>
  );
}

export default CommentEditForm;
