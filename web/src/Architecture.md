# 구조

```
src/
  presentation/  # (기존 components/, hooks/, pages/)
    components/
    hooks/  # UI 상태만 담당 (React Query 제거, 순수 UI 로직)
    pages/
  application/   # (기존 services/, 일부 hooks 로직 이동)
    services/    # Use cases, 비즈니스 로직
    repositories/  # 데이터 액세스 인터페이스 (새로 추가)
  infrastructure/  # (기존 api/, lib/)
    api/
    external/    # Supabase, 외부 서비스
  domain/         # (새로 추가: types/, 비즈니스 규칙)
    entities/
    value-objects/
```