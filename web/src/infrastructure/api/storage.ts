import { STORAGE_KEYS } from '../lib/constants';
import type { Todo } from '../../domain/types/todo';
import type { Project } from '../../domain/types/project';

export const storage = {
  getTodos(): Todo[] {
    const data = localStorage.getItem(STORAGE_KEYS.TODOS);
    return data ? JSON.parse(data) : [];
  },

  setTodos(todos: Todo[]): void {
    localStorage.setItem(STORAGE_KEYS.TODOS, JSON.stringify(todos));
  },

  getProjects(): Project[] {
    const data = localStorage.getItem(STORAGE_KEYS.PROJECTS);
    return data ? JSON.parse(data) : [];
  },

  setProjects(projects: Project[]): void {
    localStorage.setItem(STORAGE_KEYS.PROJECTS, JSON.stringify(projects));
  },
};
