import { Link } from "react-router-dom";
import type { PostResponse } from "../api/post";

function PostItem({ post, from }: { post: PostResponse; from?: "popular" }) {
  const query = from ? `?from=${from}` : "";

  return (
    <article className="flex items-center gap-4">
      <Link to={`/posts/${post.id}${query}`} className="flex-1 min-w-0 block cursor-pointer group">
        <h2 className="text-2xl text-blue-800 group-hover:text-black group-hover:underline">{post.title}</h2>
        <p className="text-sm text-gray-500 mt-1">
          {post.author.username} | {new Date(post.createdAt).toLocaleString("ko-KR")}
        </p>
      </Link>
      <p className="shrink-0 text-lg">좋아요 {post.likeCount}</p>
    </article>
  );
}

export default PostItem;
