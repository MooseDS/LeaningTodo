import { User } from '../types/user';

const USERS_KEY = 'todoapp_users';
const CURRENT_USER_KEY = 'todoapp_current_user';

interface StoredUser {
  id: string;
  email: string;
  password: string;
  nickname: string;
  provider: 'email' | 'google';
  createdAt: string;
}

// 저장된 사용자 목록 가져오기
function getUsers(): StoredUser[] {
  const users = localStorage.getItem(USERS_KEY);
  return users ? JSON.parse(users) : [];
}

// 사용자 목록 저장
function saveUsers(users: StoredUser[]): void {
  localStorage.setItem(USERS_KEY, JSON.stringify(users));
}

// 이메일 회원가입
export function signUpWithEmail(email: string, password: string, nickname: string): User {
  const users = getUsers();
  
  // 중복 이메일 체크
  if (users.some(u => u.email === email)) {
    throw new Error('이미 사용 중인 이메일입니다.');
  }

  const newUser: StoredUser = {
    id: `user_${Date.now()}`,
    email,
    password, // 실제 프로덕션에서는 해시화 필요
    nickname,
    provider: 'email',
    createdAt: new Date().toISOString(),
  };

  users.push(newUser);
  saveUsers(users);

  const user: User = {
    id: newUser.id,
    email: newUser.email,
    nickname: newUser.nickname,
    provider: newUser.provider,
    createdAt: newUser.createdAt,
  };

  setCurrentUser(user);
  return user;
}

// 이메일 로그인
export function signInWithEmail(email: string, password: string): User {
  const users = getUsers();
  const user = users.find(u => u.email === email && u.password === password);

  if (!user) {
    throw new Error('이메일 또는 비밀번호가 올바르지 않습니다.');
  }

  const authenticatedUser: User = {
    id: user.id,
    email: user.email,
    nickname: user.nickname,
    provider: user.provider,
    createdAt: user.createdAt,
  };

  setCurrentUser(authenticatedUser);
  return authenticatedUser;
}

// 구글 로그인 (목업)
export function signInWithGoogle(): User {
  // 실제 구글 OAuth는 백엔드 필요
  const mockUser: User = {
    id: `google_${Date.now()}`,
    email: 'user@gmail.com',
    nickname: 'Google User',
    provider: 'google',
    createdAt: new Date().toISOString(),
  };

  setCurrentUser(mockUser);
  return mockUser;
}

// 현재 사용자 저장
function setCurrentUser(user: User): void {
  localStorage.setItem(CURRENT_USER_KEY, JSON.stringify(user));
}

// 현재 사용자 가져오기
export function getCurrentUser(): User | null {
  const user = localStorage.getItem(CURRENT_USER_KEY);
  return user ? JSON.parse(user) : null;
}

// 로그아웃
export function signOut(): void {
  localStorage.removeItem(CURRENT_USER_KEY);
}
