export interface Project {
  id: string;
  userId: string;
  name: string;
  color: string;
  createdAt: string;
  todoCount?: number;
}

export type CreateProjectInput = Omit<Project, 'id' | 'createdAt' | 'todoCount'>;

export type ViewType = 'today' | 'all' | 'project';
