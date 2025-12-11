import { Calendar, Inbox, ListTodo, BarChart3, LogOut, User, ChevronDown } from 'lucide-react';
import { ProjectList } from '../features/projects/ProjectList';
import type { Project, ViewType } from '../types/project';
import { useAuth } from '../contexts/AuthContext';
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuTrigger,
} from './dropdown-menu';

interface SidebarProps {
  projects: Project[];
  currentView: ViewType;
  selectedProjectId: string;
  onViewChange: (view: ViewType, projectId?: string) => void;
  onAddProject: (name: string, color: string) => void;
  onDeleteProject: (id: string) => void;
  completedCount: number;
  totalCount: number;
  onShowStats: () => void;
  isOpen: boolean;
  onClose: () => void;
}

export function Sidebar({
  projects,
  currentView,
  selectedProjectId,
  onViewChange,
  onAddProject,
  onDeleteProject,
  completedCount,
  totalCount,
  onShowStats,
  isOpen,
  onClose,
}: SidebarProps) {
  const { user, signOut } = useAuth();
  const inboxProject = projects.find(p => p.id === 'inbox');
  const customProjects = projects.filter(p => p.id !== 'inbox');

  return (
    <aside className={`
      fixed lg:static inset-y-0 left-0 z-40
      w-80 bg-neutral-100 border-r border-neutral-200 flex flex-col
      transform transition-transform duration-300 ease-in-out
      ${isOpen ? 'translate-x-0' : '-translate-x-full lg:translate-x-0'}
    `}>
      <div className="p-6">
        <div className="flex items-center justify-between mb-8">
          <div className="flex items-center gap-2 flex-1 min-w-0">
            {user && (
              <DropdownMenu>
                <DropdownMenuTrigger asChild>
                  <button className="w-8 h-8 bg-red-500 rounded-lg flex items-center justify-center flex-shrink-0 hover:bg-red-600 transition-colors">
                    <User className="w-5 h-5 text-white" />
                  </button>
                </DropdownMenuTrigger>
                <DropdownMenuContent align="start" className="w-48">
                  <DropdownMenuItem onClick={signOut} className="text-red-600 cursor-pointer">
                    <LogOut className="w-4 h-4 mr-2" />
                    로그아웃
                  </DropdownMenuItem>
                </DropdownMenuContent>
              </DropdownMenu>
            )}
            {user && (
              <h2 className="text-neutral-900 truncate">{user.nickname}</h2>
            )}
          </div>
          <button
            onClick={onClose}
            className="lg:hidden p-2 hover:bg-neutral-200 rounded-lg transition-colors"
          >
            <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
            </svg>
          </button>
        </div>

        <nav className="space-y-1">
          <button
            onClick={() => onViewChange('today')}
            className={`w-full flex items-center gap-3 px-3 py-2 rounded-lg transition-colors ${
              currentView === 'today'
                ? 'bg-red-50 text-red-600'
                : 'text-neutral-700 hover:bg-neutral-200'
            }`}
          >
            <Calendar className="w-5 h-5" />
            <span>오늘</span>
          </button>

          <button
            onClick={() => onViewChange('all')}
            className={`w-full flex items-center gap-3 px-3 py-2 rounded-lg transition-colors ${
              currentView === 'all'
                ? 'bg-red-50 text-red-600'
                : 'text-neutral-700 hover:bg-neutral-200'
            }`}
          >
            <Inbox className="w-5 h-5" />
            <span>전체</span>
          </button>
        </nav>
      </div>

      <div className="flex-1 overflow-y-auto px-6">
        <ProjectList
          projects={customProjects}
          inboxProject={inboxProject}
          selectedProjectId={selectedProjectId}
          currentView={currentView}
          onViewChange={onViewChange}
          onAddProject={onAddProject}
          onDeleteProject={onDeleteProject}
        />
      </div>

      <div className="p-6 border-t border-neutral-200">
        <button
          onClick={onShowStats}
          className="w-full flex items-center justify-between px-3 py-2 rounded-lg text-neutral-700 hover:bg-neutral-200 transition-colors"
        >
          <div className="flex items-center gap-3">
            <BarChart3 className="w-5 h-5" />
            <span>통계</span>
          </div>
          <span className="text-neutral-500">
            {completedCount}/{totalCount}
          </span>
        </button>
      </div>
    </aside>
  );
}