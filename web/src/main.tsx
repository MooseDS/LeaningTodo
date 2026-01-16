import React from 'react';
import ReactDOM from 'react-dom/client';
import { BrowserRouter } from 'react-router-dom';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { HelmetProvider } from 'react-helmet-async';
import { ErrorBoundary } from 'react-error-boundary';
import App from './App';
import { SelectedProjectProvider } from './presentation/hooks/useSelectedProject';
import './index.css';
import { initErrorReporter, reportError } from './application/services/errorReporter';

const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      retry: 1,
      retryDelay: (attemptIndex: number) => Math.min(1000 * 2 ** attemptIndex, 30000),
      refetchOnWindowFocus: false,
    },
    mutations: {
      retry: 1,
      retryDelay: (attemptIndex: number) => Math.min(1000 * 2 ** attemptIndex, 30000),
    },
  },
});

ReactDOM.createRoot(document.getElementById('root') as HTMLElement).render(
  <React.StrictMode>
    <HelmetProvider>
      <QueryClientProvider client={queryClient}>
        <BrowserRouter>
          <ErrorBoundary
            FallbackComponent={() => (
              <div className="p-6">
                <h2 className="text-lg font-semibold">문제가 발생했습니다.</h2>
                <p className="mt-2">앱을 새로고침하여 문제를 해결해 보세요.</p>
                <div className="mt-4">
                  <button onClick={() => window.location.reload()} className="px-3 py-2 bg-red-500 text-white rounded">새로고침</button>
                </div>
              </div>
            )}
            onError={(error) => reportError(error, { source: 'ReactErrorBoundary' })}
          >
            <SelectedProjectProvider>
              <App />
            </SelectedProjectProvider>
          </ErrorBoundary>
        </BrowserRouter>
      </QueryClientProvider>
    </HelmetProvider>
  </React.StrictMode>,
);

// initialize reporter and global handlers
initErrorReporter();

window.addEventListener('unhandledrejection', (ev) => {
  reportError((ev as PromiseRejectionEvent).reason, { type: 'unhandledrejection' });
});

window.addEventListener('error', (ev) => {
  // `ev.error` may not exist on all Event types
  reportError((ev as ErrorEvent).error || (ev as ErrorEvent).message, { type: 'error' });
});


