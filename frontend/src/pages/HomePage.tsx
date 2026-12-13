import LatestPostList from "../components/LatestPostList";

function HomePage() {
  return (
    <main className="max-w-2xl mx-auto w-full flex-1 pb-10">
      <h1 className="text-xl mb-4">최신글</h1>
      <LatestPostList />
    </main>
  );
}

export default HomePage;
