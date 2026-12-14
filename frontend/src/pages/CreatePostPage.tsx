import { zodResolver } from "@hookform/resolvers/zod";
import { useRef, useState, type ChangeEvent } from "react";
import { useForm } from "react-hook-form";
import { Link, Navigate, useNavigate } from "react-router-dom";
import { errorMessage } from "../api/client";
import { ALLOWED_IMAGE_TYPES, uploadImage } from "../api/image";
import { createPost } from "../api/post";
import { createPostSchema, type CreatePostFormData } from "../schemas/post";
import { useAuthStore } from "../store/authStore";

type UploadedImage = {
  key: string;
  name: string;
};

function CreatePostPage() {
  const navigate = useNavigate();
  const user = useAuthStore((state) => state.user);
  const isLoading = useAuthStore((state) => state.isLoading);
  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<CreatePostFormData>({ resolver: zodResolver(createPostSchema) });
  const [images, setImages] = useState<UploadedImage[]>([]);
  const [uploadingCount, setUploadingCount] = useState(0);
  const fileInputRef = useRef<HTMLInputElement>(null);

  const onSelectImages = async (event: ChangeEvent<HTMLInputElement>) => {
    const files = Array.from(event.target.files ?? []);
    event.target.value = "";
    for (const file of files) {
      if (!ALLOWED_IMAGE_TYPES.includes(file.type)) {
        alert(`${file.name}: jpeg, png, webp만 올릴 수 있어요`);
        continue;
      }
      setUploadingCount((count) => count + 1);
      try {
        const key = await uploadImage(file);
        setImages((prev) => [...prev, { key, name: file.name }]);
      } catch (e) {
        alert(errorMessage(e, `${file.name} 업로드 실패`));
      } finally {
        setUploadingCount((count) => count - 1);
      }
    }
  };

  const removeImage = (key: string) => {
    setImages((prev) => prev.filter((image) => image.key !== key));
  };

  const onSubmit = async (values: CreatePostFormData) => {
    try {
      const post = await createPost({ ...values, imageKeys: images.map((image) => image.key) });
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
            <div className="flex items-baseline justify-between gap-2">
              <label htmlFor="content">내용</label>
              <button
                type="button"
                onClick={() => fileInputRef.current?.click()}
                disabled={uploadingCount > 0}
                className="cursor-pointer text-blue-800 hover:text-black hover:underline disabled:text-black disabled:cursor-default disabled:hover:no-underline"
              >
                {uploadingCount > 0 ? "업로드 중..." : "이미지"}
              </button>
              <input
                ref={fileInputRef}
                type="file"
                accept={ALLOWED_IMAGE_TYPES.join(",")}
                multiple
                className="hidden"
                onChange={onSelectImages}
              />
            </div>
            <ul className="mt-2 space-y-1">
              {images.map((image) => (
                <li key={image.key} className="flex items-center justify-between gap-2">
                  <span className="truncate">{image.name}</span>
                  <button
                    type="button"
                    onClick={() => removeImage(image.key)}
                    className="shrink-0 cursor-pointer text-blue-800 hover:text-black hover:underline"
                  >
                    제거
                  </button>
                </li>
              ))}
            </ul>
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
            disabled={isSubmitting || uploadingCount > 0}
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
