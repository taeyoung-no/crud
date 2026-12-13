import { useEffect, useState } from "react";
import type { PostResponse } from "../api/post";
import PostItem from "../components/PostItem";

function PopularPage() {
  const [posts, setPosts] = useState<PostResponse[]>([]);

  useEffect(() => {
    fetch("/api/posts/popular")
      .then((response) => response.json())
      .then(setPosts);
  }, []);

  return (
    <main className="max-w-2xl mx-auto w-full flex-1 pb-10">
      <h1 className="text-xl mb-4">인기글</h1>
      <div className="space-y-5 mb-5">
        {posts.map((post) => (
          <PostItem key={post.id} post={post} />
        ))}
      </div>
    </main>
  );
}

export default PopularPage;
