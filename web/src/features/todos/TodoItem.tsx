import { useState } from 'react';
import { Circle, CheckCircle2, Trash2, Calendar, Flag, Hash } from 'lucide-react';
import { PRIORITY_COLORS, PRIORITY_LABELS } from '../../lib/constants';
import type { Todo } from '../../types/todo';
import type { Project } from '../../types/project';

interface TodoItemProps {
  todo: Todo;
  projects: Project[];
  onToggle: (id: string) => void;
  onUpdate: (id: string, updates: Partial<Todo>) => void;
  onDelete: (id: string) => void;
}

export function TodoItem({ todo, projects, onToggle, onUpdate, onDelete }: TodoItemProps) {
  const [isEditing, setIsEditing] = useState(false);
  const [editTitle, setEditTitle] = useState(todo.title);
  const [editDescription, setEditDescription] = useState(todo.description || '');
  const [showDetails, setShowDetails] = useState(false);

  const project = projects.find(p => p.id === todo.projectId);

  const handleSave = () => {
    if (editTitle.trim()) {
      onUpdate(todo.id, {
        title: editTitle.trim(),
        description: editDescription.trim() || undefined,
      });
      setIsEditing(false);
    }
  };

  const handleKeyDown = (e: React.KeyboardEvent) => {
    if (e.key === 'Enter' && !e.shiftKey) {
      e.preventDefault();
      handleSave();
    } else if (e.key === 'Escape') {
      setIsEditing(false);
      setEditTitle(todo.title);
      setEditDescription(todo.description || '');
    }
  };

  if (isEditing) {
    return (
      <div className="bg-white border border-neutral-300 rounded-lg p-3 lg:p-4">
        <input
          type="text"
          value={editTitle}
          onChange={(e) => setEditTitle(e.target.value)}
          onKeyDown={handleKeyDown}
          className="w-full px-3 py-2 border border-neutral-300 rounded-lg mb-2 focus:outline-none focus:ring-2 focus:ring-red-500"
          autoFocus
        />
        <textarea
          value={editDescription}
          onChange={(e) => setEditDescription(e.target.value)}
          onKeyDown={handleKeyDown}
          placeholder="설명"
          className="w-full px-3 py-2 border border-neutral-300 rounded-lg mb-3 focus:outline-none focus:ring-2 focus:ring-red-500 resize-none"
          rows={2}
        />
        <div className="flex gap-2">
          <button
            onClick={handleSave}
            className="px-4 py-2 bg-red-500 text-white rounded-lg hover:bg-red-600 transition-colors"
          >
            저장
          </button>
          <button
            onClick={() => {
              setIsEditing(false);
              setEditTitle(todo.title);
              setEditDescription(todo.description || '');
            }}
            className="px-4 py-2 text-neutral-600 hover:bg-neutral-100 rounded-lg transition-colors"
          >
            취소
          </button>
        </div>
      </div>
    );
  }

  return (
    <div className="group bg-white border border-neutral-200 rounded-lg hover:border-neutral-300 transition-colors">
      <div className="flex items-start gap-3 p-3 lg:p-4">
        <button
          onClick={() => onToggle(todo.id)}
          className="flex-shrink-0 mt-0.5 text-neutral-400 hover:text-neutral-600 transition-colors touch-manipulation"
          style={{ color: todo.priority !== 4 ? PRIORITY_COLORS[todo.priority] : undefined }}
        >
          {todo.completed ? (
            <CheckCircle2 className="w-5 h-5 lg:w-5 lg:h-5" />
          ) : (
            <Circle className="w-5 h-5 lg:w-5 lg:h-5" />
          )}
        </button>

        <div className="flex-1 min-w-0">
          <button
            onClick={() => setShowDetails(!showDetails)}
            className="w-full text-left touch-manipulation"
          >
            <p className={`text-neutral-900 ${todo.completed ? 'line-through text-neutral-400' : ''}`}>
              {todo.title}
            </p>
            {todo.description && (
              <p className="text-neutral-500 mt-1">{todo.description}</p>
            )}
          </button>

          <div className="flex flex-wrap items-center gap-2 lg:gap-3 mt-2 text-neutral-500">
            {todo.dueDate && (
              <div className="flex items-center gap-1">
                <Calendar className="w-3.5 h-3.5 lg:w-4 lg:h-4" />
                <span className="text-sm">{new Date(todo.dueDate).toLocaleDateString('ko-KR')}</span>
              </div>
            )}
            
            {project && (
              <div className="flex items-center gap-1">
                <Hash className="w-3.5 h-3.5 lg:w-4 lg:h-4" style={{ color: project.color }} />
                <span className="text-sm">{project.name}</span>
              </div>
            )}

            {todo.priority !== 4 && (
              <div className="flex items-center gap-1" style={{ color: PRIORITY_COLORS[todo.priority] }}>
                <Flag className="w-3.5 h-3.5 lg:w-4 lg:h-4" fill="currentColor" />
                <span className="text-sm">{PRIORITY_LABELS[todo.priority]}</span>
              </div>
            )}
          </div>
        </div>

        <div className="flex items-center gap-1 lg:gap-2 lg:opacity-0 lg:group-hover:opacity-100 transition-opacity">
          <button
            onClick={() => setIsEditing(true)}
            className="px-2 lg:px-3 py-1 text-neutral-600 hover:bg-neutral-100 rounded transition-colors touch-manipulation"
          >
            편집
          </button>
          <button
            onClick={() => onDelete(todo.id)}
            className="p-1 text-neutral-400 hover:text-red-500 hover:bg-red-50 rounded transition-colors touch-manipulation"
          >
            <Trash2 className="w-4 h-4" />
          </button>
        </div>
      </div>
    </div>
  );
}
