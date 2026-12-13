import { useEffect, useState } from "react";
import { errorMessage } from "../api/client";
import { getPosts, type PostResponse } from "../api/post";
import PostItem from "./PostItem";

// TODO: 무한 스크롤 방식으로 바꾸기
function LatestPostList({ cursor }: { cursor?: number }) {
  const [posts, setPosts] = useState<PostResponse[]>([]);
  const [nextCursor, setNextCursor] = useState<number>();
  const [hasNext, setHasNext] = useState(false);
  const [isFirstLoading, setIsFirstLoading] = useState(true);
  const [error, setError] = useState<string>();
  const [isLoading, setIsLoading] = useState(false);

  useEffect(() => {
    getPosts(cursor)
      .then((page) => {
        setPosts(page.content);
        setNextCursor(page.nextCursor);
        setHasNext(page.hasNext);
        setError(undefined);
      })
      .catch((e) => setError(errorMessage(e, "글을 불러오지 못했습니다")))
      .finally(() => setIsFirstLoading(false));
  }, [cursor]);

  const loadMore = () => {
    setIsLoading(true);
    getPosts(nextCursor)
      .then((page) => {
        setPosts([...posts, ...page.content]);
        setNextCursor(page.nextCursor);
        setHasNext(page.hasNext);
      })
      .catch((e) => alert(errorMessage(e, "글을 더 불러오지 못했습니다")))
      .finally(() => setIsLoading(false));
  };

  if (isFirstLoading) return <p className="text-center text-2xl">불러오는 중...</p>;
  if (error) return <p className="text-center text-2xl">{error}</p>;
  if (posts.length === 0) return <p className="text-center text-2xl">글이 없습니다</p>;

  return (
    <>
      <div className="space-y-5 mb-5">
        {posts.map((post) => (
          <PostItem key={post.id} post={post} />
        ))}
      </div>
      {hasNext && (
        <div className="flex justify-center">
          <button
            type="button"
            onClick={loadMore}
            disabled={isLoading}
            className="cursor-pointer px-3 py-2 text-xl text-blue-800 hover:text-black hover:underline disabled:text-black disabled:cursor-default disabled:hover:no-underline"
          >
            {isLoading ? "불러오는 중..." : "더 보기"}
          </button>
        </div>
      )}
    </>
  );
}

export default LatestPostList;
