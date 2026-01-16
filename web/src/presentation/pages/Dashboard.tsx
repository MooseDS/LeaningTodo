import { useState } from 'react';
import { Sidebar } from '../components/Sidebar';
import { StatsPanel } from '../components/StatsPanel';
import { TodoList } from '../../features/todos/TodoList';
import { TodoForm } from '../../features/todos/TodoForm';
import { useProjects } from '../hooks/useProjects';
import { useTodos } from '../hooks/useTodos';
import { useAuth } from '../../contexts/AuthContext';
import { useSelectedProject } from '../hooks/useSelectedProject';
import { reportError } from '../../application/services/errorReporter';
import { SelectedProjectProvider } from '../hooks/useSelectedProject';
import type { ViewType, CreateProjectInput } from '../../domain/types/project';
import { toast } from 'sonner';

export function Dashboard() {
  const { projects, createProject, deleteProject } = useProjects();
  const { todos } = useTodos();
  const { user } = useAuth();
  
  const [currentView, setCurrentView] = useState<ViewType>('today');
  const [showStats, setShowStats] = useState(false);
  const [isSidebarOpen, setIsSidebarOpen] = useState(false);

  const handleViewChange = (view: ViewType, projectId?: string) => {
    setCurrentView(view);
    // selectedProjectId is managed by SelectedProjectProvider inside child components
    setIsSidebarOpen(false);
  };

  const handleAddProject = async (name: string, color: string) => {
    if (!user?.id) {
      toast.error('사용자 정보가 없습니다.');
      return;
    }

    const input: CreateProjectInput = {
      userId: user.id,
      name,
      color,
    };

    await createProject(input);
  };

  const { selectedProjectId, clearSelectedProject } = useSelectedProject();

  const handleDeleteProject = async (id: string) => {
    try {
      await deleteProject(id);
      if (selectedProjectId === id) {
        clearSelectedProject();
        setCurrentView('all');
      }
    } catch (err) {
      reportError(err, { op: 'Dashboard.deleteProject' });
      toast.error('프로젝트 삭제에 실패했습니다.');
    }
  };

  const getViewTitle = () => {
    switch (currentView) {
      case 'today':
        return '오늘';
      case 'all':
        return '전체';
      case 'project': {
        const project = projects.find(p => p.id === selectedProjectId);
        return project?.name || '프로젝트';
      }
      default:
        return '';
    }
  };

  const completedCount = todos.filter(todo => todo.completed).length;

  return (
    <div className="flex h-screen bg-neutral-50">
      {/* Mobile Overlay */}
      {isSidebarOpen && (
        <div
          className="fixed inset-0 bg-black/50 z-30 lg:hidden"
          onClick={() => setIsSidebarOpen(false)}
        />
      )}

      <Sidebar
        projects={projects}
        currentView={currentView}
        onViewChange={handleViewChange}
        onAddProject={handleAddProject}
        onDeleteProject={handleDeleteProject}
        completedCount={completedCount}
        totalCount={todos.length}
        onShowStats={() => setShowStats(true)}
        isOpen={isSidebarOpen}
        onClose={() => setIsSidebarOpen(false)}
      />

      <main className="flex-1 flex flex-col overflow-hidden">
        <header className="bg-white border-b border-neutral-200 px-4 lg:px-8 py-4 lg:py-6">
          <div className="flex items-center gap-3">
            <button
              onClick={() => setIsSidebarOpen(true)}
              className="lg:hidden p-2 hover:bg-neutral-100 rounded-lg transition-colors"
            >
              <svg className="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M4 6h16M4 12h16M4 18h16" />
              </svg>
            </button>
            <h1 className="text-neutral-900">{getViewTitle()}</h1>
          </div>
        </header>

        <div className="flex-1 overflow-y-auto px-4 lg:px-8 py-4 lg:py-6">
            <TodoList currentView={currentView} />
            <TodoForm currentView={currentView} />
        </div>
      </main>

      {showStats && (
        <StatsPanel
          todos={todos}
          projects={projects}
          onClose={() => setShowStats(false)}
        />
      )}
    </div>
  );
}
