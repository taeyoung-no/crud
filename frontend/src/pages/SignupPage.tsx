import { zodResolver } from "@hookform/resolvers/zod";
import { useForm } from "react-hook-form";
import { Link, useNavigate } from "react-router-dom";
import { errorMessage } from "../api/client";
import { signup } from "../api/user";
import { signupSchema, type SignupFormData } from "../schemas/signup";
import { useAuthStore } from "../store/authStore";

function SignupPage() {
  const navigate = useNavigate();
  const login = useAuthStore((state) => state.login);
  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<SignupFormData>({ resolver: zodResolver(signupSchema) });

  const onSubmit = async (values: SignupFormData) => {
    try {
      const request = { username: values.username, password: values.password };
      await signup(request);
      await login(request);
      navigate("/");
    } catch (e) {
      alert(errorMessage(e, "회원가입 실패"));
    }
  };

  return (
    <main className="max-w-2xl mx-auto w-full flex-1 pb-10">
      <h1 className="text-xl mb-4">회원가입</h1>
      <form onSubmit={handleSubmit(onSubmit)} noValidate>
        <div className="space-y-1 mb-6">
          <div>
            <label htmlFor="username">아이디</label>
            <input
              id="username"
              type="text"
              autoComplete="username"
              className="w-full px-4 py-3 border border-gray-300"
              {...register("username")}
            />
            <p className="min-h-6 text-red-500">{errors.username?.message}</p>
          </div>
          <div>
            <label htmlFor="password">비밀번호</label>
            <input
              id="password"
              type="password"
              autoComplete="new-password"
              className="w-full px-4 py-3 border border-gray-300"
              {...register("password")}
            />
            <p className="min-h-6 text-red-500">{errors.password?.message}</p>
          </div>
          <div>
            <label htmlFor="passwordConfirm">비밀번호 확인</label>
            <input
              id="passwordConfirm"
              type="password"
              autoComplete="new-password"
              className="w-full px-4 py-3 border border-gray-300"
              {...register("passwordConfirm")}
            />
            <p className="min-h-6 text-red-500">{errors.passwordConfirm?.message}</p>
          </div>
        </div>
        <div className="flex justify-end gap-2">
          <Link to="/" className="cursor-pointer px-3 py-2 text-xl text-blue-800 hover:text-black hover:underline">
            취소
          </Link>
          <button
            type="submit"
            disabled={isSubmitting}
            className="cursor-pointer px-3 py-2 text-xl text-blue-800 hover:text-black hover:underline disabled:text-black disabled:cursor-default disabled:hover:no-underline"
          >
            {isSubmitting ? "가입하는 중..." : "가입"}
          </button>
        </div>
      </form>
    </main>
  );
}

export default SignupPage;
