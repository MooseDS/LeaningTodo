import { User } from '../../domain/types/user';
import { supabase } from '../lib/supabaseClient';

// Supabase에서 프로필 정보 가져오기
async function getProfile(userId: string): Promise<User | null> {
  const { data, error } = await supabase
    .from('profiles')
    .select('*')
    .eq('id', userId)
    .single();

  if (error || !data) {
    return null;
  }

  return {
    id: data.id,
    email: data.email || '',
    username: data.username || '',
    provider: data.provider || 'email',
    createdAt: data.created_at || new Date().toISOString(),
    displayName: data.display_name || data.username || '',
    avatarUrl: data.avatar_url || '',
    updatedAt: data.updated_at || new Date().toISOString(),
  };
}

// 프로필 생성 또는 업데이트
async function upsertProfile(userId: string, email: string, username: string, provider: string = 'email'): Promise<User> {
  const now = new Date().toISOString();
  
  const profileData = {
    id: userId,
    email,
    username,
    provider,
    display_name: username,
    avatar_url: '',
    created_at: now,
    updated_at: now,
  };

  const { data, error } = await supabase
    .from('profiles')
    .upsert(profileData, { onConflict: 'id' })
    .select()
    .single();

  if (error) {
    throw new Error(`프로필 저장 실패: ${error.message}`);
  }

  return {
    id: data.id,
    email: data.email || email,
    username: data.username || username,
    provider: data.provider || provider,
    createdAt: data.created_at || now,
    displayName: data.display_name || username,
    avatarUrl: data.avatar_url || '',
    updatedAt: data.updated_at || now,
  };
}

// 이메일 회원가입
export async function signUpWithEmail(email: string, password: string, username: string): Promise<User> {
  // Supabase Auth에 회원가입 + user_metadata에 username 저장
  const { data: authData, error: authError } = await supabase.auth.signUp({
    email,
    password,
    options: {
      data: {
        username,
        display_name: username
      },
    },
  });

  if (authError) {
    throw new Error(authError.message || '회원가입에 실패했습니다.');
  }

  if (!authData.user) {
    throw new Error('사용자 정보를 가져올 수 없습니다.');
  }

  // 프로필 생성
  const user = await upsertProfile(authData.user.id, email, username, 'email');
  return user;
}

// 이메일 로그인
export async function signInWithEmail(email: string, password: string): Promise<User> {
  const { data: authData, error: authError } = await supabase.auth.signInWithPassword({
    email,
    password,
  });

  if (authError) {
    throw new Error(authError.message || '이메일 또는 비밀번호가 올바르지 않습니다.');
  }

  if (!authData.user) {
    throw new Error('사용자 정보를 가져올 수 없습니다.');
  }

  // 프로필 정보 가져오기
  const profile = await getProfile(authData.user.id);
  if (!profile) {
    // 프로필이 없으면 기본 프로필 생성
    const user = await upsertProfile(
      authData.user.id,
      authData.user.email || email,
      authData.user.email?.split('@')[0] || 'user',
      'email'
    );
    return user;
  }

  return profile;
}

// 구글 로그인
export async function signInWithGoogle(): Promise<void> {
  const { error } = await supabase.auth.signInWithOAuth({
    provider: 'google',
    options: {
      redirectTo: `${window.location.origin}/auth/callback`,
    },
  });

  if (error) {
    throw new Error(error.message || '구글 로그인에 실패했습니다.');
  }
}

// 현재 사용자 가져오기
export async function getCurrentUser(): Promise<User | null> {
  const { data: { user: authUser }, error } = await supabase.auth.getUser();

  if (error || !authUser) {
    return null;
  }

  const profile = await getProfile(authUser.id);
  if (!profile) {
    // 프로필이 없으면 기본 프로필 생성
    // 구글 로그인의 경우 user_metadata에서 이름과 아바타 가져오기
    const provider = authUser.app_metadata?.provider || 'email';
    const username = authUser.user_metadata?.full_name 
      || authUser.user_metadata?.name 
      || authUser.email?.split('@')[0] 
      || 'user';
    const avatarUrl = authUser.user_metadata?.avatar_url || authUser.user_metadata?.picture || '';
    
    const now = new Date().toISOString();
    const profileData = {
      id: authUser.id,
      email: authUser.email || '',
      username,
      provider,
      display_name: username,
      avatar_url: avatarUrl,
      created_at: now,
      updated_at: now,
    };

    const { data: newProfile, error: profileError } = await supabase
      .from('profiles')
      .upsert(profileData, { onConflict: 'id' })
      .select()
      .single();

    if (profileError) {
      throw new Error(`프로필 저장 실패: ${profileError.message}`);
    }

    return {
      id: newProfile.id,
      email: newProfile.email || authUser.email || '',
      username: newProfile.username || username,
      provider: newProfile.provider || provider,
      createdAt: newProfile.created_at || now,
      displayName: newProfile.display_name || username,
      avatarUrl: newProfile.avatar_url || avatarUrl,
      updatedAt: newProfile.updated_at || now,
    };
  }

  return profile;
}

// 로그아웃
export async function signOut(): Promise<void> {
  const { error } = await supabase.auth.signOut();
  if (error) {
    throw new Error(error.message || '로그아웃에 실패했습니다.');
  }
}
