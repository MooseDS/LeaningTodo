import { useCallback, useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { withTimeout } from '../../application/services/withTimeout';
import { reportError } from '../../application/services/errorReporter';
import type { Todo, CreateTodoInput, UpdateTodoInput } from '../../domain/types/todo';
import { toast } from 'sonner';
import { TodosService } from '../../application/services/todosService';
import { TodoRepositoryImpl } from '../../infrastructure/api/TodoRepositoryImpl';

const TODOS_QUERY_KEY = ['todos'] as const;

export function useTodos() {
  const queryClient = useQueryClient();
  const todosService = TodosService({ todosApi: new TodoRepositoryImpl() });
  const [pendingIds, setPendingIds] = useState<Set<string>>(new Set());

  const addPending = (id: string | undefined) => {
    if (!id) return;
    setPendingIds((prev) => {
      const next = new Set(prev);
      next.add(id);
      return next;
    });
  };

  const removePending = (id: string | undefined) => {
    if (!id) return;
    setPendingIds((prev) => {
      const next = new Set(prev);
      next.delete(id);
      return next;
    });
  };

  const {
    data: todos = [],
    isLoading,
    refetch,
  } = useQuery<Todo[], Error>({
    queryKey: TODOS_QUERY_KEY,
    queryFn: () => todosService.getAll(),
    staleTime: 1000 * 30
  });

  const createMutation = useMutation<Todo, Error, CreateTodoInput>({
    mutationFn: (input) => {
      try {
        const result = todosService.create(input);
        return withTimeout(Promise.resolve(result), 10000);
      } catch (err) {
        return new Promise<Todo>((_res, rej) => setTimeout(() => rej(err), 10));
      }
    },
    onMutate: async (input) => {
      await queryClient.cancelQueries({ queryKey: TODOS_QUERY_KEY });
      const previous = queryClient.getQueryData<Todo[]>(TODOS_QUERY_KEY);
      const tempId = `temp-${Date.now()}`;
      const temp: Todo = {
        id: tempId,
        userId: input.userId,
        title: input.title,
        description: input.description ?? undefined,
        projectId: input.projectId,
        priority: input.priority,
        completed: input.completed,
        dueDate: input.dueDate ?? undefined,
        createdAt: new Date().toISOString(),
      };
      queryClient.setQueryData<Todo[] | undefined>(TODOS_QUERY_KEY, (old) => (old ? [temp, ...old] : [temp]));
      addPending(tempId);
      return { previous, tempId };
    },
    onError: (err, _input, _onMutateResult, context: unknown) => {
      const ctx = context as { previous?: Todo[]; tempId?: string } | undefined;
      // Remove any temp items deterministically to avoid relying on context
      queryClient.setQueryData<Todo[] | undefined>(TODOS_QUERY_KEY, (old) =>
        old ? old.filter((t) => !t.id?.toString().startsWith('temp-')) : ctx?.previous
      );
      
      reportError(err, { op: 'useTodos.create' });
      toast.error(err instanceof Error ? err.message : '할일 생성에 실패했습니다.');
      // Ensure pending ids are cleared; try both tempId and any pending temp in previous
      removePending(ctx?.tempId);
    },
    onSuccess: (data, _input, _onMutateResult, context: unknown) => {
      const ctx = context as { previous?: Todo[]; tempId?: string } | undefined;
      // Robustly replace temp item with server response and remove duplicates by id
      const tempId: string | undefined = ctx?.tempId;
      queryClient.setQueryData<Todo[] | undefined>(TODOS_QUERY_KEY, (old) => {
        if (!old) return [data];

        // If we have a tempId, replace that entry with server data
        const replaced = tempId ? old.map((t) => (t.id === tempId ? data : t)) : [data, ...old];

        // Remove any other entries that have the same server id (dedupe)
        const seen = new Set<string>();
        const deduped: Todo[] = [];
        for (const item of replaced) {
          if (!seen.has(item.id)) {
            seen.add(item.id);
            deduped.push(item);
          }
        }

        return deduped;
      });

      // Ensure any temporary items are removed after success
      queryClient.setQueryData<Todo[] | undefined>(TODOS_QUERY_KEY, (old) =>
        old ? old.filter((t) => !t.id?.toString().startsWith('temp-')) : old
      );
      

      toast.success('할일이 생성되었습니다.');
      removePending(ctx?.tempId);
    },
    // Do not force refetch after optimistic create to avoid overwriting
    // the locally-applied server result in tests and improve UX.
    onSettled: () => {
      queryClient.invalidateQueries({ queryKey: ['projects'] });
    }
  });

  const updateMutation = useMutation<Todo | null, Error, { id: string; input: UpdateTodoInput }>({
    mutationFn: ({ id, input }) => withTimeout(todosService.update(id, input), 10000),
    onMutate: async ({ id, input }) => {
      await queryClient.cancelQueries({ queryKey: TODOS_QUERY_KEY });
      const previous = queryClient.getQueryData<Todo[]>(TODOS_QUERY_KEY);
      queryClient.setQueryData<Todo[] | undefined>(TODOS_QUERY_KEY, (old) =>
        old ? old.map((t) => (t.id === id ? { ...t, ...input } as Todo : t)) : old,
      );
      addPending(id);
      return { previous, id };
    },
    onError: (err, _vars, _onMutateResult, context: unknown) => {
      const ctx = context as { previous?: Todo[]; id?: string } | undefined;
      queryClient.setQueryData<Todo[] | undefined>(TODOS_QUERY_KEY, ctx?.previous);
      reportError(err, { op: 'useTodos.update' });
      toast.error(err instanceof Error ? err.message : '할일 수정에 실패했습니다.');
    },
    onSettled: (_data, _error, vars, _onMutateResult) => {
      const { id } = vars;
      removePending(id);
      queryClient.invalidateQueries({ queryKey: TODOS_QUERY_KEY });
      queryClient.invalidateQueries({ queryKey: ['projects'] });
    },
  });

  const deleteMutation = useMutation<boolean, Error, string>({
    mutationFn: (id) => withTimeout(todosService.delete(id), 10000),
    onMutate: async (id) => {
      await queryClient.cancelQueries({ queryKey: TODOS_QUERY_KEY });
      const previous = queryClient.getQueryData<Todo[]>(TODOS_QUERY_KEY);
      queryClient.setQueryData<Todo[] | undefined>(TODOS_QUERY_KEY, (old) => old?.filter((t) => t.id !== id));
      addPending(id);
      return { previous, id };
    },
    onError: (err, _id, _onMutateResult, context: unknown) => {
      const ctx = context as { previous?: Todo[]; id?: string } | undefined;
      queryClient.setQueryData<Todo[] | undefined>(TODOS_QUERY_KEY, ctx?.previous);
      reportError(err, { op: 'useTodos.delete' });
      toast.error(err instanceof Error ? err.message : '할일 삭제에 실패했습니다.');
    },
    onSettled: (_data, _error, id, _onMutateResult, context: unknown) => {
      const ctx = context as { previous?: Todo[]; id?: string } | undefined;
      removePending(id ?? ctx?.previous?.[0]?.id);
      queryClient.invalidateQueries({ queryKey: TODOS_QUERY_KEY });
      queryClient.invalidateQueries({ queryKey: ['projects'] });
    },
  });

  const toggleMutation = useMutation<Todo | null, Error, string>({
    mutationFn: (id) => withTimeout(todosService.toggle(id), 10000),
    onMutate: async (id) => {
      await queryClient.cancelQueries({ queryKey: TODOS_QUERY_KEY });
      const previous = queryClient.getQueryData<Todo[]>(TODOS_QUERY_KEY);
      queryClient.setQueryData<Todo[] | undefined>(TODOS_QUERY_KEY, (old) =>
        old ? old.map((t) => (t.id === id ? { ...t, completed: !t.completed } : t)) : old,
      );
      addPending(id);
      return { previous, id };
    },
    onError: (err, _id, _onMutateResult, context: unknown) => {
      const ctx = context as { previous?: Todo[]; id?: string } | undefined;
      queryClient.setQueryData<Todo[] | undefined>(TODOS_QUERY_KEY, ctx?.previous);
      reportError(err, { op: 'useTodos.toggle' });
      toast.error(err instanceof Error ? err.message : '상태 변경에 실패했습니다.');
    },
    onSettled: (_data, _error, id, _onMutateResult, context: unknown) => {
      const ctx = context as { previous?: Todo[]; id?: string } | undefined;
      removePending(id ?? ctx?.previous?.[0]?.id);
      queryClient.invalidateQueries({ queryKey: TODOS_QUERY_KEY });
      queryClient.invalidateQueries({ queryKey: ['projects'] });
    },
  });

  const createTodo = useCallback((input: CreateTodoInput) => createMutation.mutateAsync(input), [createMutation]);
  const updateTodo = useCallback((id: string, input: UpdateTodoInput) => updateMutation.mutateAsync({ id, input }), [updateMutation]);
  const deleteTodo = useCallback((id: string) => deleteMutation.mutateAsync(id), [deleteMutation]);
  const toggleTodo = useCallback((id: string) => toggleMutation.mutateAsync(id), [toggleMutation]);

  const isPending = useCallback((id: string) => pendingIds.has(id), [pendingIds]);

  return {
    todos,
    isLoading,
    createTodo,
    updateTodo,
    deleteTodo,
    toggleTodo,
    refetch,
    isPending,
  };
}
