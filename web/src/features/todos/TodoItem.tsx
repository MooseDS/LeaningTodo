import React, { useState, useCallback } from 'react';
import { Circle, CheckCircle2, Trash2, Calendar, Flag, Hash, X } from 'lucide-react';
import { PRIORITY_COLORS, PRIORITY_LABELS, PRIORITY_OPTIONS } from '../../infrastructure/lib/constants';
import type { Todo } from '../../domain/types/todo';
import type { Project } from '../../domain/types/project';

interface TodoItemProps {
  todo: Todo;
  project?: Project;
  projects: Project[];
  onToggle: (id: string) => void;
  onUpdate: (id: string, updates: Partial<Todo>) => void;
  onDelete: (id: string) => void;
  isPending?: boolean;
}

function TodoItem({ todo, project, projects, onToggle, onUpdate, onDelete, isPending = false }: TodoItemProps) {
  const [isEditing, setIsEditing] = useState(false);
  const [editTitle, setEditTitle] = useState(todo.title);
  const [editDescription, setEditDescription] = useState(todo.description || '');
  const [editDueDate, setEditDueDate] = useState(todo.dueDate || '');
  const [editProjectId, setEditProjectId] = useState(todo.projectId);
  const [editPriority, setEditPriority] = useState(todo.priority);
  const [showDetails, setShowDetails] = useState(false);

  const pending = isPending;

  const handleToggleEdit = useCallback(() => setIsEditing(true), []);
  const handleCancelEdit = useCallback(() => {
    setIsEditing(false);
    setEditTitle(todo.title);
    setEditDescription(todo.description || '');
    setEditDueDate(todo.dueDate || '');
    setEditProjectId(todo.projectId);
    setEditPriority(todo.priority);
  }, [todo.title, todo.description, todo.dueDate, todo.projectId, todo.priority]);
  const handleToggle = useCallback(() => onToggle(todo.id), [onToggle, todo.id]);
  const handleDelete = useCallback(() => onDelete(todo.id), [onDelete, todo.id]);
  const handlePriorityChange = useCallback((value: 1 | 2 | 3 | 4) => setEditPriority(value), []);
  const handleToggleDetails = useCallback(() => setShowDetails(prev => !prev), []);
  const handleClearDueDate = useCallback(() => setEditDueDate(''), []);

  const handleSave = useCallback(() => {
    if (editTitle.trim()) {
      onUpdate(todo.id, {
        title: editTitle.trim(),
        description: editDescription.trim() || undefined,
        dueDate: editDueDate || undefined,
        projectId: editProjectId,
        priority: editPriority,
      });
      setIsEditing(false);
    }
  }, [editTitle, editDescription, editDueDate, editProjectId, editPriority, onUpdate, todo.id]);

  const handleKeyDown = useCallback((e: React.KeyboardEvent) => {
    if (e.key === 'Enter' && !e.shiftKey) {
      e.preventDefault();
      handleSave();
    } else if (e.key === 'Escape') {
      setIsEditing(false);
      setEditTitle(todo.title);
      setEditDescription(todo.description || '');
      setEditDueDate(todo.dueDate || '');
      setEditProjectId(todo.projectId);
      setEditPriority(todo.priority);
    }
  }, [handleSave, todo.title, todo.description, todo.dueDate, todo.projectId, todo.priority]);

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
        
        {/* Date picker */}
        <div className="mb-3">
          <label className="flex items-center gap-2 mb-2 text-neutral-700">
            <Calendar className="w-4 h-4" />
            <span>마감일</span>
          </label>
          <div className="flex gap-2">
            <input
              type="date"
              value={editDueDate}
              onChange={(e) => setEditDueDate(e.target.value)}
              className="flex-1 px-3 py-2 border border-neutral-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-red-500"
              disabled={pending}
            />
            {editDueDate && (
              <button
                onClick={handleClearDueDate}
                className="px-3 py-2 text-neutral-500 hover:text-neutral-700 hover:bg-neutral-100 rounded-lg transition-colors"
                disabled={pending}
              >
                <X className="w-4 h-4" />
              </button>
            )}
          </div>
        </div>

        {/* Project selector */}
        <div className="mb-3">
          <label className="flex items-center gap-2 mb-2 text-neutral-700">
            <Hash className="w-4 h-4" />
            <span>프로젝트</span>
          </label>
          <select
            value={editProjectId}
            onChange={(e) => setEditProjectId(e.target.value)}
            className="w-full px-3 py-2 border border-neutral-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-red-500"
          >
            {projects.map((project) => (
              <option key={project.id} value={project.id}>
                {project.name}
              </option>
            ))}
          </select>
        </div>

        {/* Priority selector */}
        <div className="mb-3">
          <label className="flex items-center gap-2 mb-2 text-neutral-700">
            <Flag className="w-4 h-4" />
            <span>우선순위</span>
          </label>
          <div className="grid grid-cols-4 gap-2">
            {PRIORITY_OPTIONS.map((option) => (
              <button
                key={option.value}
                onClick={() => handlePriorityChange(option.value)}
                className={`px-3 py-2 rounded-lg border-2 transition-all ${
                  editPriority === option.value
                    ? 'border-current'
                    : 'border-neutral-200 hover:border-neutral-300'
                }`}
                style={{
                  color: editPriority === option.value ? option.color : '#6b7280',
                }}
              >
                <div className="flex items-center justify-center gap-1">
                  <Flag className="w-3.5 h-3.5" fill={editPriority === option.value ? 'currentColor' : 'none'} />
                  <span>{option.label}</span>
                </div>
              </button>
            ))}
          </div>
        </div>

        <div className="flex gap-2">
          <button
            onClick={handleSave}
            className="px-4 py-2 bg-red-500 text-white rounded-lg hover:bg-red-600 transition-colors"
            disabled={pending}
          >
            저장
          </button>
          <button
            onClick={handleCancelEdit}
            className="px-4 py-2 text-neutral-600 hover:bg-neutral-100 rounded-lg transition-colors"
            disabled={pending}
          >
            취소
          </button>
        </div>
      </div>
    );
  }

  return (
    <div className={`group bg-white border border-neutral-200 rounded-lg hover:border-neutral-300 transition-colors ${pending ? 'opacity-70' : ''}`}>
      <div className="flex items-start gap-3 p-3 lg:p-4">
        <button
          onClick={handleToggle}
          className="flex-shrink-0 mt-0.5 text-neutral-400 hover:text-neutral-600 transition-colors touch-manipulation"
          style={{ color: todo.priority !== 4 ? PRIORITY_COLORS[todo.priority] : undefined }}
          disabled={pending}
        >
          {todo.completed ? (
            <CheckCircle2 className="w-5 h-5 lg:w-5 lg:h-5" />
          ) : (
            <Circle className="w-5 h-5 lg:w-5 lg:h-5" />
          )}
        </button>

        <div className="flex-1 min-w-0">
          <button
            onClick={handleToggleDetails}
            className="w-full text-left touch-manipulation"
            disabled={pending}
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
            onClick={handleToggleEdit}
            className="px-2 lg:px-3 py-1 text-neutral-600 hover:bg-neutral-100 rounded transition-colors touch-manipulation"
            disabled={pending}
          >
            편집
          </button>
          <button
            onClick={handleDelete}
            className="p-1 text-neutral-400 hover:text-red-500 hover:bg-red-50 rounded transition-colors touch-manipulation"
            disabled={pending}
          >
            <Trash2 className="w-4 h-4" />
          </button>
          {pending && (
            <div className="ml-2 text-sm text-neutral-500">처리중…</div>
          )}
        </div>
      </div>
    </div>
  );
}

export const MemoizedTodoItem = React.memo(TodoItem);

export { TodoItem as _TodoItem }; 
