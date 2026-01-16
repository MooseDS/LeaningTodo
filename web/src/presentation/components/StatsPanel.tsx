import { X, CheckCircle2, Circle, TrendingUp, Target } from 'lucide-react';
import type { Todo } from '../../domain/types/todo';
import type { Project } from '../../domain/types/project';

interface StatsPanelProps {
  todos: Todo[];
  projects: Project[];
  onClose: () => void;
}

export function StatsPanel({ todos, projects, onClose }: StatsPanelProps) {
  const totalTodos = todos.length;
  const completedTodos = todos.filter(todo => todo.completed).length;
  const activeTodos = totalTodos - completedTodos;
  const completionRate = totalTodos > 0 ? Math.round((completedTodos / totalTodos) * 100) : 0;

  // Priority breakdown
  const priorityStats = {
    1: todos.filter(todo => !todo.completed && todo.priority === 1).length,
    2: todos.filter(todo => !todo.completed && todo.priority === 2).length,
    3: todos.filter(todo => !todo.completed && todo.priority === 3).length,
  };

  // Project stats
  const projectStats = projects.map(project => ({
    ...project,
    completed: todos.filter(todo => todo.projectId === project.id && todo.completed).length,
    active: todos.filter(todo => todo.projectId === project.id && !todo.completed).length,
    total: todos.filter(todo => todo.projectId === project.id).length,
  }));

  return (
    <div className="fixed inset-0 bg-black/50 flex items-center justify-center z-50 p-4">
      <div className="bg-white rounded-2xl shadow-2xl w-full max-w-2xl max-h-[90vh] overflow-hidden flex flex-col">
        <header className="flex items-center justify-between p-4 lg:p-6 border-b border-neutral-200">
          <h2 className="text-neutral-900">통계</h2>
          <button
            onClick={onClose}
            className="p-2 hover:bg-neutral-100 rounded-lg transition-colors touch-manipulation"
          >
            <X className="w-5 h-5" />
          </button>
        </header>

        <div className="flex-1 overflow-y-auto p-4 lg:p-6">
          {/* Overview Stats */}
          <div className="grid grid-cols-2 gap-3 lg:gap-4 mb-6 lg:mb-8">
            <div className="bg-gradient-to-br from-red-50 to-red-100 rounded-xl p-4 lg:p-6">
              <div className="flex items-center gap-2 lg:gap-3 mb-2">
                <CheckCircle2 className="w-5 h-5 lg:w-6 lg:h-6 text-red-600" />
                <span className="text-neutral-600 text-sm lg:text-base">완료된 할 일</span>
              </div>
              <p className="text-red-900">{completedTodos}</p>
            </div>

            <div className="bg-gradient-to-br from-blue-50 to-blue-100 rounded-xl p-4 lg:p-6">
              <div className="flex items-center gap-2 lg:gap-3 mb-2">
                <Circle className="w-5 h-5 lg:w-6 lg:h-6 text-blue-600" />
                <span className="text-neutral-600 text-sm lg:text-base">진행 중인 할 일</span>
              </div>
              <p className="text-blue-900">{activeTodos}</p>
            </div>

            <div className="bg-gradient-to-br from-green-50 to-green-100 rounded-xl p-4 lg:p-6">
              <div className="flex items-center gap-2 lg:gap-3 mb-2">
                <TrendingUp className="w-5 h-5 lg:w-6 lg:h-6 text-green-600" />
                <span className="text-neutral-600 text-sm lg:text-base">완료율</span>
              </div>
              <p className="text-green-900">{completionRate}%</p>
            </div>

            <div className="bg-gradient-to-br from-purple-50 to-purple-100 rounded-xl p-4 lg:p-6">
              <div className="flex items-center gap-2 lg:gap-3 mb-2">
                <Target className="w-5 h-5 lg:w-6 lg:h-6 text-purple-600" />
                <span className="text-neutral-600 text-sm lg:text-base">전체 할 일</span>
              </div>
              <p className="text-purple-900">{totalTodos}</p>
            </div>
          </div>

          {/* Priority Stats */}
          <div className="mb-6 lg:mb-8">
            <h3 className="text-neutral-900 mb-3 lg:mb-4">우선순위별 할 일</h3>
            <div className="space-y-2 lg:space-y-3">
              <div className="flex items-center justify-between p-3 lg:p-4 bg-red-50 rounded-lg">
                <div className="flex items-center gap-2 lg:gap-3">
                  <div className="w-3 h-3 rounded-full bg-red-600"></div>
                  <span className="text-neutral-700 text-sm lg:text-base">Priority 1 (높음)</span>
                </div>
                <span className="text-neutral-900">{priorityStats[1]}</span>
              </div>
              
              <div className="flex items-center justify-between p-3 lg:p-4 bg-orange-50 rounded-lg">
                <div className="flex items-center gap-2 lg:gap-3">
                  <div className="w-3 h-3 rounded-full bg-orange-600"></div>
                  <span className="text-neutral-700 text-sm lg:text-base">Priority 2 (중간)</span>
                </div>
                <span className="text-neutral-900">{priorityStats[2]}</span>
              </div>
              
              <div className="flex items-center justify-between p-3 lg:p-4 bg-blue-50 rounded-lg">
                <div className="flex items-center gap-2 lg:gap-3">
                  <div className="w-3 h-3 rounded-full bg-blue-600"></div>
                  <span className="text-neutral-700 text-sm lg:text-base">Priority 3 (낮음)</span>
                </div>
                <span className="text-neutral-900">{priorityStats[3]}</span>
              </div>
            </div>
          </div>

          {/* Project Stats */}
          <div>
            <h3 className="text-neutral-900 mb-3 lg:mb-4">프로젝트별 할 일</h3>
            <div className="space-y-2 lg:space-y-3">
              {projectStats.map(project => (
                <div key={project.id} className="p-3 lg:p-4 bg-neutral-50 rounded-lg">
                  <div className="flex items-center justify-between mb-2">
                    <div className="flex items-center gap-2">
                      <div className="w-3 h-3 rounded-full" style={{ backgroundColor: project.color }}></div>
                      <span className="text-neutral-900 text-sm lg:text-base">{project.name}</span>
                    </div>
                    <span className="text-neutral-600 text-sm lg:text-base">
                      {project.completed}/{project.total}
                    </span>
                  </div>
                  
                  {project.total > 0 && (
                    <div className="w-full bg-neutral-200 rounded-full h-2">
                      <div
                        className="h-2 rounded-full transition-all"
                        style={{
                          width: `${(project.completed / project.total) * 100}%`,
                          backgroundColor: project.color,
                        }}
                      ></div>
                    </div>
                  )}
                </div>
              ))}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
