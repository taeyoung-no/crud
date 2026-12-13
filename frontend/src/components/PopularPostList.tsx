import { useEffect, useState } from "react";
import type { PostResponse } from "../api/post";
import PostItem from "./PostItem";

function PopularPostList() {
  const [posts, setPosts] = useState<PostResponse[]>([]);

  useEffect(() => {
    fetch("/api/posts/popular")
      .then((response) => response.json())
      .then(setPosts);
  }, []);

  return (
    <div className="space-y-5 mb-5">
      {posts.map((post) => (
        <PostItem key={post.id} post={post} from="popular" />
      ))}
    </div>
  );
}

export default PopularPostList;
