export const PROJECT_COLORS = [
  '#ef4444', // red
  '#f97316', // orange
  '#f59e0b', // amber
  '#84cc16', // lime
  '#22c55e', // green
  '#14b8a6', // teal
  '#06b6d4', // cyan
  '#3b82f6', // blue
  '#6366f1', // indigo
  '#8b5cf6', // violet
  '#a855f7', // purple
  '#ec4899', // pink
];

export const PRIORITY_COLORS = {
  1: '#dc2626', // red-600
  2: '#ea580c', // orange-600
  3: '#2563eb', // blue-600
  4: '#6b7280', // gray-500
} as const;

export const PRIORITY_LABELS = {
  1: 'P1',
  2: 'P2',
  3: 'P3',
  4: 'P4',
} as const;

export const PRIORITY_OPTIONS = [
  { value: 1 as const, label: 'P1', color: '#dc2626' },
  { value: 2 as const, label: 'P2', color: '#ea580c' },
  { value: 3 as const, label: 'P3', color: '#2563eb' },
  { value: 4 as const, label: '없음', color: '#6b7280' },
];

export const STORAGE_KEYS = {
  TODOS: 'todos',
  PROJECTS: 'projects',
} as const;

export const DEFAULT_PROJECT = {
  id: 'inbox',
  name: '받은편지함',
  color: '#4f46e5',
  todoCount: 0,
};
