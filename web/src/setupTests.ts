import '@testing-library/jest-dom';
import { afterEach } from 'vitest';
import { cleanup } from '@testing-library/react';

// Ensure cleanup between tests to avoid leaking DOM between cases
afterEach(() => {
  cleanup();
});
