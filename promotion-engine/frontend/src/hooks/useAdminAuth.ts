import { useCallback, useMemo, useState } from 'react';
import apiClient from '../api/client';
import type { AuthResponse } from '../types';

const TOKEN_KEY = 'admin_token';
const ROLE_KEY = 'admin_role';
const USERNAME_KEY = 'admin_username';

export function useAdminAuth() {
  const [token, setToken] = useState<string | null>(localStorage.getItem(TOKEN_KEY));
  const [role, setRole] = useState<string | null>(localStorage.getItem(ROLE_KEY));
  const [username, setUsername] = useState<string | null>(localStorage.getItem(USERNAME_KEY));

  const isAdmin = useMemo(() => role === 'ADMIN' && !!token, [role, token]);

  const login = useCallback(async (usernameInput: string, password: string) => {
    const { data } = await apiClient.post<AuthResponse>('/auth/login', {
      username: usernameInput,
      password,
    });
    localStorage.setItem(TOKEN_KEY, data.token);
    localStorage.setItem(ROLE_KEY, data.role);
    localStorage.setItem(USERNAME_KEY, data.username);
    setToken(data.token);
    setRole(data.role);
    setUsername(data.username);
    return data;
  }, []);

  const logout = useCallback(() => {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(ROLE_KEY);
    localStorage.removeItem(USERNAME_KEY);
    setToken(null);
    setRole(null);
    setUsername(null);
  }, []);

  return { token, role, username, isAdmin, login, logout };
}
