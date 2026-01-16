export interface User {
  id: string;
  email: string;
  username: string;
  provider: string;
  createdAt: string;
  displayName: string;
  avatarUrl: string;
  updatedAt: string;
}

export interface AuthState {
  user: User | null;
  isAuthenticated: boolean;
}
