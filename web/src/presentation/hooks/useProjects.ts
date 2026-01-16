import { useCallback } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { projectsApi } from '../../infrastructure/api/projects';
import { reportError } from '../../application/services/errorReporter';
import type { Project, CreateProjectInput } from '../../domain/types/project';

const PROJECTS_QUERY_KEY = ['projects'] as const;

export function useProjects() {
  const queryClient = useQueryClient();

  const { data: projects = [], isLoading, refetch } = useQuery<Project[], Error>({
    queryKey: PROJECTS_QUERY_KEY,
    queryFn: () => projectsApi.attachTodoCounts(),
    staleTime: 1000 * 30,
  });

  const createMutation = useMutation<Project, Error, CreateProjectInput>({
    mutationFn: (input) => projectsApi.create(input),
    onMutate: async (input) => {
      await queryClient.cancelQueries({ queryKey: PROJECTS_QUERY_KEY });
      const previous = queryClient.getQueryData<Project[]>(PROJECTS_QUERY_KEY);
      // optimistic id
      const tempId = `temp-${Date.now()}`;
      const temp: Project = { id: tempId, name: input.name, color: input.color } as Project;
      queryClient.setQueryData<Project[] | undefined>(PROJECTS_QUERY_KEY, (old) => (old ? [...old, temp] : [temp]));
      return { previous, tempId };
    },
    onError: (err, _input, context: unknown) => {
      const ctx = context as { previous?: Project[] } | undefined;
      queryClient.setQueryData<Project[] | undefined>(PROJECTS_QUERY_KEY, ctx?.previous);
      reportError(err, { op: 'useProjects.create' });
    },
    onSuccess: (data, _input, context: unknown) => {
      const ctx = context as { tempId?: string } | undefined;
      const tempId = ctx?.tempId;
      queryClient.setQueryData<Project[] | undefined>(PROJECTS_QUERY_KEY, (old) => {
        if (!old) return [data];
        // replace temp with server project
        return old.map((p) => (p.id === tempId ? data : p));
      });
    },
    onSettled: () => {
      queryClient.invalidateQueries({ queryKey: PROJECTS_QUERY_KEY });
    },
  });

  const deleteMutation = useMutation<boolean, Error, string>({
    mutationFn: (id) => projectsApi.delete(id),
    onMutate: async (id) => {
      await queryClient.cancelQueries({ queryKey: PROJECTS_QUERY_KEY });
      const previous = queryClient.getQueryData<Project[]>(PROJECTS_QUERY_KEY);
      queryClient.setQueryData<Project[] | undefined>(PROJECTS_QUERY_KEY, (old) => old?.filter((p) => p.id !== id));
      return { previous, id };
    },
    onError: (err, _id, context: unknown) => {
      const ctx = context as { previous?: Project[] } | undefined;
      queryClient.setQueryData<Project[] | undefined>(PROJECTS_QUERY_KEY, ctx?.previous);
      reportError(err, { op: 'useProjects.delete' });
    },
    onSettled: () => {
      queryClient.invalidateQueries({ queryKey: PROJECTS_QUERY_KEY });
    },
  });

  const createProject = useCallback((input: CreateProjectInput) => createMutation.mutateAsync(input), [createMutation]);
  const deleteProject = useCallback((id: string) => deleteMutation.mutateAsync(id), [deleteMutation]);

  const getProjectById = useCallback(
    (id: string) => projects.find((p) => p.id === id),
    [projects]
  );

  return {
    projects,
    isLoading,
    createProject,
    deleteProject,
    getProjectById,
    refetch,
  };
}
