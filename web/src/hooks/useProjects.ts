import { useState, useEffect } from 'react';
import { projectsApi } from '../api/projects';
import { reportError } from '../services/errorReporter';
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
      setProjects(data);
    } catch (error) {
      reportError(error, { op: 'useProjects.loadProjects' });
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
