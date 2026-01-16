import { useState } from 'react';
import { Button } from '../components/button';
import { Input } from '../components/input';
import { Label } from '../components/label';
import { Card, CardContent, CardDescription, CardFooter, CardHeader, CardTitle } from '../components/card';
import { Separator } from '../components/separator';
import { CheckSquare } from 'lucide-react';
import { signUpWithEmail, signInWithEmail, signInWithGoogle } from '../../infrastructure/api/auth';
import { toast } from 'sonner';
import { useNavigate } from 'react-router-dom';

export function Auth() {
  const navigate = useNavigate();
  const [mode, setMode] = useState<'signin' | 'signup'>('signin');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [nickname, setNickname] = useState('');
  const [isLoading, setIsLoading] = useState(false);

  const handleEmailAuth = async (e: React.FormEvent) => {
    e.preventDefault();
    setIsLoading(true);

    try {
      if (mode === 'signup') {
        if (!nickname.trim()) {
          toast.error('닉네임을 입력해주세요.');
          setIsLoading(false);
          return;
        }
        const user = await signUpWithEmail(email, password, nickname);
        toast.success('회원가입이 완료되었습니다!');
        navigate('/', { replace: true });
      } else {
        const user = await signInWithEmail(email, password);
        toast.success('로그인되었습니다!');
        navigate('/', { replace: true });
      }
    } catch (error) {
      toast.error(error instanceof Error ? error.message : '오류가 발생했습니다.');
    } finally {
      setIsLoading(false);
    }
  };

  const handleGoogleSignIn = async () => {
    try {
      await signInWithGoogle();
      // OAuth 리다이렉트가 발생하므로 여기서는 성공 메시지만 표시
      toast.info('구글 로그인 페이지로 이동합니다...');
    } catch (error) {
      toast.error(error instanceof Error ? error.message : '구글 로그인에 실패했습니다.');
    }
  };

  return (
    <div className="min-h-screen flex items-center justify-center bg-gradient-to-br from-red-50 to-neutral-100 px-4">
      <Card className="w-full max-w-md">
        <CardHeader className="space-y-1">
          <div className="flex items-center justify-center mb-4">
            <div className="bg-red-500 p-3 rounded-lg">
              <CheckSquare className="h-8 w-8 text-white" />
            </div>
          </div>
          <CardTitle className="text-center">
            {mode === 'signin' ? '로그인' : '회원가입'}
          </CardTitle>
          <CardDescription className="text-center">
            {mode === 'signin' 
              ? '할 일 관리를 시작하세요' 
              : '새 계정을 만들어 시작하세요'}
          </CardDescription>
        </CardHeader>
        <CardContent className="space-y-4">
          <Button
            type="button"
            variant="outline"
            className="w-full"
            onClick={handleGoogleSignIn}
          >
            <svg className="mr-2 h-4 w-4" viewBox="0 0 24 24">
              <path
                d="M22.56 12.25c0-.78-.07-1.53-.2-2.25H12v4.26h5.92c-.26 1.37-1.04 2.53-2.21 3.31v2.77h3.57c2.08-1.92 3.28-4.74 3.28-8.09z"
                fill="#4285F4"
              />
              <path
                d="M12 23c2.97 0 5.46-.98 7.28-2.66l-3.57-2.77c-.98.66-2.23 1.06-3.71 1.06-2.86 0-5.29-1.93-6.16-4.53H2.18v2.84C3.99 20.53 7.7 23 12 23z"
                fill="#34A853"
              />
              <path
                d="M5.84 14.09c-.22-.66-.35-1.36-.35-2.09s.13-1.43.35-2.09V7.07H2.18C1.43 8.55 1 10.22 1 12s.43 3.45 1.18 4.93l2.85-2.22.81-.62z"
                fill="#FBBC05"
              />
              <path
                d="M12 5.38c1.62 0 3.06.56 4.21 1.64l3.15-3.15C17.45 2.09 14.97 1 12 1 7.7 1 3.99 3.47 2.18 7.07l3.66 2.84c.87-2.6 3.3-4.53 6.16-4.53z"
                fill="#EA4335"
              />
            </svg>
            구글로 계속하기
          </Button>

          <div className="relative">
            <div className="absolute inset-0 flex items-center">
              <Separator />
            </div>
            <div className="relative flex justify-center text-xs uppercase">
              <span className="bg-white px-2 text-muted-foreground">
                또는
              </span>
            </div>
          </div>

          <form onSubmit={handleEmailAuth} className="space-y-4">
            <div className="space-y-2">
              <Label htmlFor="email">이메일</Label>
              <Input
                id="email"
                type="email"
                placeholder="name@example.com"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                required
              />
            </div>
            <div className="space-y-2">
              <Label htmlFor="password">비밀번호</Label>
              <Input
                id="password"
                type="password"
                placeholder="••••••••"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                required
              />
            </div>
            {mode === 'signup' && (
              <div className="space-y-2">
                <Label htmlFor="nickname">사용자명</Label>
                <Input
                  id="nickname"
                  type="text"
                  placeholder="홍길동"
                  value={nickname}
                  onChange={(e) => setNickname(e.target.value)}
                  required
                />
              </div>
            )}
            <Button type="submit" className="w-full" disabled={isLoading}>
              {isLoading 
                ? '처리 중...' 
                : mode === 'signin' ? '로그인' : '회원가입'}
            </Button>
          </form>
        </CardContent>
        <CardFooter>
          <div className="text-center w-full text-sm text-muted-foreground">
            {mode === 'signin' ? (
              <>
                계정이 없으신가요?{' '}
                <button
                  type="button"
                  className="text-red-600 hover:underline"
                  onClick={() => {
                    setMode('signup');
                    setEmail('');
                    setPassword('');
                    setNickname('');
                  }}
                >
                  회원가입
                </button>
              </>
            ) : (
              <>
                이미 계정이 있으신가요?{' '}
                <button
                  type="button"
                  className="text-red-600 hover:underline"
                  onClick={() => {
                    setMode('signin');
                    setEmail('');
                    setPassword('');
                    setNickname('');
                  }}
                >
                  로그인
                </button>
              </>
            )}
          </div>
        </CardFooter>
      </Card>
    </div>
  );
}