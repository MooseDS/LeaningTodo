# Todoist 벤치마킹 MVP 개발 문서 (Draft)

## 1. 프로젝트 개요
### 📌 프로젝트명
**Minimal Todo (Todoist Benchmark MVP)**

### 🎯 목표
- Todoist 핵심 기능만 구현한 MVP 개발
- 프론트엔드(Web) + Android App 동시 개발
- Cursor AI를 활용해 개발 속도 향상
- 개인 개발자가 4~6주 내 출시 가능한 구조로 설계

---

## 2. 타깃 사용자
- 가볍고 빠른 할 일 관리 앱을 원하는 개인 사용자
- 직관적 UI/UX를 선호하는 생산성 도구 사용자
- 로그인 없이 빠르게 기록하고, 필요 시 계정 연동까지 원하는 사용자

---

## 3. 주요 기능 정의 (MVP 기준)
### 필수 기능 (Core)
- ✔️ Todo 생성 / 조회 / 수정 / 삭제 (CRUD)
- ✔️ 프로젝트(Project) 카테고리 관리
- ✔️ 중요도 설정 (1~3 단계)
- ✔️ 오늘 할 일 보기 (Today View)
- ✔️ 전체 할 일 보기
- ✔️ 기초 통계 (완료 개수)

### 선택 기능 (2차 업데이트)
- 🔄 동기화(Sync) — Web ↔ Android
- 🔔 푸시 알림 (Android)
- 👤 사용자 계정 (Google OAuth)
- 🏷 라벨(Label) 기능
- 📆 반복 일정

---

## 4. 기술 스택
### Frontend (Web)
- **React + Vite** (빠른 빌드)
- **TanStack Query** (상태 관리 + 캐싱)
- **Shadcn/ui, Tailwind CSS** (UI 스타일링)
- **Supabase JS SDK** (DB + Auth)
- 배포: **Vercel**

### Android
- **Kotlin + Jetpack Compose**
- **Room** (Local DB)
- **Retrofit(or Ktor)** + **Supabase REST API**
- 배포: **Google Play Console**

### Backend
- Supabase
  - PostgreSQL
  - Row Level Security
  - Edge Functions(optional)

---

## 5. 데이터 모델 설계
### 📌 todos
| 필드 | 타입 | 설명 |
|------|------|------|
| id | uuid | 기본키 |
| user_id | uuid | 사용자 식별자 |
| title | text | 할 일 제목 |
| description | text | 설명 |
| project_id | uuid | 프로젝트 ID |
| priority | int | 1~3 단계 |
| due_date | date | 마감 날짜 |
| is_completed | boolean | 완료 여부 |
| created_at | timestamp | 생성 시간 |

### 📌 projects
| 필드 | 타입 | 설명 |
|------|------|------|
| id | uuid | 기본키 |
| user_id | uuid | 사용자 식별자 |
| name | text | 프로젝트명 |
| color | text | 색상 hex |
| created_at | timestamp | 생성 시간 |

---

## 6. API 구조 (Supabase 기준)
### GET /todos
- 필터: user_id, project_id, is_completed, due_date

### POST /todos
```
{
  "title": "string",
  "priority": 1,
  "project_id": "uuid"
}
```

### PATCH /todos/:id
- todo 내용 업데이트

### DELETE /todos/:id
- todo 삭제

---

## 7. UI/UX 페이지 구성
### Web UI
- ▶️ 메인 대시보드
- 📅 Today View
- 📁 프로젝트 목록
- ➕ 할 일 생성 모달
- ⚙️ 설정 페이지(선택)

### Android UI (Jetpack Compose)
- Bottom Navigation
  - Home
  - Today
  - Projects
  - Settings
- Floating Action Button
- Todo Editor Bottom Sheet

---

## 8. 개발 일정 로드맵 (4~6주)
### Week 1 — 설계 & 기본 구조
- 프로젝트 세팅(React / Compose)
- DB 모델링 (Supabase)
- Todo CRUD API 완료

### Week 2 — Web 우선 구현
- Today View
- 프로젝트 관리
- 통계 UI
- 반응형 디자인

### Week 3 — Android 개발
- Compose Navigation
- 로컬 Room DB
- Todo CRUD
- Web과 UI 통일감 유지

### Week 4 — 동기화 및 버그 수정
- Supabase Sync 연동
- Android ↔ Web 데이터 구조 정리
- QA, 버그 수정

### Week 5~6 — 배포 & 마케팅
- Web: Vercel 배포
- Android: Play Store 출시
- 랜딩 페이지 제작

---

## 9. Cursor AI 적용 전략
### Web 개발 자동화 포인트
- 컴포넌트 생성
- Supabase API 작성
- 커스텀 훅 생성
- UI 템플릿 자동 작성

### Android 자동화 포인트
- Compose UI 레이아웃
- Room DAO/Entity 자동 생성
- Retrofit(Supabase API) 자동 구현

### 문서 자동화
- ERD 다이어그램 생성
- API 명세 자동 정리
- 릴리즈 노트 자동 작성

---

## 10. 향후 확장 기능
- 캘린더 뷰(Calendar)
- 팀 협업 기능
- Todo 공유 링크
- AI 기반 Smart Todo 생성
- AI Inbox — 자연어 입력 → Todo 자동 변환

---

## 10.1 Supabase RLS 정책 문서
Supabase는 데이터베이스 자체가 API로 노출되는 구조이기 때문에, Todoist와 같은 개인 데이터 기반 서비스에서는 RLS(Row Level Security) 정책이 필수입니다. 아래는 이 프로젝트에 필요한 RLS 기본 정책입니다.

### 🔐 RLS 활성화
각 테이블에 다음 명령을 적용합니다:
```sql
ALTER TABLE todos ENABLE ROW LEVEL SECURITY;
ALTER TABLE projects ENABLE ROW LEVEL SECURITY;
```

### 📌 기본 정책: 사용자 소유 데이터만 접근
#### todos 테이블
```sql
CREATE POLICY "Select own todos" ON todos
FOR SELECT USING (user_id = auth.uid());

CREATE POLICY "Insert own todos" ON todos
FOR INSERT WITH CHECK (user_id = auth.uid());

CREATE POLICY "Update own todos" ON todos
FOR UPDATE USING (user_id = auth.uid());

CREATE POLICY "Delete own todos" ON todos
FOR DELETE USING (user_id = auth.uid());
```

#### projects 테이블
```sql
CREATE POLICY "Select own projects" ON projects
FOR SELECT USING (user_id = auth.uid());

CREATE POLICY "Insert own projects" ON projects
FOR INSERT WITH CHECK (user_id = auth.uid());

CREATE POLICY "Update own projects" ON projects
FOR UPDATE USING (user_id = auth.uid());

CREATE POLICY "Delete own projects" ON projects
FOR DELETE USING (user_id = auth.uid());
```

### 🔑 서비스 역할(Service Role) 정책
Edge Functions 또는 서버 작업에서 사용되는 서비스 키는 모든 row 접근이 가능하도록 허용됩니다.
```sql
-- service_role은 모든 작업 가능 (기본 설정)
```

---

## 11. 결론
이 문서는 Cursor AI를 활용하여 빠르게 Todoist 스타일 MVP를 개발하기 위한 기초 설계 문서입니다.
웹/안드로이드 개발자가 동시에 개발하기 쉽게 구조화되어 있으며, 1인 개발자 기준으로 무리 없는 범위를 고려했습니다.

필요하면 기능 상세, 와이어프레임, 아키텍처 다이어그램도 추가해드릴게요!

