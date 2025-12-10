아래는 요청하신 내용을 **Markdown 형식으로 정리한 버전**입니다.

---

# 📦 package.json 구성 요소 설명 (Markdown 버전)

## ## 📚 Dependencies (실행 시 필요한 라이브러리)

---

## 🎨 Radix UI (@radix-ui/react-…)

접근성(A11y) 기반의 React UI Primitive component 모음.

사용된 컴포넌트:

- Accordion – 아코디언 UI

- Alert Dialog – 확인/취소 알림 모달

- Aspect Ratio – 비율 고정된 박스

- Avatar – 프로필 이미지

- Checkbox / Switch / Radio Group / Slider / Toggle – 폼 요소들

- Collapsible – 펼치기/접기

- Context Menu / Dropdown Menu / Menubar / Navigation Menu – 메뉴 UI

- Dialog / Popover / Tooltip / Hover Card – 팝업/도움말 UI

- Label / Separator / Tabs / Scroll Area / Select / Progress / Toggle Group / Slot

> 대부분 shadcn/ui 내부 구성 요소로 사용됨.

---

## 🛠 데이터 / 폼 / 상태 관리

### **@supabase/supabase-js**

Supabase(인증·DB·스토리지) 클라이언트 SDK

### **@tanstack/react-query**

서버 상태 관리 라이브러리
Fetch 데이터 캐싱, 자동 refetch, 로딩/에러 관리 최적화

### **react-hook-form**

폼 상태 관리 라이브러리

### **@hookform/resolvers**

zod 등 Validator와 react-hook-form 연결

### **zod**

타입 안전한 유효성 검사 스키마

---

## 🎨 UI/UX 컴포넌트 & 유틸

### **lucide-react**

Feather 기반 React 아이콘

### **next-themes**

다크/라이트 모드 테마 전환

### **embla-carousel-react**

터치 슬라이더/캐러셀

### **react-day-picker**

달력 컴포넌트

### **react-error-boundary**

Error Boundary 구성

### **react-helmet-async**

HTML head 관리(meta/title)

### **react-router-dom**

SPA 라우팅

### **react-resizable-panels**

드래그 기반 패널 사이즈 조절

### **recharts**

React 차트 라이브러리

### **sonner**

모던 Toast UI

### **vaul**

Drawer/Modal UI (Radix 기반)

### **cmdk**

Command Palette (Cmd + K UI)

### **input-otp**

OTP(인증번호) 입력 UI

---

## 🧰 CSS & Class 유틸

### **class-variance-authority (cva)**

디자인 시스템 기반 class 조합 관리 (shadcn/ui 핵심)

### **clsx**

조건부 className 간단 관리

### **tailwind-merge**

충돌 나는 tailwind 클래스 정리

### **date-fns**

날짜 처리 유틸

---

# ⚙️ Dev Dependencies (개발 전용)

---

## 🏗 빌드/번들링

### **vite**

초고속 개발 서버 + 번들러

### **@vitejs/plugin-react-swc**

SWC 기반 React 컴파일러

### **typescript**

TS 지원

---

## 🎨 스타일링 도구

* **tailwindcss**
* **postcss**
* **autoprefixer**
* **prettier**
* **prettier-plugin-tailwindcss**

---

## 🔍 코드 품질

* **eslint**
* **@typescript-eslint/**
* **eslint-plugin-react-hooks**
* **eslint-plugin-react-refresh**
* **husky**
* **lint-staged**

> 커밋 전 자동 lint & 포맷팅

---

## 🧪 테스트 도구

### **vitest**

Vite 기반 테스트 러너

### **@testing-library/react**

React 컴포넌트 테스트

### **@testing-library/jest-dom**

DOM Matcher 확장

### **@playwright/test**

E2E(브라우저 자동화) 테스트

---

# 📌 전체 요약

이 프로젝트는:

* **React + TypeScript + Vite**
* **shadcn/ui 스타일 (Radix UI 기반)**
* **Tailwind CSS**
* **React Query + RHF + Zod**
* **Supabase 백엔드**
* **Vitest + Playwright 테스트**
* **Prettier + ESLint + Husky로 품질관리**

구성을 갖춘 **모던 프론트엔드 앱**입니다.

---

필요하시면 이 패키지 구성으로:

* 아키텍처 다이어그램
* 불필요한 패키지 정리
* 핵심 라이브러리 사용 예제
* shadcn/ui 구조 설명

도 만들어드릴 수 있어요!
