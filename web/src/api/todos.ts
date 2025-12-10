import { supabase } from '../lib/supabaseClient';
import type { Todo, CreateTodoInput, UpdateTodoInput } from '../types/todo';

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

export const todosApi = {
  async getAll(): Promise<Todo[]> {
    const { data, error } = await supabase
      .from('todos')
      .select('*')
      .order('created_at', { ascending: true });

    if (error) throw new Error(error.message);
    return (data ?? []).map(mapTodoFromDb);
  },

  async getById(id: string): Promise<Todo | null> {
    const { data, error } = await supabase
      .from('todos')
      .select('*')
      .eq('id', id)
      .maybeSingle();

    if (error) throw new Error(error.message);
    return data ? mapTodoFromDb(data as TodoRow) : null;
  },

  async create(input: CreateTodoInput): Promise<Todo> {
    const { data, error } = await supabase
      .from('todos')
      .insert(mapTodoInsertToDb(input))
      .select('*')
      .single();

    if (error) throw new Error(error.message);
    return mapTodoFromDb(data as TodoRow);
  },

  async update(id: string, input: UpdateTodoInput): Promise<Todo | null> {
    const { data, error } = await supabase
      .from('todos')
      .update(mapTodoUpdateToDb(input))
      .eq('id', id)
      .select('*')
      .maybeSingle();

    if (error) throw new Error(error.message);
    return data ? mapTodoFromDb(data as TodoRow) : null;
  },

  async delete(id: string): Promise<boolean> {
    const { data, error } = await supabase
      .from('todos')
      .delete()
      .eq('id', id)
      .select('id')
      .maybeSingle();

    if (error) throw new Error(error.message);
    return Boolean(data?.id);
  },

  async toggle(id: string): Promise<Todo | null> {
    const todo = await this.getById(id);
    if (!todo) return null;
    return this.update(id, { completed: !todo.completed });
  },
};
