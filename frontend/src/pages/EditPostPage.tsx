import { zodResolver } from "@hookform/resolvers/zod";
import { useEffect, useRef, useState, type ChangeEvent } from "react";
import { useForm } from "react-hook-form";
import { Link, Navigate, useNavigate, useParams } from "react-router-dom";
import { errorMessage } from "../api/client";
import { ALLOWED_IMAGE_TYPES, uploadImage } from "../api/image";
import { getPost, updatePost, type PostResponse } from "../api/post";
import { createPostSchema, type CreatePostFormData } from "../schemas/post";
import { useAuthStore } from "../store/authStore";

type EditingImage = {
  key: string;
  name: string;
};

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

  const [images, setImages] = useState<EditingImage[]>([]);
  const [uploadingCount, setUploadingCount] = useState(0);
  const fileInputRef = useRef<HTMLInputElement>(null);

  useEffect(() => {
    getPost(id)
      .then((loaded) => {
        setPost(loaded);
        setImages(loaded.images.map((image) => ({ key: image.key, name: image.key.split("/").pop() ?? image.key })));
      })
      .catch((e) => setError(errorMessage(e, "글을 불러오지 못했습니다")));
  }, [id]);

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
      await updatePost(Number(id), { ...values, imageKeys: images.map((image) => image.key) });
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
          <Link
            to={`/posts/${id}`}
            className="cursor-pointer px-3 py-2 text-xl text-blue-800 hover:text-black hover:underline"
          >
            취소
          </Link>
          <button
            type="submit"
            disabled={isSubmitting || uploadingCount > 0}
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
