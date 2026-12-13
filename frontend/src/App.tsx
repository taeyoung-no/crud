import { useEffect, useState } from "react";
import "./App.css";
import Navbar from "./components/Navbar";

function App() {
  const [message, setMessage] = useState("");

  useEffect(() => {
    fetch("/api/hello")
      .then((response) => response.text())
      .then(setMessage);
  }, []);

  return (
    <>
      <Navbar />
      <main className="max-w-2xl mx-auto w-full flex-1 pb-10">
        <h1 className="text-xl mb-4">{message}</h1>
      </main>
    </>
  );
}

export default App;
