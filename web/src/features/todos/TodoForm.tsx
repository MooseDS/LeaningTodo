import { useState, useEffect } from 'react';
import { Plus, Calendar, Flag, Hash } from 'lucide-react';
import { PRIORITY_OPTIONS } from '../../infrastructure/lib/constants';
import { useProjects } from '../../presentation/hooks/useProjects';
import { useTodos } from '../../presentation/hooks/useTodos';
import { useAuth } from '../../contexts/AuthContext';

import { useSelectedProject } from '../../presentation/hooks/useSelectedProject';

interface TodoFormProps {
  currentView: 'today' | 'all' | 'project';
}

export function TodoForm({ currentView }: TodoFormProps) {
  const [isExpanded, setIsExpanded] = useState(false);
  const [title, setTitle] = useState('');
  const [description, setDescription] = useState('');
  const { selectedProjectId } = useSelectedProject();
  const { projects } = useProjects();
  const [projectId, setProjectId] = useState<string>(selectedProjectId || projects[0]?.id || '');
  const [priority, setPriority] = useState<1 | 2 | 3 | 4>(4);
  const [dueDate, setDueDate] = useState('');
  const { createTodo } = useTodos();
  const { user } = useAuth();

  useEffect(() => {
    // 현재 선택된 프로젝트가 목록에 없으면 첫 번째 프로젝트로 교체
    if (projectId && !projects.some(p => p.id === projectId)) {
      setProjectId(projects[0]?.id ?? '');
      return;
    }
    // 기본 프로젝트 ID가 바뀌면 동기화
    // when current view is project, sync to selectedProjectId
    if (currentView === 'project' && selectedProjectId && projectId !== selectedProjectId) {
      setProjectId(selectedProjectId);
      return;
    }
    // 기본값이 없고 아직 선택이 없을 때 첫 프로젝트로 설정
    if (!projectId && projects[0]?.id) {
      setProjectId(projects[0].id);
    }
  }, [selectedProjectId, projectId, projects, currentView]);

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    
    if (!title.trim() || !projectId || !user?.id) return;

    void createTodo({
      title: title.trim(),
      description: description.trim() || undefined,
      projectId,
      priority,
      dueDate: dueDate || undefined,
      completed: false,
      userId: user.id,
    });

    // Reset form
    setTitle('');
    setDescription('');
    setPriority(4);
    setDueDate('');
    setIsExpanded(false);
  };

  if (!isExpanded) {
    return (
      <button
        onClick={() => setIsExpanded(true)}
        className="w-full flex items-center gap-2 px-3 lg:px-4 py-3 text-neutral-500 hover:text-red-600 hover:bg-red-50 rounded-lg transition-colors border-2 border-dashed border-neutral-300 hover:border-red-300 touch-manipulation"
      >
        <Plus className="w-5 h-5" />
        <span>할 일 추가</span>
      </button>
    );
  }

  const selectedProject = projects.find(p => p.id === projectId);

  return (
    <form onSubmit={handleSubmit} className="bg-white border border-neutral-300 rounded-lg p-3 lg:p-4">
      <input
        type="text"
        value={title}
        onChange={(e) => setTitle(e.target.value)}
        placeholder="할 일 이름"
        className="w-full px-3 py-2.5 lg:py-2 border border-neutral-300 rounded-lg mb-2 focus:outline-none focus:ring-2 focus:ring-red-500 text-base"
        autoFocus
      />
      
      <textarea
        value={description}
        onChange={(e) => setDescription(e.target.value)}
        placeholder="설명"
        className="w-full px-3 py-2.5 lg:py-2 border border-neutral-300 rounded-lg mb-3 focus:outline-none focus:ring-2 focus:ring-red-500 resize-none text-base"
        rows={2}
      />

      <div className="flex flex-col lg:flex-row flex-wrap gap-2 mb-4">
        {/* Due Date */}
        <div className="relative flex-1 min-w-[140px]">
          <Calendar className="w-4 h-4 absolute left-3 top-1/2 -translate-y-1/2 text-neutral-400 pointer-events-none" />
          <input
            type="date"
            value={dueDate}
            onChange={(e) => setDueDate(e.target.value)}
            className="w-full pl-9 pr-3 py-2.5 lg:py-2 border border-neutral-300 rounded-lg text-neutral-700 focus:outline-none focus:ring-2 focus:ring-red-500 text-base"
          />
        </div>

        {/* Priority */}
        <div className="relative flex-1 min-w-[100px]">
          <Flag className="w-4 h-4 absolute left-3 top-1/2 -translate-y-1/2 text-neutral-400 pointer-events-none" />
          <select
            value={priority}
            onChange={(e) => setPriority(Number(e.target.value) as 1 | 2 | 3 | 4)}
            className="w-full pl-9 pr-3 py-2.5 lg:py-2 border border-neutral-300 rounded-lg text-neutral-700 focus:outline-none focus:ring-2 focus:ring-red-500 appearance-none cursor-pointer text-base"
          >
            {PRIORITY_OPTIONS.map(option => (
              <option key={option.value} value={option.value}>
                {option.label}
              </option>
            ))}
          </select>
        </div>

        {/* Project */}
        <div className="relative flex-1 min-w-[140px]">
          <Hash className="w-4 h-4 absolute left-3 top-1/2 -translate-y-1/2 pointer-events-none" style={{ color: selectedProject?.color }} />
          <select
            value={projectId}
            onChange={(e) => setProjectId(e.target.value)}
            className="w-full pl-9 pr-3 py-2.5 lg:py-2 border border-neutral-300 rounded-lg text-neutral-700 focus:outline-none focus:ring-2 focus:ring-red-500 appearance-none cursor-pointer text-base"
          >
            {projects.map(project => (
              <option key={project.id} value={project.id}>
                {project.name}
              </option>
            ))}
          </select>
        </div>
      </div>

      <div className="flex gap-2">
        <button
          type="submit"
          disabled={!title.trim()}
          className="flex-1 lg:flex-none px-4 py-2.5 lg:py-2 bg-red-500 text-white rounded-lg hover:bg-red-600 disabled:opacity-50 disabled:cursor-not-allowed transition-colors touch-manipulation"
        >
          추가
        </button>
        <button
          type="button"
          onClick={() => {
            setIsExpanded(false);
            setTitle('');
            setDescription('');
            setPriority(4);
            setDueDate('');
          }}
          className="px-4 py-2.5 lg:py-2 text-neutral-600 hover:bg-neutral-100 rounded-lg transition-colors touch-manipulation"
        >
          취소
        </button>
      </div>
    </form>
  );
}
