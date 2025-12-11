export interface User {
  id: string;
  email: string;
  nickname: string;
  provider: 'email' | 'google';
  createdAt: string;
}

export interface AuthState {
  user: User | null;
  isAuthenticated: boolean;
}
