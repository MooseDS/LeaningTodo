import React, { createContext, useContext, useState, useCallback } from 'react';

interface SelectedProjectContextValue {
  selectedProjectId: string;
  setSelectedProjectId: (id: string) => void;
  clearSelectedProject: () => void;
  toggleSelectedProject: (id: string) => void;
}

const SelectedProjectContext = createContext<SelectedProjectContextValue | null>(null);

export function SelectedProjectProvider({ children }: { children: React.ReactNode }) {
  const [selectedProjectId, setSelectedProjectIdState] = useState<string>('');

  const setSelectedProjectId = useCallback((id: string) => {
    setSelectedProjectIdState(id);
  }, []);

  const clearSelectedProject = useCallback(() => setSelectedProjectIdState(''), []);

  const toggleSelectedProject = useCallback((id: string) => {
    setSelectedProjectIdState((prev) => (prev === id ? '' : id));
  }, []);

  return (
    <SelectedProjectContext.Provider value={{ selectedProjectId, setSelectedProjectId, clearSelectedProject, toggleSelectedProject }}>
      {children}
    </SelectedProjectContext.Provider>
  );
}

export function useSelectedProject() {
  const ctx = useContext(SelectedProjectContext);
  if (!ctx) {
    throw new Error('useSelectedProject must be used within SelectedProjectProvider');
  }
  return ctx;
}

export default useSelectedProject;
