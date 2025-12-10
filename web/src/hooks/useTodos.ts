import { useState, useEffect } from 'react';
import { todosApi } from '../api/todos';
import type { Todo, CreateTodoInput, UpdateTodoInput } from '../types/todo';

export function useTodos() {
  const [todos, setTodos] = useState<Todo[]>([]);
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    void loadTodos();
  }, []);

  const loadTodos = async () => {
    try {
      setIsLoading(true);
      const data = await todosApi.getAll();
      setTodos(data);
    } catch (error) {
      console.error('Failed to load todos', error);
    } finally {
      setIsLoading(false);
    }
  };

  const createTodo = async (input: CreateTodoInput) => {
    const newTodo = await todosApi.create(input);
    setTodos(prev => [...prev, newTodo]);
    return newTodo;
  };

  const updateTodo = async (id: string, input: UpdateTodoInput) => {
    const updated = await todosApi.update(id, input);
    if (updated) {
      setTodos(prev => prev.map(todo => (todo.id === id ? updated : todo)));
    }
    return updated;
  };

  const deleteTodo = async (id: string) => {
    const success = await todosApi.delete(id);
    if (success) {
      setTodos(prev => prev.filter(todo => todo.id !== id));
    }
    return success;
  };

  const toggleTodo = async (id: string) => {
    const updated = await todosApi.toggle(id);
    if (updated) {
      setTodos(prev => prev.map(todo => (todo.id === id ? updated : todo)));
    }
    return updated;
  };

  return {
    todos,
    isLoading,
    createTodo,
    updateTodo,
    deleteTodo,
    toggleTodo,
    refetch: loadTodos,
  };
}
