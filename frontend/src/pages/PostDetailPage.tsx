import { useEffect, useState } from "react";
import { useParams, useSearchParams } from "react-router-dom";
import type { PostResponse } from "../api/post";
import CommentList from "../components/CommentList";
import LatestPostList from "../components/LatestPostList";
import PopularPostList from "../components/PopularPostList";

function PostDetailPage() {
  const { id } = useParams();
  const [searchParams] = useSearchParams();
  const [post, setPost] = useState<PostResponse>();

  useEffect(() => {
    fetch(`/api/posts/${id}`)
      .then((response) => response.json())
      .then(setPost);
    window.scrollTo(0, 0);
  }, [id]);

  if (!post) return null;

  return (
    <main className="max-w-2xl mx-auto w-full flex-1 pb-10">
      <article>
        <h1 className="text-3xl mb-2">{post.title}</h1>
        <p className="text-gray-500 mb-6">
          {post.author.username} | {new Date(post.createdAt).toLocaleString("ko-KR")}
        </p>
        <p className="whitespace-pre-wrap break-words text-xl">{post.content}</p>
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
