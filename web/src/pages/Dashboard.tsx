import { useState } from 'react';
import { Sidebar } from '../components/Sidebar';
import { StatsPanel } from '../components/StatsPanel';
import { TodoList } from '../features/todos/TodoList';
import { TodoForm } from '../features/todos/TodoForm';
import { useTodos } from '../hooks/useTodos';
import { useProjects } from '../hooks/useProjects';
import { useAuth } from '../contexts/AuthContext';
import { getTodayDate } from '../lib/utils';
import type { ViewType, CreateProjectInput } from '../types/project';
import type { CreateTodoInput } from '../types/todo';
import { toast } from 'sonner';

export function Dashboard() {
  const { todos, createTodo, updateTodo, deleteTodo, toggleTodo, isPending } = useTodos();
  const { projects, createProject, deleteProject } = useProjects();
  const { user } = useAuth();
  
  const [currentView, setCurrentView] = useState<ViewType>('today');
  const [selectedProjectId, setSelectedProjectId] = useState<string>('');
  const [showStats, setShowStats] = useState(false);
  const [isSidebarOpen, setIsSidebarOpen] = useState(false);

  const handleViewChange = (view: ViewType, projectId?: string) => {
    setCurrentView(view);
    if (projectId) {
      setSelectedProjectId(projectId);
    }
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

  const handleAddTodo = async (todo: Omit<CreateTodoInput, 'userId'>) => {
    if (!user?.id) {
      toast.error('사용자 정보가 없습니다.');
      return;
    }

    await createTodo({
      ...todo,
      userId: user.id,
    });
  };

  const handleDeleteProject = (id: string) => {
    deleteProject(id);
    if (selectedProjectId === id) {
      setSelectedProjectId('');
      setCurrentView('all');
    }
  };

  const getFilteredTodos = () => {
    const today = getTodayDate();
    
    switch (currentView) {
      case 'today':
        return todos.filter(
          todo =>
            !todo.completed &&
            (todo.dueDate === today || !todo.dueDate)
        );
      case 'all':
        return todos.filter(todo => !todo.completed);
      case 'project':
        return todos.filter(
          todo => todo.projectId === selectedProjectId && !todo.completed
        );
      default:
        return todos;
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
        selectedProjectId={selectedProjectId}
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
          <TodoList
            todos={getFilteredTodos()}
            projects={projects}
            onToggle={toggleTodo}
            onUpdate={updateTodo}
            onDelete={deleteTodo}
            isPending={isPending}
          />

          <TodoForm
            projects={projects}
            defaultProjectId={
              currentView === 'project'
                ? selectedProjectId
                : projects[0]?.id ?? ''
            }
            onAdd={handleAddTodo}
          />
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
