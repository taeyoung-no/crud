import { useEffect, useState } from "react";
import { errorMessage } from "../api/client";
import { getPopularPosts, type PostResponse } from "../api/post";
import PostItem from "./PostItem";

function PopularPostList() {
  const [posts, setPosts] = useState<PostResponse[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<string>();

  useEffect(() => {
    getPopularPosts()
      .then(setPosts)
      .catch((e) => setError(errorMessage(e, "인기글을 불러오지 못했습니다")))
      .finally(() => setIsLoading(false));
  }, []);

  if (isLoading) return <p className="text-center text-2xl">불러오는 중...</p>;
  if (error) return <p className="text-center text-2xl">{error}</p>;
  if (posts.length === 0) return <p className="text-center text-2xl">인기글이 없습니다</p>;

  return (
    <div className="space-y-5 mb-5">
      {posts.map((post) => (
        <PostItem key={post.id} post={post} from="popular" />
      ))}
    </div>
  );
}

export default PopularPostList;
