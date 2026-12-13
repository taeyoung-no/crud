import { useEffect, useState } from "react";
import type { CursorPosts, PostResponse } from "../api/post";
import PostItem from "../components/PostItem";

function fetchPosts(cursor?: number): Promise<CursorPosts> {
  const query = cursor === undefined ? "" : `?cursor=${cursor}`;
  return fetch(`/api/posts${query}`).then((response) => response.json());
}

// TODO: 무한 스크롤 방식으로 바꾸기
function HomePage() {
  const [posts, setPosts] = useState<PostResponse[]>([]);
  const [nextCursor, setNextCursor] = useState<number>();
  const [hasNext, setHasNext] = useState(false);
  const [isLoading, setIsLoading] = useState(false);

  useEffect(() => {
    fetchPosts().then((page) => {
      setPosts(page.content);
      setNextCursor(page.nextCursor);
      setHasNext(page.hasNext);
    });
  }, []);

  const loadMore = () => {
    setIsLoading(true);
    fetchPosts(nextCursor).then((page) => {
      setPosts([...posts, ...page.content]);
      setNextCursor(page.nextCursor);
      setHasNext(page.hasNext);
      setIsLoading(false);
    });
  };

  return (
    <main className="max-w-2xl mx-auto w-full flex-1 pb-10">
      <h1 className="text-xl mb-4">최신글</h1>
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
    </main>
  );
}

export default HomePage;
