import { useEffect, useState } from "react";
import { useParams } from "react-router-dom";
import type { PostResponse } from "../api/post";

function PostDetailPage() {
  const { id } = useParams();
  const [post, setPost] = useState<PostResponse>();

  useEffect(() => {
    fetch(`/api/posts/${id}`)
      .then((response) => response.json())
      .then(setPost);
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
    </main>
  );
}

export default PostDetailPage;
