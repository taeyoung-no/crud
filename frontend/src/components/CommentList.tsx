import { useEffect, useState } from "react";
import { errorMessage } from "../api/client";
import { getComments, type CommentResponse } from "../api/comment";
import CommentForm from "./CommentForm";

function CommentList({ postId }: { postId: number }) {
  const [comments, setComments] = useState<CommentResponse[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<string>();

  useEffect(() => {
    getComments(postId)
      .then((data) => {
        setComments(data);
        setError(undefined);
      })
      .catch((e) => setError(errorMessage(e, "댓글을 불러오지 못했습니다")))
      .finally(() => setIsLoading(false));
  }, [postId]);

  if (isLoading) return <p className="text-center text-2xl">불러오는 중...</p>;
  if (error) return <p className="text-center text-2xl">{error}</p>;

  return (
    <>
      {comments.length === 0 ? (
        <p className="text-center text-2xl mb-5">댓글이 없습니다</p>
      ) : (
        <div className="space-y-5 mb-5">
          {comments.map((comment) => (
            <article key={comment.id}>
              <p className="text-sm text-gray-500">
                {comment.author.username} | {new Date(comment.createdAt).toLocaleString("ko-KR")}
              </p>
              <p className="mt-1 whitespace-pre-wrap break-words">{comment.content}</p>
            </article>
          ))}
        </div>
      )}
      <CommentForm postId={postId} onCreated={(comment) => setComments([...comments, comment])} />
    </>
  );
}

export default CommentList;
