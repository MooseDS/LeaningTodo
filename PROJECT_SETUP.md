# Minimal Todo 프로젝트 개발 가이드

## 📋 목차
1. [기술 스택 상세](#기술-스택-상세)
2. [프로젝트 구조](#프로젝트-구조)
3. [의존성 관리](#의존성-관리)
4. [환경 변수 설정](#환경-변수-설정)
5. [보안 가이드라인](#보안-가이드라인)
6. [성능 최적화](#성능-최적화)
7. [접근성 (a11y)](#접근성-a11y)
8. [모니터링 및 로깅](#모니터링-및-로깅)
9. [테스트 전략](#테스트-전략)
10. [CI/CD 파이프라인](#cicd-파이프라인)
11. [배포 전략](#배포-전략)
12. [프로젝트 초기화 가이드](#프로젝트-초기화-가이드)

---

## 기술 스택 상세

### Frontend (Web)
| 기술 | 버전 | 용도 |
|------|------|------|
| React | ^18.2.0 | UI 라이브러리 |
| Vite | ^5.0.0 | 빌드 도구 |
| TypeScript | ^5.3.0 | 타입 안정성 |
| TanStack Query | ^5.0.0 | 서버 상태 관리 |
| React Router | ^6.20.0 | 라우팅 |
| Shadcn/ui | latest | UI 컴포넌트 |
| Tailwind CSS | ^3.4.0 | 스타일링 |
| @supabase/supabase-js | ^2.39.0 | Supabase 클라이언트 |
| React Hook Form | ^7.49.0 | 폼 관리 |
| Zod | ^3.22.0 | 스키마 검증 |
| date-fns | ^3.0.0 | 날짜 처리 |
| React Error Boundary | ^4.0.0 | 에러 처리 |
| React Helmet Async | ^2.0.0 | SEO 메타 관리 |

### Android
| 기술 | 버전 | 용도 |
|------|------|------|
| Kotlin | 1.9.20+ | 프로그래밍 언어 |
| Jetpack Compose | 1.5.0+ | UI 프레임워크 |
| Room | 2.6.0 | 로컬 데이터베이스 |
| Ktor Client | 2.3.0 | HTTP 클라이언트 |
| Kotlinx Serialization | 1.6.0 | JSON 직렬화 |
| Hilt | 2.48 | 의존성 주입 |
| Navigation Compose | 2.7.0 | 네비게이션 |
| Material 3 | 1.1.0 | Material Design |
| Coroutines | 1.7.0 | 비동기 처리 |
| DataStore | 1.0.0 | 설정 저장 |

### Backend (Supabase)
- PostgreSQL 15
- Row Level Security (RLS)
- Supabase Auth (OAuth 지원)
- Supabase Storage (향후 확장)
- Edge Functions (선택적)

### DevOps & Tools
- **Git**: 버전 관리
- **ESLint**: 코드 품질 (Web)
- **Prettier**: 코드 포맷팅
- **Husky**: Git hooks
- **lint-staged**: 커밋 전 린트
- **Vitest**: 단위 테스트 (Web)
- **Playwright**: E2E 테스트 (Web)
- **JUnit 5**: Android 테스트
- **GitHub Actions**: CI/CD
- **Vercel**: Web 배포
- **Google Play Console**: Android 배포

---

## 프로젝트 구조

### 전체 구조
```
MiniTodo/
├── web/                    # React Web 애플리케이션
│   ├── public/
│   ├── src/
│   │   ├── api/           # Supabase API 클라이언트
│   │   ├── components/    # 재사용 가능한 컴포넌트
│   │   ├── features/      # 기능별 모듈
│   │   ├── hooks/         # 커스텀 훅
│   │   ├── lib/           # 유틸리티 함수
│   │   ├── pages/         # 페이지 컴포넌트
│   │   ├── stores/        # 전역 상태 (Zustand, 선택적)
│   │   ├── types/         # TypeScript 타입 정의
│   │   └── utils/         # 헬퍼 함수
│   ├── .env.example
│   ├── package.json
│   ├── tsconfig.json
│   ├── vite.config.ts
│   └── tailwind.config.js
│
├── android/                # Android 애플리케이션
│   ├── app/
│   │   ├── src/
│   │   │   ├── main/
│   │   │   │   ├── java/com/minitodo/
│   │   │   │   │   ├── data/        # 데이터 레이어
│   │   │   │   │   │   ├── local/   # Room DB
│   │   │   │   │   │   ├── remote/  # Supabase API
│   │   │   │   │   │   └── repository/
│   │   │   │   │   ├── domain/      # 비즈니스 로직
│   │   │   │   │   ├── ui/          # Compose UI
│   │   │   │   │   │   ├── components/
│   │   │   │   │   │   ├── screens/
│   │   │   │   │   │   └── navigation/
│   │   │   │   │   └── di/          # Hilt 모듈
│   │   │   │   └── res/
│   │   │   └── test/
│   │   └── build.gradle.kts
│   └── settings.gradle.kts
│
├── supabase/               # Supabase 설정
│   ├── migrations/         # SQL 마이그레이션
│   ├── functions/          # Edge Functions (선택적)
│   └── seed.sql            # 초기 데이터
│
├── docs/                   # 문서
│   ├── API.md
│   ├── DEPLOYMENT.md
│   └── CONTRIBUTING.md
│
├── .github/
│   └── workflows/
│       ├── web-ci.yml
│       └── android-ci.yml
│
├── .gitignore
├── README.md
└── todoist_mvp_spec.md
```

### Web 상세 구조
```
web/src/
├── api/
│   ├── supabase.ts        # Supabase 클라이언트 초기화
│   ├── todos.ts           # Todo API 함수
│   └── projects.ts        # Project API 함수
│
├── components/
│   ├── ui/                # Shadcn/ui 컴포넌트
│   ├── TodoCard.tsx
│   ├── TodoForm.tsx
│   ├── ProjectSelector.tsx
│   └── PriorityBadge.tsx
│
├── features/
│   ├── todos/
│   │   ├── components/
│   │   ├── hooks/
│   │   └── types.ts
│   └── projects/
│       ├── components/
│       ├── hooks/
│       └── types.ts
│
├── hooks/
│   ├── useTodos.ts
│   ├── useProjects.ts
│   └── useAuth.ts
│
├── lib/
│   ├── utils.ts           # cn() 유틸리티
│   └── constants.ts
│
├── pages/
│   ├── Dashboard.tsx
│   ├── Today.tsx
│   ├── Projects.tsx
│   └── Settings.tsx
│
├── types/
│   ├── todo.ts
│   ├── project.ts
│   └── supabase.ts        # Supabase 타입 생성
│
└── App.tsx
```

### Android 상세 구조
```
android/app/src/main/java/com/minitodo/
├── data/
│   ├── local/
│   │   ├── database/
│   │   │   └── TodoDatabase.kt
│   │   ├── dao/
│   │   │   ├── TodoDao.kt
│   │   │   └── ProjectDao.kt
│   │   └── entity/
│   │       ├── TodoEntity.kt
│   │       └── ProjectEntity.kt
│   ├── remote/
│   │   ├── api/
│   │   │   └── SupabaseApi.kt
│   │   └── dto/
│   │       ├── TodoDto.kt
│   │       └── ProjectDto.kt
│   └── repository/
│       ├── TodoRepository.kt
│       └── ProjectRepository.kt
│
├── domain/
│   ├── model/
│   │   ├── Todo.kt
│   │   └── Project.kt
│   └── usecase/
│       ├── GetTodosUseCase.kt
│       └── SyncTodosUseCase.kt
│
├── ui/
│   ├── components/
│   │   ├── TodoCard.kt
│   │   └── PriorityBadge.kt
│   ├── screens/
│   │   ├── home/
│   │   ├── today/
│   │   ├── projects/
│   │   └── settings/
│   └── navigation/
│       └── MainNavigation.kt
│
└── di/
    └── AppModule.kt
```

---

## 의존성 관리

### Web (package.json)
```json
{
  "name": "minitodo-web",
  "version": "0.1.0",
  "type": "module",
  "scripts": {
    "dev": "vite",
    "build": "tsc && vite build",
    "preview": "vite preview",
    "lint": "eslint . --ext ts,tsx --report-unused-disable-directives --max-warnings 0",
    "format": "prettier --write \"src/**/*.{ts,tsx,json,css}\"",
    "test": "vitest",
    "test:e2e": "playwright test",
    "type-check": "tsc --noEmit"
  },
  "dependencies": {
    "react": "^18.2.0",
    "react-dom": "^18.2.0",
    "react-router-dom": "^6.20.0",
    "@tanstack/react-query": "^5.17.0",
    "@supabase/supabase-js": "^2.39.0",
    "react-hook-form": "^7.49.0",
    "@hookform/resolvers": "^3.3.0",
    "zod": "^3.22.4",
    "date-fns": "^3.0.0",
    "clsx": "^2.1.0",
    "tailwind-merge": "^2.2.0",
    "lucide-react": "^0.303.0",
    "react-error-boundary": "^4.0.0",
    "react-helmet-async": "^2.0.0"
  },
  "devDependencies": {
    "@types/react": "^18.2.43",
    "@types/react-dom": "^18.2.17",
    "@typescript-eslint/eslint-plugin": "^6.14.0",
    "@typescript-eslint/parser": "^6.14.0",
    "@vitejs/plugin-react": "^4.2.1",
    "typescript": "^5.3.3",
    "vite": "^5.0.8",
    "tailwindcss": "^3.4.0",
    "postcss": "^8.4.32",
    "autoprefixer": "^10.4.16",
    "eslint": "^8.55.0",
    "eslint-plugin-react-hooks": "^4.6.0",
    "eslint-plugin-react-refresh": "^0.4.5",
    "prettier": "^3.1.1",
    "prettier-plugin-tailwindcss": "^0.5.9",
    "husky": "^8.0.3",
    "lint-staged": "^15.2.0",
    "vitest": "^1.1.0",
    "@testing-library/react": "^14.1.2",
    "@testing-library/jest-dom": "^6.1.5",
    "@playwright/test": "^1.40.0"
  }
}
```

### Android (build.gradle.kts)
```kotlin
dependencies {
    // Core
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.6.2")
    implementation("androidx.activity:activity-compose:1.8.2")
    
    // Compose
    implementation(platform("androidx.compose:compose-bom:2024.01.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.navigation:navigation-compose:2.7.6")
    
    // Room
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    kapt("androidx.room:room-compiler:2.6.1")
    
    // Network
    implementation("io.ktor:ktor-client-core:2.3.7")
    implementation("io.ktor:ktor-client-android:2.3.7")
    implementation("io.ktor:ktor-client-content-negotiation:2.3.7")
    implementation("io.ktor:ktor-serialization-kotlinx-json:2.3.7")
    
    // Dependency Injection
    implementation("com.google.dagger:hilt-android:2.48")
    kapt("com.google.dagger:hilt-compiler:2.48")
    implementation("androidx.hilt:hilt-navigation-compose:1.1.0")
    
    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
    
    // DataStore
    implementation("androidx.datastore:datastore-preferences:1.0.0")
    
    // Testing
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
    androidTestImplementation(platform("androidx.compose:compose-bom:2024.01.00"))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
```

---

## 환경 변수 설정

### Web (.env.example)
```env
# Supabase
VITE_SUPABASE_URL=https://your-project.supabase.co
VITE_SUPABASE_ANON_KEY=your-anon-key

# Environment
VITE_APP_ENV=development
VITE_APP_VERSION=0.1.0

# Analytics (선택적)
VITE_GA_MEASUREMENT_ID=
VITE_SENTRY_DSN=
```

### Android (local.properties)
```properties
# Supabase
SUPABASE_URL=https://your-project.supabase.co
SUPABASE_ANON_KEY=your-anon-key

# Build
KEYSTORE_PATH=../keystore/minitodo.jks
KEYSTORE_PASSWORD=your-keystore-password
KEY_ALIAS=minitodo
KEY_PASSWORD=your-key-password
```

### Supabase 환경 변수
Supabase Dashboard에서 설정:
- `SUPABASE_URL`: 프로젝트 URL
- `SUPABASE_ANON_KEY`: 공개 키 (클라이언트용)
- `SUPABASE_SERVICE_ROLE_KEY`: 서비스 키 (서버 전용, 절대 노출 금지)

---

## 보안 가이드라인

### 1. Supabase RLS (Row Level Security)
모든 테이블에 RLS 활성화 및 정책 설정 (todoist_mvp_spec.md 참조)

### 2. 환경 변수 보안
- ✅ `.env` 파일은 `.gitignore`에 추가
- ✅ 공개 키만 클라이언트에 노출
- ✅ 서비스 키는 서버/Edge Functions에서만 사용
- ✅ Android의 경우 BuildConfig에 환경 변수 주입

### 3. 인증 보안
```typescript
// Web: Supabase Auth 사용
const { data: { session } } = await supabase.auth.getSession();

// Android: Secure Storage 사용
val encryptedPrefs = EncryptedSharedPreferences.create(
    context,
    "auth_prefs",
    MasterKey.Builder(context).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build(),
    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
)
```

### 4. API 보안
- ✅ 모든 API 요청에 인증 토큰 포함
- ✅ CORS 설정 (Supabase Dashboard)
- ✅ Rate Limiting (Supabase 기본 제공)
- ✅ 입력 검증 (Zod 스키마)

### 5. 데이터 암호화
- ✅ HTTPS만 사용
- ✅ 민감 정보는 암호화 저장
- ✅ Android: EncryptedSharedPreferences 사용

### 6. 의존성 보안
```bash
# Web: 정기적 보안 감사
npm audit
npm audit fix

# Android: Gradle Dependency Check
./gradlew dependencyUpdates
```

---

## 성능 최적화

### Web 최적화
1. **코드 스플리팅**
```typescript
// React.lazy 사용
const Today = lazy(() => import('./pages/Today'));
const Projects = lazy(() => import('./pages/Projects'));
```

2. **이미지 최적화**
- WebP 포맷 사용
- Vite 이미지 플러그인 활용

3. **캐싱 전략**
```typescript
// TanStack Query 캐싱
const { data } = useQuery({
  queryKey: ['todos'],
  queryFn: fetchTodos,
  staleTime: 5 * 60 * 1000, // 5분
  cacheTime: 10 * 60 * 1000, // 10분
});
```

4. **번들 최적화**
```typescript
// vite.config.ts
export default defineConfig({
  build: {
    rollupOptions: {
      output: {
        manualChunks: {
          vendor: ['react', 'react-dom'],
          router: ['react-router-dom'],
          query: ['@tanstack/react-query'],
        },
      },
    },
  },
});
```

5. **성능 모니터링**
- Lighthouse CI 통합
- Web Vitals 측정
- React DevTools Profiler 활용

### Android 최적화
1. **이미지 최적화**
- Vector Drawable 우선 사용
- Glide/Coil로 이미지 로딩

2. **데이터베이스 최적화**
```kotlin
// Room 인덱스 추가
@Index(value = ["user_id", "is_completed"])
@Entity(tableName = "todos")
data class TodoEntity(...)
```

3. **네트워크 최적화**
- OkHttp 캐싱
- Retrofit 인터셉터로 요청 최적화

4. **메모리 최적화**
- LazyColumn 사용
- 이미지 메모리 캐싱 제한

5. **배터리 최적화**
- WorkManager로 백그라운드 작업 스케줄링
- JobScheduler 활용

---

## 접근성 (a11y)

### Web 접근성
1. **ARIA 레이블**
```tsx
<button aria-label="할 일 완료">
  <CheckIcon />
</button>
```

2. **키보드 네비게이션**
- 모든 인터랙티브 요소에 키보드 접근 가능
- Tab 순서 논리적 구성

3. **색상 대비**
- WCAG AA 기준 준수 (4.5:1)
- Tailwind 색상 팔레트 검증

4. **스크린 리더 지원**
```tsx
<div role="status" aria-live="polite">
  {message}
</div>
```

5. **접근성 테스트**
```bash
# axe-core 사용
npm install --save-dev @axe-core/react
```

### Android 접근성
1. **Content Description**
```kotlin
Icon(
    imageVector = Icons.Default.Add,
    contentDescription = "할 일 추가"
)
```

2. **TalkBack 지원**
- 모든 UI 요소에 의미 있는 설명 추가
- 접근성 트리 구조 최적화

3. **색상 대비**
- Material Design 접근성 가이드 준수

4. **폰트 크기**
- sp 단위 사용
- 사용자 설정 폰트 크기 반영

---

## 모니터링 및 로깅

### Web 모니터링
1. **에러 추적 (Sentry)**
```typescript
// sentry.ts
import * as Sentry from "@sentry/react";

Sentry.init({
  dsn: import.meta.env.VITE_SENTRY_DSN,
  environment: import.meta.env.VITE_APP_ENV,
  integrations: [new Sentry.BrowserTracing()],
  tracesSampleRate: 1.0,
});
```

2. **성능 모니터링**
- Web Vitals 측정
- Custom Performance Metrics

3. **사용자 분석 (선택적)**
- Google Analytics 4
- Mixpanel

4. **로깅**
```typescript
// lib/logger.ts
const logger = {
  error: (message: string, error?: Error) => {
    console.error(message, error);
    Sentry.captureException(error);
  },
  info: (message: string) => console.info(message),
};
```

### Android 모니터링
1. **에러 추적 (Sentry)**
```kotlin
SentryAndroid.init(context) { options ->
    options.dsn = BuildConfig.SENTRY_DSN
    options.environment = BuildConfig.BUILD_TYPE
}
```

2. **크래시 리포팅**
- Firebase Crashlytics 통합

3. **성능 모니터링**
- Firebase Performance Monitoring

4. **로깅**
```kotlin
// Timber 사용
Timber.plant(Timber.DebugTree())
Timber.e(exception, "Error message")
```

---

## 테스트 전략

### Web 테스트
1. **단위 테스트 (Vitest)**
```typescript
// __tests__/TodoCard.test.tsx
import { render, screen } from '@testing-library/react';
import { TodoCard } from '../components/TodoCard';

test('renders todo title', () => {
  render(<TodoCard todo={mockTodo} />);
  expect(screen.getByText('Test Todo')).toBeInTheDocument();
});
```

2. **통합 테스트**
- React Query 테스트
- API 모킹

3. **E2E 테스트 (Playwright)**
```typescript
// e2e/todo.spec.ts
test('create todo', async ({ page }) => {
  await page.goto('/');
  await page.click('button[aria-label="할 일 추가"]');
  await page.fill('input[name="title"]', 'New Todo');
  await page.click('button[type="submit"]');
  await expect(page.locator('text=New Todo')).toBeVisible();
});
```

### Android 테스트
1. **단위 테스트 (JUnit)**
```kotlin
@Test
fun `todo completion updates correctly`() {
    val todo = Todo(id = "1", title = "Test", isCompleted = false)
    val completed = todo.copy(isCompleted = true)
    assertEquals(true, completed.isCompleted)
}
```

2. **UI 테스트 (Compose)**
```kotlin
@Test
fun todoCard_displaysTitle() {
    composeTestRule.setContent {
        TodoCard(todo = mockTodo)
    }
    composeTestRule.onNodeWithText("Test Todo").assertIsDisplayed()
}
```

3. **통합 테스트**
- Repository 테스트
- API 모킹

---

## CI/CD 파이프라인

### GitHub Actions 워크플로우

#### Web CI (.github/workflows/web-ci.yml)
```yaml
name: Web CI

on:
  push:
    branches: [main, develop]
  pull_request:
    branches: [main, develop]

jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-node@v4
        with:
          node-version: '20'
      - run: npm ci
      - run: npm run lint
      - run: npm run type-check
      - run: npm run test
      - run: npm run build

  e2e:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-node@v4
      - run: npm ci
      - run: npx playwright install --with-deps
      - run: npm run test:e2e
```

#### Android CI (.github/workflows/android-ci.yml)
```yaml
name: Android CI

on:
  push:
    branches: [main, develop]
  pull_request:
    branches: [main, develop]

jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          java-version: '17'
      - run: cd android && ./gradlew test
      - run: cd android && ./gradlew lint
```

### 배포 자동화
- **Web**: Vercel 자동 배포 (GitHub 연동)
- **Android**: GitHub Actions로 APK/AAB 빌드 후 Play Store 업로드

---

## 배포 전략

### Web 배포 (Vercel)
1. **프로젝트 연결**
   - Vercel Dashboard에서 GitHub 저장소 연결
   - 환경 변수 설정

2. **빌드 설정**
```json
// vercel.json
{
  "buildCommand": "npm run build",
  "outputDirectory": "dist",
  "framework": "vite",
  "rewrites": [
    { "source": "/(.*)", "destination": "/index.html" }
  ]
}
```

3. **도메인 설정**
   - 커스텀 도메인 연결
   - SSL 인증서 자동 발급

### Android 배포 (Google Play)
1. **앱 서명**
```bash
# 키스토어 생성
keytool -genkey -v -keystore minitodo.jks \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -alias minitodo
```

2. **빌드 설정**
```kotlin
// app/build.gradle.kts
android {
    signingConfigs {
        create("release") {
            storeFile = file("../keystore/minitodo.jks")
            storePassword = System.getenv("KEYSTORE_PASSWORD")
            keyAlias = "minitodo"
            keyPassword = System.getenv("KEY_PASSWORD")
        }
    }
    buildTypes {
        getByName("release") {
            signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
    }
}
```

3. **Play Console 설정**
   - 앱 정보 입력
   - 스크린샷 업로드
   - 개인정보처리방침 작성
   - 출시 트랙 설정 (Internal → Alpha → Beta → Production)

### Supabase 배포
1. **마이그레이션 실행**
```bash
supabase db push
```

2. **RLS 정책 확인**
```sql
-- 정책 확인
SELECT * FROM pg_policies WHERE tablename = 'todos';
```

---

## 프로젝트 초기화 가이드

### 1. 저장소 초기화
```bash
# Git 저장소 초기화
git init
git branch -M main

# .gitignore 생성
cat > .gitignore << EOF
# Dependencies
node_modules/
.gradle/
build/

# Environment
.env
.env.local
local.properties

# IDE
.idea/
.vscode/
*.iml

# OS
.DS_Store
Thumbs.db

# Logs
*.log
npm-debug.log*

# Build
dist/
*.apk
*.aab
EOF
```

### 2. Web 프로젝트 초기화
```bash
# Vite + React + TypeScript 프로젝트 생성
cd web
npm create vite@latest . -- --template react-ts

# 의존성 설치
npm install

# 추가 패키지 설치
npm install react-router-dom @tanstack/react-query @supabase/supabase-js \
  react-hook-form @hookform/resolvers zod date-fns clsx tailwind-merge \
  lucide-react react-error-boundary react-helmet-async

# 개발 도구 설치
npm install -D @typescript-eslint/eslint-plugin @typescript-eslint/parser \
  eslint-plugin-react-hooks eslint-plugin-react-refresh prettier \
  prettier-plugin-tailwindcss husky lint-staged vitest @testing-library/react \
  @testing-library/jest-dom @playwright/test

# Tailwind CSS 설정
npm install -D tailwindcss postcss autoprefixer
npx tailwindcss init -p

# Shadcn/ui 초기화
npx shadcn-ui@latest init
```

### 3. Android 프로젝트 초기화
```bash
# Android Studio에서 새 프로젝트 생성
# - Template: Empty Activity
# - Language: Kotlin
# - Minimum SDK: 24 (Android 7.0)
# - Build configuration: Kotlin DSL

# 또는 명령줄에서
cd android
# build.gradle.kts 파일 수정 (의존성 추가)
```

### 4. Supabase 설정
```bash
# Supabase CLI 설치
npm install -g supabase

# Supabase 프로젝트 초기화
supabase init

# 로컬 개발 환경 시작 (선택적)
supabase start

# 마이그레이션 파일 생성
supabase migration new create_todos_and_projects
```

### 5. 환경 변수 설정
```bash
# Web
cd web
cp .env.example .env
# .env 파일 편집하여 Supabase 키 입력

# Android
cd android
# local.properties 파일 생성 및 편집
```

### 6. Git Hooks 설정
```bash
# Husky 초기화
cd web
npx husky install
npx husky add .husky/pre-commit "npx lint-staged"
npx husky add .husky/commit-msg "npx commitlint --edit \$1"

# lint-staged 설정 (.lintstagedrc.json)
cat > .lintstagedrc.json << EOF
{
  "*.{ts,tsx}": ["eslint --fix", "prettier --write"],
  "*.{json,css,md}": ["prettier --write"]
}
EOF
```

### 7. 초기 파일 생성

#### Web 기본 파일
- `src/main.tsx`: 앱 진입점
- `src/App.tsx`: 라우터 설정
- `src/api/supabase.ts`: Supabase 클라이언트
- `src/lib/utils.ts`: 유틸리티 함수

#### Android 기본 파일
- `MainActivity.kt`: 메인 액티비티
- `AppModule.kt`: Hilt 모듈
- `TodoDatabase.kt`: Room 데이터베이스
- `SupabaseApi.kt`: API 클라이언트

### 8. Supabase 데이터베이스 설정
```sql
-- migrations/001_create_tables.sql
-- todos 테이블 생성
CREATE TABLE todos (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
  title TEXT NOT NULL,
  description TEXT,
  project_id UUID REFERENCES projects(id) ON DELETE SET NULL,
  priority INTEGER DEFAULT 1 CHECK (priority BETWEEN 1 AND 3),
  due_date DATE,
  is_completed BOOLEAN DEFAULT FALSE,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

-- projects 테이블 생성
CREATE TABLE projects (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
  name TEXT NOT NULL,
  color TEXT DEFAULT '#3B82F6',
  created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

-- 인덱스 생성
CREATE INDEX idx_todos_user_id ON todos(user_id);
CREATE INDEX idx_todos_project_id ON todos(project_id);
CREATE INDEX idx_todos_due_date ON todos(due_date);
CREATE INDEX idx_projects_user_id ON projects(user_id);

-- RLS 활성화
ALTER TABLE todos ENABLE ROW LEVEL SECURITY;
ALTER TABLE projects ENABLE ROW LEVEL SECURITY;

-- RLS 정책 (todoist_mvp_spec.md 참조)
-- ... 정책 SQL ...
```

### 9. 초기 커밋
```bash
git add .
git commit -m "chore: 프로젝트 초기 설정

- Web (React + Vite + TypeScript) 프로젝트 생성
- Android 프로젝트 구조 설정
- Supabase 마이그레이션 파일 생성
- 개발 환경 설정 완료"
```

---

## 추가 리소스

### 문서
- [React 공식 문서](https://react.dev)
- [Vite 가이드](https://vitejs.dev/guide/)
- [TanStack Query 문서](https://tanstack.com/query/latest)
- [Supabase 문서](https://supabase.com/docs)
- [Jetpack Compose 가이드](https://developer.android.com/jetpack/compose)
- [Material Design 3](https://m3.material.io/)

### 도구
- [Shadcn/ui 컴포넌트](https://ui.shadcn.com)
- [Lucide Icons](https://lucide.dev)
- [Tailwind CSS](https://tailwindcss.com)

---

## 체크리스트

### 프로젝트 초기화 체크리스트
- [ ] Git 저장소 초기화
- [ ] Web 프로젝트 생성 및 의존성 설치
- [ ] Android 프로젝트 생성 및 의존성 설정
- [ ] Supabase 프로젝트 생성 및 마이그레이션 실행
- [ ] 환경 변수 설정
- [ ] RLS 정책 적용
- [ ] 기본 컴포넌트 구조 생성
- [ ] Git hooks 설정
- [ ] CI/CD 파이프라인 설정
- [ ] 문서 작성 완료

### 개발 전 체크리스트
- [ ] 코드 스타일 가이드 설정 (ESLint, Prettier)
- [ ] 타입 정의 완료
- [ ] API 클라이언트 구현
- [ ] 기본 라우팅 설정
- [ ] 인증 플로우 구현
- [ ] 에러 처리 설정

### 배포 전 체크리스트
- [ ] 모든 테스트 통과
- [ ] 성능 최적화 완료
- [ ] 접근성 검증 완료
- [ ] 보안 검토 완료
- [ ] 환경 변수 프로덕션 설정
- [ ] 모니터링 도구 연동
- [ ] 문서 업데이트

---

이 문서를 기반으로 프로젝트를 초기화할 준비가 되었습니다. 각 섹션의 지침을 따라 단계별로 진행하시면 됩니다.

