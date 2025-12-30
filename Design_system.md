# Todoist Clone - Design System Specification

## 📱 Overview
이 문서는 Todoist 벤치마킹 Todo 앱의 디자인 시스템 명세서입니다. iOS/Android 네이티브 앱 개발 시 참고하세요.

---

## 🎨 Color Palette

### Brand Colors
```
Primary (Red)
- red-50:  #FEF2F2
- red-500: #EF4444  // Main brand color
- red-600: #DC2626

Accent Colors
- orange-600: #EA580C  // Priority 2
- blue-600:   #2563EB  // Priority 3
```

### Neutral Colors
```
- neutral-50:  #FAFAFA  // Background
- neutral-100: #F5F5F5  // Sidebar background
- neutral-200: #E5E5E5  // Borders
- neutral-300: #D4D4D4  // Input borders
- neutral-400: #A3A3A3  // Icons, placeholder
- neutral-500: #737373  // Secondary text
- neutral-600: #525252  // Secondary text (darker)
- neutral-700: #404040  // Body text
- neutral-900: #171717  // Headings
```

### Priority Colors
```
Priority 1 (Highest): #DC2626  // red-600
Priority 2 (High):    #EA580C  // orange-600
Priority 3 (Medium):  #2563EB  // blue-600
Priority 4 (None):    #6B7280  // gray-500
```

### Project Colors (12 Options)
```
Red:    #EF4444
Orange: #F97316
Amber:  #F59E0B
Lime:   #84CC16
Green:  #22C55E
Teal:   #14B8A6
Cyan:   #06B6D4
Blue:   #3B82F6
Indigo: #6366F1 (Default for Inbox)
Violet: #8B5CF6
Purple: #A855F7
Pink:   #EC4899
```

### Gradient Colors (Stats Panel)
```
Red Gradient:    from #FEF2F2 to #FEE2E2
Blue Gradient:   from #EFF6FF to #DBEAFE
Green Gradient:  from #F0FDF4 to #DCFCE7
Purple Gradient: from #FAF5FF to #F3E8FF
```

---

## 📝 Typography

### Font Family
```
Primary: System Default
- iOS: SF Pro / SF Pro Display
- Android: Roboto
- Web: system-ui, -apple-system, sans-serif
```

### Font Sizes & Weights
```
Heading 1 (h1)
- Size: 24px / 1.5rem
- Weight: 700 (Bold)
- Line Height: 32px / 2rem
- Usage: Page titles

Heading 2 (h2)
- Size: 20px / 1.25rem
- Weight: 700 (Bold)
- Line Height: 28px / 1.75rem
- Usage: Section titles, App name

Heading 3 (h3)
- Size: 16px / 1rem
- Weight: 600 (Semi-bold)
- Line Height: 24px / 1.5rem
- Usage: Subsection titles

Body (p)
- Size: 16px / 1rem
- Weight: 400 (Regular)
- Line Height: 24px / 1.5rem
- Usage: Todo titles, general text

Small Text (span)
- Size: 14px / 0.875rem
- Weight: 400 (Regular)
- Line Height: 20px / 1.25rem
- Usage: Metadata, secondary info

Button Text
- Size: 16px / 1rem
- Weight: 500 (Medium)
- Line Height: 24px / 1.5rem
```

---

## 📏 Spacing System

### Base Unit: 4px

### Spacing Scale
```
xs:  4px   (0.25rem)
sm:  8px   (0.5rem)
md:  12px  (0.75rem)
lg:  16px  (1rem)
xl:  24px  (1.5rem)
2xl: 32px  (2rem)
3xl: 48px  (3rem)
```

### Component Spacing
```
Card Padding:
- Mobile: 12px
- Desktop: 16px

List Item Gap: 4px

Section Margin Bottom:
- Mobile: 24px
- Desktop: 32px

Sidebar Padding: 24px

Content Area Padding:
- Mobile: 16px
- Desktop: 32px
```

---

## 🔲 Component Specifications

### 1. Sidebar
```
Width: 320px (fixed on desktop)
Background: #F5F5F5 (neutral-100)
Border: 1px solid #E5E5E5 (right)

Mobile Behavior:
- Hidden by default
- Slides in from left
- Overlay background: rgba(0, 0, 0, 0.5)
- Animation: 300ms ease-in-out

Logo Area:
- Logo size: 32px × 32px
- Background: #EF4444 (red-500)
- Border radius: 8px
- Icon color: #FFFFFF
- Gap from text: 8px
```

### 2. Navigation Items
```
Height: 40px
Padding: 8px 12px
Border radius: 8px
Gap between icon and text: 12px

States:
- Default: transparent, text #404040
- Hover: background #E5E5E5
- Active: background #FEF2F2, text #DC2626

Icon size: 20px × 20px
```

### 3. Project List Items
```
Height: 40px
Padding: 8px 12px
Border radius: 8px

Layout:
- Icon: Hash symbol (16px)
- Project name: flex-1
- Todo count: flex-shrink-0
- Delete button: 12px (visible on hover)

Delete button:
- Size: 24px × 24px
- Icon: 12px × 12px
- Hover: background rgba(0, 0, 0, 0.1)
```

### 4. Todo Item Card
```
Border: 1px solid #E5E5E5
Border radius: 8px
Background: #FFFFFF
Padding: 12px (mobile) / 16px (desktop)

Hover state:
- Border color: #D4D4D4

Layout:
- Checkbox: 20px × 20px
- Content: flex-1
- Actions: visible on hover (desktop) / always visible (mobile)

Checkbox colors by priority:
- Priority 1: #DC2626
- Priority 2: #EA580C
- Priority 3: #2563EB
- Priority 4: #A3A3A3
```

### 5. Todo Metadata
```
Font size: 14px
Color: #737373 (neutral-500)
Icon size: 16px (mobile) / 16px (desktop)
Gap between items: 12px

Items:
- Calendar icon + date
- Hash icon (project color) + project name
- Flag icon (priority color) + priority label
```

### 6. Add Todo Button
```
Height: 48px
Padding: 12px 16px
Border: 2px dashed #D4D4D4
Border radius: 8px
Background: transparent

Hover state:
- Border color: #FCA5A5 (red-300)
- Background: #FEF2F2 (red-50)
- Text color: #DC2626

Icon size: 20px × 20px
Gap from text: 8px
```

### 7. Input Fields
```
Height: 40px (mobile: 44px for better touch)
Padding: 8px 12px
Border: 1px solid #D4D4D4
Border radius: 8px
Font size: 16px

Focus state:
- Border: 2px solid #EF4444
- Outline: none

Textarea:
- Min height: 80px
- Resize: none
```

### 8. Buttons

Primary Button:
```
Height: 40px (mobile: 44px)
Padding: 8px 16px
Background: #EF4444
Color: #FFFFFF
Border radius: 8px
Font weight: 500

Hover: #DC2626
Active: #B91C1C
Disabled: opacity 0.5
```

Secondary Button:
```
Height: 40px (mobile: 44px)
Padding: 8px 16px
Background: transparent
Color: #525252
Border radius: 8px

Hover: background #F5F5F5
```

### 9. Stats Cards
```
Padding: 16px (mobile) / 24px (desktop)
Border radius: 12px
Background: gradient

Layout:
- Icon + Label: flex row, gap 12px
- Value: Large number below

Icon size: 24px × 24px

Card variants:
1. Completed: Red gradient
2. Active: Blue gradient
3. Completion rate: Green gradient
4. Total: Purple gradient
```

### 10. Modal / Bottom Sheet
```
Desktop:
- Max width: 672px (42rem)
- Max height: 90vh
- Border radius: 16px
- Shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.25)

Mobile:
- Bottom sheet style
- Border radius: 16px 16px 0 0
- Padding: 16px

Header:
- Height: 64px
- Padding: 16px 24px
- Border bottom: 1px solid #E5E5E5
```

---

## 🎯 Icons

### Icon Library
```
Recommended: lucide-icons or SF Symbols (iOS) / Material Icons (Android)

Used Icons:
- ListTodo (App logo)
- Calendar (Today, Due date)
- Inbox (All tasks)
- Hash (Projects)
- Plus (Add)
- Trash2 (Delete)
- Circle (Unchecked)
- CheckCircle2 (Checked)
- Flag (Priority)
- BarChart3 (Stats)
- ChevronDown/Right (Expand/Collapse)
- X (Close)
- TrendingUp (Stats)
- Target (Stats)
- Menu (Mobile hamburger)
```

### Icon Sizes
```
Small: 16px
Medium: 20px
Large: 24px
```

---

## 🔄 Interactions & Animations

### Transitions
```
Duration: 300ms
Easing: ease-in-out

Applied to:
- Sidebar slide (mobile)
- Hover states
- Button states
- Modal fade in/out
```

### Touch Targets (Mobile)
```
Minimum size: 44px × 44px
Recommendation: Add touch-manipulation CSS property
```

### Gestures (Mobile)
```
- Swipe from left edge: Open sidebar
- Tap outside sidebar: Close sidebar
- Long press on todo: Show context menu (future)
- Swipe left on todo: Quick delete (future)
```

### Loading States
```
Skeleton screens for:
- Todo list loading
- Stats loading

Spinner:
- Size: 24px
- Color: #EF4444
```

---

## 📱 Platform-Specific Guidelines

### iOS Specific
```
Navigation:
- Use native navigation bar
- Large title style for main views
- Back button on left

Components:
- Use SF Symbols for icons
- Native UITableView for todo list
- Native UISwitch if needed
- Haptic feedback on actions

Safe Areas:
- Respect safe area insets (notch, home indicator)
- Bottom padding: 20px + safe area
```

### Android Specific
```
Navigation:
- Use Navigation Drawer for sidebar
- Material Top App Bar

Components:
- Material Design 3 components
- Material Icons
- Floating Action Button for "Add Todo"
- Material ripple effects

Status Bar:
- Dynamic color based on theme
```

---

## 🌙 Dark Mode (Future)

### Color Adjustments
```
Background: #000000 → #0A0A0A
Surface: #FFFFFF → #1A1A1A
Border: #E5E5E5 → #2A2A2A

Text:
- Primary: #171717 → #FAFAFA
- Secondary: #737373 → #A3A3A3

Keep brand colors (red, priorities) the same
```

---

## 📊 Data Models

### Todo Object
```typescript
interface Todo {
  id: string;
  title: string;
  description?: string;
  projectId: string;
  priority: 1 | 2 | 3 | 4;  // 1=highest, 4=none
  completed: boolean;
  dueDate?: string;  // ISO 8601 format
  createdAt: string;  // ISO 8601 format
}
```

### Project Object
```typescript
interface Project {
  id: string;
  name: string;
  color: string;  // Hex color code
  todoCount: number;
}
```

---

## 🔧 Implementation Notes

### Local Storage / Database
```
iOS: UserDefaults (simple) or Core Data / Realm (advanced)
Android: SharedPreferences (simple) or Room (advanced)

Keys:
- "todos": Array of Todo objects
- "projects": Array of Project objects
```

### State Management
```
iOS: SwiftUI @State, @ObservableObject
Android: ViewModel with LiveData/StateFlow
```

### API Structure (Future Backend)
```
GET    /api/todos
POST   /api/todos
PUT    /api/todos/:id
DELETE /api/todos/:id

GET    /api/projects
POST   /api/projects
DELETE /api/projects/:id

GET    /api/stats
```

---

## 📐 Screen Sizes

### Breakpoints
```
Mobile: < 1024px
Desktop: ≥ 1024px

Common Mobile Sizes:
- iPhone SE: 375px
- iPhone 14: 390px
- iPhone 14 Pro Max: 430px
- Android (typical): 360px - 412px

Tablet: 768px - 1024px
```

---

## ✅ Checklist for Developers

- [ ] Implement color system as theme/constants
- [ ] Set up typography styles
- [ ] Create reusable component library
- [ ] Implement local storage/database
- [ ] Add haptic feedback (mobile)
- [ ] Handle keyboard interactions
- [ ] Implement pull-to-refresh
- [ ] Add empty states
- [ ] Add error states
- [ ] Implement offline mode
- [ ] Add accessibility labels
- [ ] Test on various screen sizes
- [ ] Dark mode support (optional)

---

## 📞 Support

디자인 시스템 관련 문의사항이나 추가 스펙이 필요한 경우 요청해 주세요.

**Version:** 1.0  
**Last Updated:** 2025-12-04
