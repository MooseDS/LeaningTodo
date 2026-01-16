import { supabase } from '../lib/supabaseClient';
import type { Todo, CreateTodoInput, UpdateTodoInput } from '../../domain/types/todo';
import { ITodoRepository } from '../../application/repositories/ITodoRepository';

type TodoRow = {
  id: string;
  user_id: string;
  title: string;
  description: string | null;
  project_id: string;
  priority: 1 | 2 | 3;
  is_completed: boolean;
  due_date: string | null;
  created_at: string;
};

const getCurrentUserId = async (): Promise<string> => {
  const { data: { user }, error } = await supabase.auth.getUser();
  if (error || !user) {
    throw new Error('인증된 사용자를 찾을 수 없습니다.');
  }
  return user.id;
};

const mapTodoFromDb = (row: TodoRow): Todo => ({
  id: row.id,
  userId: row.user_id,
  title: row.title,
  description: row.description ?? undefined,
  projectId: row.project_id,
  priority: row.priority,
  completed: row.is_completed,
  dueDate: row.due_date ?? undefined,
  createdAt: row.created_at,
});

const mapTodoInsertToDb = (input: CreateTodoInput) => ({
  user_id: input.userId,
  title: input.title,
  description: input.description ?? null,
  project_id: input.projectId,
  priority: input.priority,
  is_completed: input.completed,
  due_date: input.dueDate ?? null,
});

const mapTodoUpdateToDb = (input: UpdateTodoInput) => {
  const payload: Record<string, unknown> = {};

  if (input.userId !== undefined) payload.user_id = input.userId;
  if (input.title !== undefined) payload.title = input.title;
  if (input.description !== undefined) payload.description = input.description ?? null;
  if (input.projectId !== undefined) payload.project_id = input.projectId;
  if (input.priority !== undefined) payload.priority = input.priority;
  if (input.completed !== undefined) payload.is_completed = input.completed;
  if (input.dueDate !== undefined) payload.due_date = input.dueDate ?? null;

  return payload;
};

export class TodoRepositoryImpl implements ITodoRepository {
  async getAll(): Promise<Todo[]> {
    const userId = await getCurrentUserId();
    const { data, error } = await supabase
      .from('todos')
      .select('*')
      .eq('user_id', userId)
      .order('created_at', { ascending: true });

    if (error) throw new Error(error.message);
    return (data ?? []).map(mapTodoFromDb);
  }

  async getById(id: string): Promise<Todo | null> {
    const userId = await getCurrentUserId();
    const { data, error } = await supabase
      .from('todos')
      .select('*')
      .eq('id', id)
      .eq('user_id', userId)
      .maybeSingle();

    if (error) throw new Error(error.message);
    return data ? mapTodoFromDb(data as TodoRow) : null;
  }

  async create(input: CreateTodoInput): Promise<Todo> {
    const { data, error } = await supabase
      .from('todos')
      .insert(mapTodoInsertToDb(input))
      .select('*')
      .single();

    if (error) throw new Error(error.message);
    return mapTodoFromDb(data as TodoRow);
  }

  async update(id: string, input: UpdateTodoInput): Promise<Todo | null> {
    const userId = await getCurrentUserId();
    const { data, error } = await supabase
      .from('todos')
      .update(mapTodoUpdateToDb(input))
      .eq('id', id)
      .eq('user_id', userId)
      .select('*')
      .maybeSingle();

    if (error) throw new Error(error.message);
    return data ? mapTodoFromDb(data as TodoRow) : null;
  }

  async delete(id: string): Promise<boolean> {
    const userId = await getCurrentUserId();
    const { data, error } = await supabase
      .from('todos')
      .delete()
      .eq('id', id)
      .eq('user_id', userId)
      .select('id')
      .maybeSingle();

    if (error) throw new Error(error.message);
    return Boolean(data?.id);
  }

  async toggle(id: string): Promise<Todo | null> {
    const todo = await this.getById(id);
    if (!todo) return null;
    return this.update(id, { completed: !todo.completed });
  }
}