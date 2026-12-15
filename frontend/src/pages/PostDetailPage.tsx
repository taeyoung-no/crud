import { useEffect, useState } from "react";
import { Link, useNavigate, useParams, useSearchParams } from "react-router-dom";
import { errorMessage } from "../api/client";
import { deletePost, getPost, likePost, type PostResponse } from "../api/post";
import CommentList from "../components/CommentList";
import LatestPostList from "../components/LatestPostList";
import PopularPostList from "../components/PopularPostList";
import { useAuthStore } from "../store/authStore";

function PostDetailPage() {
  const { id = "" } = useParams();
  const [searchParams] = useSearchParams();
  const [post, setPost] = useState<PostResponse>();
  const [error, setError] = useState<string>();
  const [isLiking, setIsLiking] = useState(false);
  const [isDeleting, setIsDeleting] = useState(false);
  const navigate = useNavigate();
  const user = useAuthStore((state) => state.user);

  useEffect(() => {
    getPost(id)
      .then((data) => {
        setPost(data);
        setError(undefined);
      })
      .catch((e) => setError(errorMessage(e, "글을 불러오지 못했습니다")));
    window.scrollTo(0, 0);
  }, [id]);

  const handleLike = () => {
    if (!post) return;
    if (!user) {
      navigate("/login");
      return;
    }
    setIsLiking(true);
    likePost(post.id)
      .then(() => setPost({ ...post, likeCount: post.likeCount + 1 }))
      .catch((e) => alert(errorMessage(e, "좋아요 실패")))
      .finally(() => setIsLiking(false));
  };

  const handleDelete = () => {
    if (!post || !confirm("글을 삭제할까요?")) return;
    setIsDeleting(true);
    deletePost(post.id)
      .then(() => navigate("/"))
      .catch((e) => {
        alert(errorMessage(e, "글 삭제 실패"));
        setIsDeleting(false);
      });
  };

  if (error) {
    return (
      <main className="max-w-2xl mx-auto w-full flex-1 pb-10">
        <p className="text-center text-2xl">{error}</p>
      </main>
    );
  }
  if (!post) {
    return (
      <main className="max-w-2xl mx-auto w-full flex-1 pb-10">
        <p className="text-center text-2xl">불러오는 중...</p>
      </main>
    );
  }

  return (
    <main className="max-w-2xl mx-auto w-full flex-1 pb-10">
      <article>
        <h1 className="text-3xl mb-2">{post.title}</h1>
        <div className="flex justify-between mb-6">
          <p className="text-gray-500">
            {post.author.username} | {new Date(post.createdAt).toLocaleString("ko-KR")}
          </p>
          {user?.id === post.author.id && (
            <div className="flex gap-2">
              <Link to={`/posts/${post.id}/edit`} className="text-blue-800 hover:text-black hover:underline">
                수정
              </Link>
              <button
                type="button"
                onClick={handleDelete}
                disabled={isDeleting}
                className="cursor-pointer text-blue-800 hover:text-black hover:underline disabled:text-black disabled:cursor-default disabled:hover:no-underline"
              >
                {isDeleting ? "삭제하는 중..." : "삭제"}
              </button>
            </div>
          )}
        </div>
        {post.images.length > 0 && (
          <div className="mb-6 space-y-4">
            {post.images.map((image) => (
              <img key={image.key} src={image.url} alt="" className="w-full max-h-[32rem] object-contain" />
            ))}
          </div>
        )}
        <p className="whitespace-pre-wrap break-words text-xl">{post.content}</p>
        <button
          type="button"
          onClick={handleLike}
          disabled={isLiking}
          className="mt-6 cursor-pointer text-xl text-blue-800 hover:text-black hover:underline disabled:text-black disabled:cursor-default disabled:hover:no-underline"
        >
          좋아요 {post.likeCount}
        </button>
      </article>
      <section className="mt-10 pt-5 border-t border-gray-200">
        <h2 className="text-2xl mb-3">댓글</h2>
        <CommentList postId={post.id} />
      </section>
      <section className="mt-10 pt-5 border-t border-gray-200">
        {searchParams.get("from") === "popular" ? <PopularPostList /> : <LatestPostList cursor={post.id + 1} />}
      </section>
    </main>
  );
}

export default PostDetailPage;
