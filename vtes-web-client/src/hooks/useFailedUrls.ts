import { useCallback, useState } from 'react';

/**
 * Tracks image/icon URLs that failed to load so components can fall back to text badges cleanly.
 */
export function useFailedUrls(): {
  failedUrls: Record<string, boolean>;
  markFailed: (url: string) => void;
  resetFailed: () => void;
} {
  const [failedUrls, setFailedUrls] = useState<Record<string, boolean>>({});
  const markFailed = useCallback((url: string) => {
    setFailedUrls((prev) => (prev[url] ? prev : { ...prev, [url]: true }));
  }, []);
  const resetFailed = useCallback(() => {
    setFailedUrls({});
  }, []);
  return { failedUrls, markFailed, resetFailed };
}
