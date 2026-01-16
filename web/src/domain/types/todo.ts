export interface Todo {
  id: string;
  userId: string;
  title: string;
  description?: string;
  projectId: string;
  priority: 1 | 2 | 3 | 4; // 1=highest, 4=none
  completed: boolean;
  dueDate?: string;
  createdAt: string;
}

export type CreateTodoInput = Omit<Todo, 'id' | 'createdAt'>;

export type UpdateTodoInput = Partial<Omit<Todo, 'id' | 'createdAt'>>;
