import { useState, useEffect } from 'react';
import { projectsApi } from '../api/projects';
import { DEFAULT_PROJECT } from '../lib/constants';
import type { Project, CreateProjectInput } from '../types/project';

export function useProjects() {
  const [projects, setProjects] = useState<Project[]>([]);
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    void loadProjects();
  }, []);

  const loadProjects = async () => {
    try {
      setIsLoading(true);
      const data = await projectsApi.attachTodoCounts();

      // Ensure inbox exists (fallback local project for non-DB inbox)
      const hasInbox = data.some(p => p.id === 'inbox');
      const inbox: Project = hasInbox
        ? (data.find(p => p.id === 'inbox') as Project)
        : {
            ...DEFAULT_PROJECT,
            userId: '',
            createdAt: '',
            todoCount: data.filter(t => t.id !== 'inbox').length,
          };

      const others = data.filter(p => p.id !== 'inbox');
      setProjects([inbox, ...others]);
    } catch (error) {
      console.error('Failed to load projects', error);
    } finally {
      setIsLoading(false);
    }
  };

  const createProject = async (input: CreateProjectInput) => {
    const newProject = await projectsApi.create(input);
    setProjects(prev => [...prev, newProject]);
    return newProject;
  };

  const deleteProject = async (id: string) => {
    const success = await projectsApi.delete(id);
    if (success) {
      setProjects(prev => prev.filter(project => project.id !== id));
    }
    return success;
  };

  const getProjectById = (id: string) => {
    return projects.find(p => p.id === id);
  };

  return {
    projects,
    isLoading,
    createProject,
    deleteProject,
    getProjectById,
    refetch: loadProjects,
  };
}
