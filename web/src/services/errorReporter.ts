type Reporter = (error: unknown, context?: Record<string, unknown>) => void;

let externalReporter: Reporter | null = null;

// 외부 APM(sentry, datadog 등) 연동을 위한 초기화 함수
export function initErrorReporter(opts?: { reporter?: Reporter }) {
  externalReporter = opts?.reporter ?? null;
}

export function reportError(error: unknown, context?: Record<string, unknown>) {
  try {
    console.error('[ErrorReporter]', error, context ?? {});
    if (externalReporter) {
      externalReporter(error, context);
    }
  } catch (e) {
    // swallow errors from reporter
    console.error('[ErrorReporter] reporter failed', e);
  }
}
