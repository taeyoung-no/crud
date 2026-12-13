import { Route, Routes } from "react-router-dom";
import "./App.css";
import Navbar from "./components/Navbar";
import HomePage from "./pages/HomePage";
import PopularPage from "./pages/PopularPage";
import PostDetailPage from "./pages/PostDetailPage";

function App() {
  return (
    <>
      <Navbar />
      <Routes>
        <Route path="/" element={<HomePage />} />
        <Route path="/popular" element={<PopularPage />} />
        <Route path="/posts/:id" element={<PostDetailPage />} />
      </Routes>
    </>
  );
}

export default App;
