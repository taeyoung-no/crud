import { zodResolver } from "@hookform/resolvers/zod";
import { useEffect, useState } from "react";
import { useForm } from "react-hook-form";
import { Link, Navigate, useNavigate, useParams } from "react-router-dom";
import { errorMessage } from "../api/client";
import { getPost, updatePost, type PostResponse } from "../api/post";
import { createPostSchema, type CreatePostFormData } from "../schemas/post";
import { useAuthStore } from "../store/authStore";

function EditPostPage() {
  const { id = "" } = useParams();
  const navigate = useNavigate();
  const user = useAuthStore((state) => state.user);
  const isLoading = useAuthStore((state) => state.isLoading);
  const [post, setPost] = useState<PostResponse>();
  const [error, setError] = useState<string>();
  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<CreatePostFormData>({
    resolver: zodResolver(createPostSchema),
    values: post && { title: post.title, content: post.content },
  });

  useEffect(() => {
    getPost(id)
      .then(setPost)
      .catch((e) => setError(errorMessage(e, "글을 불러오지 못했습니다")));
  }, [id]);

  const onSubmit = async (values: CreatePostFormData) => {
    try {
      await updatePost(Number(id), values);
      navigate(`/posts/${id}`);
    } catch (e) {
      alert(errorMessage(e, "글 수정 실패"));
    }
  };

  if (isLoading) return null;
  if (!user) return <Navigate to="/login" replace />;

  if (error || !post || post.author.id !== user.id) {
    return (
      <main className="max-w-2xl mx-auto w-full flex-1 pb-10">
        <p className="text-center text-2xl">
          {error ?? (post ? "자기가 작성한 글만 수정할 수 있습니다" : "불러오는 중...")}
        </p>
      </main>
    );
  }

  return (
    <main className="max-w-2xl mx-auto w-full flex-1 pb-10">
      <h1 className="text-xl mb-4">글 수정</h1>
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
          <Link
            to={`/posts/${id}`}
            className="cursor-pointer px-3 py-2 text-xl text-blue-800 hover:text-black hover:underline"
          >
            취소
          </Link>
          <button
            type="submit"
            disabled={isSubmitting}
            className="cursor-pointer px-3 py-2 text-xl text-blue-800 hover:text-black hover:underline disabled:text-black disabled:cursor-default disabled:hover:no-underline"
          >
            {isSubmitting ? "수정하는 중..." : "수정"}
          </button>
        </div>
      </form>
    </main>
  );
}

export default EditPostPage;
