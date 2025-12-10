import { supabase } from '../lib/supabaseClient';
import type { Project, CreateProjectInput } from '../types/project';

type ProjectRow = {
  id: string;
  user_id: string;
  name: string;
  color: string;
  created_at: string;
};

type TodoCountRow = {
  project_id: string;
  is_completed: boolean;
};

const mapProjectFromDb = (row: ProjectRow): Project => ({
  id: row.id,
  userId: row.user_id,
  name: row.name,
  color: row.color,
  createdAt: row.created_at,
});

const mapProjectToDb = (input: CreateProjectInput) => ({
  user_id: input.userId,
  name: input.name,
  color: input.color,
});

export const projectsApi = {
  async getAll(): Promise<Project[]> {
    const { data, error } = await supabase
      .from('projects')
      .select('*')
      .order('created_at', { ascending: true });

    if (error) throw new Error(error.message);
    return (data ?? []).map(mapProjectFromDb);
  },

  async getById(id: string): Promise<Project | null> {
    const { data, error } = await supabase
      .from('projects')
      .select('*')
      .eq('id', id)
      .maybeSingle();

    if (error) throw new Error(error.message);
    return data ? mapProjectFromDb(data) : null;
  },

  async create(input: CreateProjectInput): Promise<Project> {
    const { data, error } = await supabase
      .from('projects')
      .insert(mapProjectToDb(input))
      .select('*')
      .single();

    if (error) throw new Error(error.message);
    return mapProjectFromDb(data);
  },

  async delete(id: string): Promise<boolean> {
    const { data, error } = await supabase
      .from('projects')
      .delete()
      .eq('id', id)
      .select('id')
      .maybeSingle();

    if (error) throw new Error(error.message);
    return Boolean(data?.id);
  },

  async attachTodoCounts(): Promise<Project[]> {
    const [projectsRes, todosRes] = await Promise.all([
      supabase.from('projects').select('*'),
      supabase.from('todos').select('project_id, is_completed'),
    ]);

    if (projectsRes.error) throw new Error(projectsRes.error.message);
    if (todosRes.error) throw new Error(todosRes.error.message);

    const counts = (todosRes.data ?? []).reduce<Record<string, number>>(
      (acc, todo: TodoCountRow) => {
        if (!todo.is_completed) {
          acc[todo.project_id] = (acc[todo.project_id] ?? 0) + 1;
        }
        return acc;
      },
      {}
    );

    return (projectsRes.data ?? []).map(project => ({
      ...mapProjectFromDb(project as ProjectRow),
      todoCount: counts[project.id] ?? 0,
    }));
  },
};
