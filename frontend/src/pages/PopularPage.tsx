import PopularPostList from "../components/PopularPostList";

function PopularPage() {
  return (
    <main className="max-w-2xl mx-auto w-full flex-1 pb-10">
      <h1 className="text-xl mb-4">인기글</h1>
      <PopularPostList />
    </main>
  );
}

export default PopularPage;
