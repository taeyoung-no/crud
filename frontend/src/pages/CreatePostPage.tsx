import { zodResolver } from "@hookform/resolvers/zod";
import { useForm } from "react-hook-form";
import { Link, Navigate, useNavigate } from "react-router-dom";
import { errorMessage } from "../api/client";
import { createPost } from "../api/post";
import { createPostSchema, type CreatePostFormData } from "../schemas/post";
import { useAuthStore } from "../store/authStore";

function CreatePostPage() {
  const navigate = useNavigate();
  const user = useAuthStore((state) => state.user);
  const isLoading = useAuthStore((state) => state.isLoading);
  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<CreatePostFormData>({ resolver: zodResolver(createPostSchema) });

  const onSubmit = async (values: CreatePostFormData) => {
    try {
      const post = await createPost(values);
      navigate(`/posts/${post.id}`);
    } catch (e) {
      alert(errorMessage(e, "글 발행 실패"));
    }
  };

  if (isLoading) return null;
  if (!user) return <Navigate to="/login" replace />;

  return (
    <main className="max-w-2xl mx-auto w-full flex-1 pb-10">
      <h1 className="text-xl mb-4">글 발행</h1>
      <form onSubmit={handleSubmit(onSubmit)} noValidate>
        <div className="space-y-1 mb-6">
          <div>
            <label htmlFor="title">제목</label>
            <input id="title" type="text" className="w-full px-4 py-3 border border-gray-300" {...register("title")} />
            <p className="min-h-6 text-red-500">{errors.title?.message}</p>
          </div>
          <div>
            <label htmlFor="content">내용</label>
            <textarea
              id="content"
              rows={10}
              className="w-full px-4 py-3 border border-gray-300 resize-y"
              {...register("content")}
            />
            <p className="min-h-6 text-red-500">{errors.content?.message}</p>
          </div>
        </div>
        <div className="flex justify-end gap-2">
          <Link to="/" className="cursor-pointer px-3 py-2 text-xl text-blue-800 hover:text-black hover:underline">
            취소
          </Link>
          <button
            type="submit"
            disabled={isSubmitting}
            className="cursor-pointer px-3 py-2 text-xl text-blue-800 hover:text-black hover:underline disabled:text-black disabled:cursor-default disabled:hover:no-underline"
          >
            {isSubmitting ? "발행하는 중..." : "발행"}
          </button>
        </div>
      </form>
    </main>
  );
}

export default CreatePostPage;
