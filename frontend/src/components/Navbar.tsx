import { Link } from "react-router-dom";

function Navbar() {
  return (
    <header className="sticky top-0 bg-white border-b border-gray-200 mb-5">
      <nav className="max-w-2xl mx-auto py-4 flex items-center justify-between">
        <div className="flex items-center gap-4">
          <Link to="/" className="text-2xl font-normal cursor-pointer">
            Feed
          </Link>
          <Link to="/popular" className="cursor-pointer text-xl text-black hover:underline">
            인기글
          </Link>
          <button type="button" className="cursor-pointer text-xl text-black hover:underline">
            글 발행
          </button>
        </div>
        <div className="flex items-center gap-3">
          <Link to="/signup" className="cursor-pointer text-xl text-black hover:underline">
            회원가입
          </Link>
          <a className="cursor-pointer text-xl text-black hover:underline">로그인</a>
        </div>
      </nav>
    </header>
  );
}

export default Navbar;
