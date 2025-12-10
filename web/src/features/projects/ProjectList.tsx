import { useState } from 'react';
import { Plus, Hash, Trash2, ChevronDown, ChevronRight } from 'lucide-react';
import { PROJECT_COLORS } from '../../lib/constants';
import type { Project, ViewType } from '../../types/project';

interface ProjectListProps {
  projects: Project[];
  inboxProject?: Project;
  selectedProjectId: string;
  currentView: ViewType;
  onViewChange: (view: ViewType, projectId?: string) => void;
  onAddProject: (name: string, color: string) => void;
  onDeleteProject: (id: string) => void;
}

export function ProjectList({
  projects,
  inboxProject,
  selectedProjectId,
  currentView,
  onViewChange,
  onAddProject,
  onDeleteProject,
}: ProjectListProps) {
  const [isExpanded, setIsExpanded] = useState(true);
  const [showAddForm, setShowAddForm] = useState(false);
  const [newProjectName, setNewProjectName] = useState('');
  const [selectedColor, setSelectedColor] = useState(PROJECT_COLORS[0]);

  const handleAddProject = (e: React.FormEvent) => {
    e.preventDefault();
    if (newProjectName.trim()) {
      onAddProject(newProjectName.trim(), selectedColor);
      setNewProjectName('');
      setShowAddForm(false);
      setSelectedColor(PROJECT_COLORS[0]);
    }
  };

  return (
    <div>
      <div className="flex items-center justify-between mb-3">
        <button
          onClick={() => setIsExpanded(!isExpanded)}
          className="flex items-center gap-2 text-neutral-600 hover:text-neutral-900 transition-colors"
        >
          {isExpanded ? (
            <ChevronDown className="w-4 h-4" />
          ) : (
            <ChevronRight className="w-4 h-4" />
          )}
          <span>프로젝트</span>
        </button>
        <button
          onClick={() => setShowAddForm(!showAddForm)}
          className="p-1 text-neutral-500 hover:text-neutral-900 hover:bg-neutral-200 rounded transition-colors"
        >
          <Plus className="w-4 h-4" />
        </button>
      </div>

      {isExpanded && (
        <div className="space-y-1">
          {/* Inbox Project */}
          {inboxProject && (
            <button
              onClick={() => onViewChange('project', inboxProject.id)}
              className={`w-full flex items-center justify-between gap-3 px-3 py-2 rounded-lg transition-colors group ${
                currentView === 'project' && selectedProjectId === inboxProject.id
                  ? 'bg-red-50 text-red-600'
                  : 'text-neutral-700 hover:bg-neutral-200'
              }`}
            >
              <div className="flex items-center gap-3 min-w-0">
                <Hash className="w-4 h-4 flex-shrink-0" style={{ color: inboxProject.color }} />
                <span className="truncate">{inboxProject.name}</span>
              </div>
              {inboxProject.todoCount > 0 && (
                <span className="text-neutral-500 flex-shrink-0">
                  {inboxProject.todoCount}
                </span>
              )}
            </button>
          )}

          {/* Custom Projects */}
          {projects.map(project => (
            <button
              key={project.id}
              onClick={() => onViewChange('project', project.id)}
              className={`w-full flex items-center justify-between gap-3 px-3 py-2 rounded-lg transition-colors group ${
                currentView === 'project' && selectedProjectId === project.id
                  ? 'bg-red-50 text-red-600'
                  : 'text-neutral-700 hover:bg-neutral-200'
              }`}
            >
              <div className="flex items-center gap-3 min-w-0">
                <Hash className="w-4 h-4 flex-shrink-0" style={{ color: project.color }} />
                <span className="truncate">{project.name}</span>
              </div>
              <div className="flex items-center gap-2 flex-shrink-0">
                {project.todoCount > 0 && (
                  <span className="text-neutral-500">{project.todoCount}</span>
                )}
                <button
                  onClick={(e) => {
                    e.stopPropagation();
                    onDeleteProject(project.id);
                  }}
                  className="opacity-0 group-hover:opacity-100 p-1 hover:bg-neutral-300 rounded transition-opacity"
                >
                  <Trash2 className="w-3 h-3" />
                </button>
              </div>
            </button>
          ))}

          {/* Add Project Form */}
          {showAddForm && (
            <form onSubmit={handleAddProject} className="mt-2 p-3 bg-white rounded-lg border border-neutral-300">
              <input
                type="text"
                value={newProjectName}
                onChange={(e) => setNewProjectName(e.target.value)}
                placeholder="프로젝트 이름"
                className="w-full px-3 py-2 border border-neutral-300 rounded-lg mb-3 focus:outline-none focus:ring-2 focus:ring-red-500"
                autoFocus
              />
              
              <div className="flex flex-wrap gap-2 mb-3">
                {PROJECT_COLORS.map(color => (
                  <button
                    key={color}
                    type="button"
                    onClick={() => setSelectedColor(color)}
                    className={`w-6 h-6 rounded-full transition-transform ${
                      selectedColor === color ? 'ring-2 ring-neutral-400 ring-offset-2 scale-110' : ''
                    }`}
                    style={{ backgroundColor: color }}
                  />
                ))}
              </div>

              <div className="flex gap-2">
                <button
                  type="submit"
                  className="flex-1 px-3 py-2 bg-red-500 text-white rounded-lg hover:bg-red-600 transition-colors"
                >
                  추가
                </button>
                <button
                  type="button"
                  onClick={() => {
                    setShowAddForm(false);
                    setNewProjectName('');
                  }}
                  className="px-3 py-2 text-neutral-600 hover:bg-neutral-100 rounded-lg transition-colors"
                >
                  취소
                </button>
              </div>
            </form>
          )}
        </div>
      )}
    </div>
  );
}
