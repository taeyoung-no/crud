import { useEffect, useState } from "react";

type Post = {
  id: number;
  title: string;
  author: { id: number; username: string };
  createdAt: string;
  likeCount: number;
};

function HomePage() {
  const [posts, setPosts] = useState<Post[]>([]);

  useEffect(() => {
    fetch("/api/posts")
      .then((response) => response.json())
      .then((page) => setPosts(page.content));
  }, []);

  return (
    <main className="max-w-2xl mx-auto w-full flex-1 pb-10">
      <div className="space-y-5 mb-5">
        {posts.map((post) => (
          <article key={post.id} className="flex items-center gap-4">
            <a className="flex-1 min-w-0 block cursor-pointer group">
              <h2 className="text-2xl text-blue-800 group-hover:text-black group-hover:underline">{post.title}</h2>
              <p className="text-sm text-gray-500 mt-1">
                {post.author.username} | {new Date(post.createdAt).toLocaleString("ko-KR")}
              </p>
            </a>
            <p className="shrink-0 text-lg">좋아요 {post.likeCount}</p>
          </article>
        ))}
      </div>
    </main>
  );
}

export default HomePage;
