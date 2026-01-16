import type { Todo, CreateTodoInput, UpdateTodoInput } from '../../domain/types/todo';

export interface ITodoRepository {
  getAll(): Promise<Todo[]>;
  getById(id: string): Promise<Todo | null>;
  create(input: CreateTodoInput): Promise<Todo>;
  update(id: string, input: UpdateTodoInput): Promise<Todo | null>;
  delete(id: string): Promise<boolean>;
  toggle(id: string): Promise<Todo | null>;
}