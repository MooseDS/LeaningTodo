export class ApiError extends Error {
  public readonly cause?: unknown;
  public readonly code?: string;

  constructor(message: string, options?: { code?: string; cause?: unknown }) {
    super(message);
    this.name = 'ApiError';
    this.code = options?.code;
    this.cause = options?.cause;
  }
}
