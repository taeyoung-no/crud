import { useEffect, useState } from "react";
import type { CommentResponse } from "../api/comment";

function CommentList({ postId }: { postId: number }) {
  const [comments, setComments] = useState<CommentResponse[]>([]);

  useEffect(() => {
    fetch(`/api/posts/${postId}/comments`)
      .then((response) => response.json())
      .then(setComments);
  }, [postId]);

  return (
    <div className="space-y-5">
      {comments.map((comment) => (
        <article key={comment.id}>
          <p className="text-sm text-gray-500">
            {comment.author.username} | {new Date(comment.createdAt).toLocaleString("ko-KR")}
          </p>
          <p className="mt-1 whitespace-pre-wrap break-words">{comment.content}</p>
        </article>
      ))}
    </div>
  );
}

export default CommentList;
