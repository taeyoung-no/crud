import { create } from "zustand";
import { setOnSessionExpired } from "../api/client";
import { getMe, login as loginApi, logout as logoutApi, type LoginRequest, type UserResponse } from "../api/user";

type AuthState = {
  user: UserResponse | null;
  isLoading: boolean;
  loadUser: () => Promise<void>;
  login: (request: LoginRequest) => Promise<void>;
  logout: () => Promise<void>;
};

export const useAuthStore = create<AuthState>((set) => ({
  user: null,
  isLoading: true,
  loadUser: async () => {
    try {
      set({ user: await getMe(), isLoading: false });
    } catch {
      set({ user: null, isLoading: false });
    }
  },
  login: async (request) => {
    await loginApi(request);
    set({ user: await getMe() });
  },
  logout: async () => {
    try {
      await logoutApi();
    } finally {
      set({ user: null });
    }
  },
}));

setOnSessionExpired(() => useAuthStore.setState({ user: null }));
