import { TodoItem } from './TodoItem';
import type { Todo } from '../../types/todo';
import type { Project } from '../../types/project';

interface TodoListProps {
  todos: Todo[];
  projects: Project[];
  onToggle: (id: string) => void;
  onUpdate: (id: string, updates: Partial<Todo>) => void;
  onDelete: (id: string) => void;
  isPending?: (id: string) => boolean;
}

export function TodoList({ todos, projects, onToggle, onUpdate, onDelete, isPending }: TodoListProps) {
  if (todos.length === 0) {
    return (
      <div className="text-center py-12 text-neutral-400">
        <p>할 일이 없습니다</p>
      </div>
    );
  }

  return (
    <div className="space-y-1 mb-6">
      {todos.map(todo => (
        <TodoItem
          key={todo.id}
          todo={todo}
          projects={projects}
          onToggle={onToggle}
          onUpdate={onUpdate}
          onDelete={onDelete}
          isPending={isPending?.(todo.id) ?? false}
        />
      ))}
    </div>
  );
}
