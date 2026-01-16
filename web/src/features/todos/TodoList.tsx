import { MemoizedTodoItem as TodoItem } from './TodoItem';
import { useTodos } from '../../presentation/hooks/useTodos';
import { useProjects } from '../../presentation/hooks/useProjects';
import type { ViewType } from '../../domain/types/project';
import React, { useMemo } from 'react';

import { useSelectedProject } from '../../presentation/hooks/useSelectedProject';

interface TodoListProps {
  currentView: ViewType;
}

function TodoListBase({ currentView }: TodoListProps) {
  const { todos, toggleTodo, updateTodo, deleteTodo, isPending } = useTodos();
  const { projects } = useProjects();
  const { selectedProjectId } = useSelectedProject();

  const filtered = useMemo(() => {
    const today = new Date().toISOString().slice(0, 10);

    switch (currentView) {
      case 'today':
        return todos.filter(
          (todo) => !todo.completed && (todo.dueDate === today || !todo.dueDate)
        );
      case 'all':
        return todos.filter((todo) => !todo.completed);
      case 'project':
        return todos.filter((todo) => todo.projectId === selectedProjectId && !todo.completed);
      default:
        return todos;
    }
  }, [todos, currentView, selectedProjectId]);

  if (filtered.length === 0) {
    return (
      <div className="text-center py-12 text-neutral-400">
        <p>할 일이 없습니다</p>
      </div>
    );
  }

  return (
    <div className="space-y-1 mb-6">
      {filtered.map((todo) => {
        const project = projects.find(p => p.id === todo.projectId);
        return (
          <TodoItem
            key={todo.id}
            todo={todo}
            project={project}
            projects={projects}
            onToggle={toggleTodo}
            onUpdate={updateTodo}
            onDelete={deleteTodo}
            isPending={isPending?.(todo.id) ?? false}
          />
        );
      })}
    </div>
  );
}

export const TodoList = React.memo(TodoListBase);
export const MemoizedTodoList = TodoList;
export { TodoListBase as _TodoList };
