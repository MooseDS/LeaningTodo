import React from 'react';
import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { vi, describe, it, expect, beforeEach } from 'vitest';
import { cleanup } from '@testing-library/react';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';

// Mock external modules
vi.mock('../../services/todosService', () => ({
  todosService: {
    getAll: vi.fn(),
    create: vi.fn(),
    update: vi.fn(),
    delete: vi.fn(),
    toggle: vi.fn(),
  },
}));

vi.mock('sonner', () => ({
  toast: {
    success: vi.fn(),
    error: vi.fn(),
  },
}));

import { todosService } from '../../../application/services/todosService';
import { toast } from 'sonner';
import type { CreateTodoInput } from '../../../domain/types/todo';
const mockedTodosService = vi.mocked(todosService, /* deep */ true);
const mockedToast = vi.mocked(toast, /* deep */ true);
import { useTodos } from '../useTodos';

function createQueryClient() {
  return new QueryClient({
    defaultOptions: { queries: { retry: false, notifyOnChangeProps: 'all' } },
  });
}

function TestApp() {
  const { todos, createTodo } = useTodos();

  return (
    <div>
      <button
        onClick={async () => {
          try {
            await createTodo({ userId: 'u1', title: 'Test Todo', description: '', projectId: '', priority: 1, completed: false });
          } catch (e) {
            // app-level error handling (test simulates UI catching the error)
          }
        }}
      >
        create
      </button>
      <ul>
        {todos.map((t) => (
          <li key={t.id} data-testid={`todo-${t.id}`}>
            {t.title}
          </li>
        ))}
      </ul>
    </div>
  );
}

describe('useTodos optimistic create', () => {
  beforeEach(() => {
    cleanup();
    vi.resetAllMocks();
  });

  it('shows temp item then replaces with server item on success', async () => {
    // initial list empty
    mockedTodosService.getAll.mockResolvedValue([]);

    // create resolves to server item
    mockedTodosService.create.mockImplementation(async (input: CreateTodoInput) => ({
      ...input,
      id: 'server-1',
      createdAt: new Date().toISOString(),
    }));

    const qc = createQueryClient();
    render(
      <QueryClientProvider client={qc}>
        <TestApp />
      </QueryClientProvider>,
    );

    await userEvent.click(screen.getByText('create'));

    // temp item should appear immediately
    const tempItem = await screen.findByText('Test Todo');
    expect(tempItem).toBeTruthy();

    // wait for replacement to happen and success toast called
    await waitFor(() => {
      expect(mockedToast.success.mock.calls.length).toBeGreaterThanOrEqual(1);
    });

    // server item should be in the list
    expect(screen.getByText('Test Todo')).toBeTruthy();
  });

  it('removes temp item and shows error on create failure', async () => {
    mockedTodosService.getAll.mockResolvedValue([]);
    mockedTodosService.create.mockImplementation(
      () =>
        new Promise((_res, rej) =>
          // delay rejection slightly to avoid an unhandled rejection
          setTimeout(() => rej(new Error('create failed')), 10),
        ),
    );

    const qc = createQueryClient();
    render(
      <QueryClientProvider client={qc}>
        <TestApp />
      </QueryClientProvider>,
    );

    await userEvent.click(screen.getByText('create'));

    // temp appears
    const tempItem = await screen.findByText('Test Todo');
    expect(tempItem).toBeTruthy();

    // after failure toast.error called and temp removed
    await waitFor(() => expect(mockedToast.error.mock.calls.length).toBeGreaterThanOrEqual(1));

    // temp should be removed from the DOM
    await waitFor(() => expect(screen.queryByText('Test Todo')).toBeNull());
  });
});
