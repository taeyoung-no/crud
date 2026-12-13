import type { PostResponse } from "../api/post";

function PostItem({ post }: { post: PostResponse }) {
  return (
    <article className="flex items-center gap-4">
      <a className="flex-1 min-w-0 block cursor-pointer group">
        <h2 className="text-2xl text-blue-800 group-hover:text-black group-hover:underline">{post.title}</h2>
        <p className="text-sm text-gray-500 mt-1">
          {post.author.username} | {new Date(post.createdAt).toLocaleString("ko-KR")}
        </p>
      </a>
      <p className="shrink-0 text-lg">좋아요 {post.likeCount}</p>
    </article>
  );
}

export default PostItem;
