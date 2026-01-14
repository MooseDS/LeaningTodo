import { createContext, useContext, useState, useEffect, ReactNode } from 'react';
import { User } from '../types/user';
import { getCurrentUser, signOut as apiSignOut } from '../api/auth';
import { supabase } from '../lib/supabaseClient';
import { reportError } from '../services/errorReporter';

interface AuthContextType {
  user: User | null;
  isAuthenticated: boolean;
  isLoading: boolean;
  signOut: () => Promise<void>;
  setCurrentUser: (user: User) => void;
}

const AuthContext = createContext<AuthContextType | undefined>(undefined);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<User | null>(null);
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    let authSubscription:
      | ReturnType<typeof supabase.auth.onAuthStateChange>['data']['subscription']
      | null = null;

    const initAuth = async () => {
      // 초기 로드: 세션 우선 확인 후 프로필 로드
      try {
        const { data, error } = await supabase.auth.getSession();
        if (error) {
          reportError(error, { op: 'AuthProvider.getSession' });
        }

        const sessionUser = data?.session?.user;
        if (!sessionUser) {
          setUser(null);
        }
      } catch (error) {
        reportError(error, { op: 'AuthProvider.initAuth' });
        setUser(null);
      }

      // Supabase auth 상태 변경 리스너 (세션 조회 이후 등록)
      const { data } = supabase.auth.onAuthStateChange(
        async (event, session) => {
          try {
            if (
              (event === 'SIGNED_IN' || event === 'TOKEN_REFRESHED') &&
              session?.user
            ) {
              const currentUser = await getCurrentUser();
              setUser(currentUser);
              return;
            }

            if (event === 'SIGNED_OUT') {
              setUser(null);
              return;
            }

            // 최신 SDK는 INITIAL_SESSION 이벤트를 쏘기도 함
            if (event === 'INITIAL_SESSION') {
              if (session?.user) {
                const currentUser = await getCurrentUser();
                setUser(currentUser);
              } else {
                setUser(null);
              }
            }
          } catch (error) {
            reportError(error, { op: 'AuthProvider.onAuthStateChange' });
            setUser(null);
          } finally {
            // 리스너에서도 로딩 해제 보장
            setIsLoading(false);
          }
        }
      );

      authSubscription = data.subscription;
    };

    void initAuth();

    return () => {
      authSubscription?.unsubscribe();
    };
  }, []);

  const signOut = async () => {
    try {
      await apiSignOut();
      setUser(null);
    } catch (error) {
      reportError(error, { op: 'AuthProvider.signOut' });
      throw error;
    }
  };

  const setCurrentUser = (user: User) => {
    setUser(user);
  };

  return (
    <AuthContext.Provider
      value={{
        user,
        isAuthenticated: !!user,
        isLoading,
        signOut,
        setCurrentUser,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (context === undefined) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
}
