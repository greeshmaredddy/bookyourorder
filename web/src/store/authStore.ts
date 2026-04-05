'use client';
import { create } from 'zustand';
import { persist } from 'zustand/middleware';

interface User {
  id: number;
  name: string;
  phoneNumber: string;
  role: string;
}

interface AuthState {
  token: string | null;
  user: User | null;
  pendingPhone: string | null;
  isLoggedIn: boolean;
  setToken: (token: string) => void;
  setUser: (user: User) => void;
  setPendingPhone: (phone: string) => void;
  logout: () => void;
}

export const useAuthStore = create<AuthState>()(
  persist(
    (set) => ({
      token: null,
      user: null,
      pendingPhone: null,
      isLoggedIn: false,
      setToken: (token) => set({ token, isLoggedIn: true }),
      setUser: (user) => set({ user }),
      setPendingPhone: (phone) => set({ pendingPhone: phone }),
      logout: () => set({ token: null, user: null, isLoggedIn: false, pendingPhone: null }),
    }),
    {
      name: 'byo_auth',
      partialize: (s) => ({ token: s.token, user: s.user, isLoggedIn: s.isLoggedIn }),
    }
  )
);
