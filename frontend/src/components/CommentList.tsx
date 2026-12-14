import { useEffect, useState } from "react";
import { errorMessage } from "../api/client";
import { deleteComment, getComments, type CommentResponse } from "../api/comment";
import { useAuthStore } from "../store/authStore";
import CommentEditForm from "./CommentEditForm";
import CommentForm from "./CommentForm";

function CommentList({ postId }: { postId: number }) {
  const [comments, setComments] = useState<CommentResponse[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<string>();
  const [editingId, setEditingId] = useState<number>();
  const [deletingId, setDeletingId] = useState<number>();
  const user = useAuthStore((state) => state.user);

  useEffect(() => {
    getComments(postId)
      .then((data) => {
        setComments(data);
        setError(undefined);
      })
      .catch((e) => setError(errorMessage(e, "댓글을 불러오지 못했습니다")))
      .finally(() => setIsLoading(false));
  }, [postId]);

  const handleDelete = (commentId: number) => {
    if (!confirm("댓글을 삭제할까요?")) return;
    setDeletingId(commentId);
    deleteComment(postId, commentId)
      .then(() => setComments(comments.filter((c) => c.id !== commentId)))
      .catch((e) => alert(errorMessage(e, "댓글 삭제 실패")))
      .finally(() => setDeletingId(undefined));
  };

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
              <div className="flex justify-between text-sm">
                <p className="text-gray-500">
                  {comment.author.username} | {new Date(comment.createdAt).toLocaleString("ko-KR")}
                </p>
                {user?.id === comment.author.id && editingId !== comment.id && (
                  <div className="flex gap-2">
                    <button
                      type="button"
                      onClick={() => setEditingId(comment.id)}
                      className="cursor-pointer text-blue-800 hover:text-black hover:underline"
                    >
                      수정
                    </button>
                    <button
                      type="button"
                      onClick={() => handleDelete(comment.id)}
                      disabled={deletingId === comment.id}
                      className="cursor-pointer text-blue-800 hover:text-black hover:underline disabled:text-black disabled:cursor-default disabled:hover:no-underline"
                    >
                      {deletingId === comment.id ? "삭제하는 중..." : "삭제"}
                    </button>
                  </div>
                )}
              </div>
              {editingId === comment.id ? (
                <CommentEditForm
                  postId={postId}
                  comment={comment}
                  onUpdated={(updated) => {
                    setComments(comments.map((c) => (c.id === updated.id ? updated : c)));
                    setEditingId(undefined);
                  }}
                  onCancel={() => setEditingId(undefined)}
                />
              ) : (
                <p className="mt-1 whitespace-pre-wrap break-words">{comment.content}</p>
              )}
            </article>
          ))}
        </div>
      )}
      <CommentForm postId={postId} onCreated={(comment) => setComments([...comments, comment])} />
    </>
  );
}

export default CommentList;
