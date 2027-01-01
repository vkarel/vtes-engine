import { useCallback, useEffect, useState } from 'react';

import { CLIENT_VERSION_URL, FRONTEND_VERSION } from '../config';

const DEFAULT_POLL_INTERVAL_MS = 60_000;

export interface ClientUpdateState {
  availableVersion: string | null;
  isDismissed: boolean;
  dismiss: () => void;
  applyUpdate: () => void;
}

/**
 * Fetches {@code /version.json} with caching disabled and returns the deployed version string when
 * it differs from {@code currentVersion}, or {@code null} when up-to-date or unreachable.
 */
export async function checkForClientUpdate(
  currentVersion: string,
  fetchImpl: typeof fetch = globalThis.fetch,
  manifestUrl: string = CLIENT_VERSION_URL,
): Promise<string | null> {
  const normalizedCurrent = currentVersion.trim();
  if (!normalizedCurrent || typeof fetchImpl !== 'function') {
    return null;
  }
  const separator = manifestUrl.includes('?') ? '&' : '?';
  const cacheBustedUrl = `${manifestUrl}${separator}t=${Date.now()}`;
  try {
    const response = await fetchImpl(cacheBustedUrl, {
      cache: 'no-store',
      headers: { Accept: 'application/json' },
    });
    if (!response.ok) {
      return null;
    }
    const payload = (await response.json()) as { version?: unknown } | null;
    const remoteVersion =
      payload && typeof payload.version === 'string' ? payload.version.trim() : '';
    if (!remoteVersion || remoteVersion === normalizedCurrent) {
      return null;
    }
    return remoteVersion;
  } catch {
    return null;
  }
}

/**
 * Polls {@code /version.json} periodically (while the tab is visible) and on window focus to
 * detect newly deployed web-client builds.
 */
export function useClientUpdateCheck(
  currentVersion: string = FRONTEND_VERSION,
  pollIntervalMs: number = DEFAULT_POLL_INTERVAL_MS,
): ClientUpdateState {
  const [availableVersion, setAvailableVersion] = useState<string | null>(null);
  const [dismissedVersion, setDismissedVersion] = useState<string | null>(null);

  useEffect(() => {
    let cancelled = false;

    const runCheck = () => {
      if (typeof document !== 'undefined' && document.visibilityState === 'hidden') {
        return;
      }
      void checkForClientUpdate(currentVersion).then((remoteVersion) => {
        if (!cancelled && remoteVersion) {
          setAvailableVersion(remoteVersion);
        }
      });
    };

    runCheck();
    const timer = globalThis.setInterval(runCheck, pollIntervalMs);

    const handleVisibilityOrFocus = () => {
      if (typeof document === 'undefined' || document.visibilityState === 'visible') {
        runCheck();
      }
    };

    if (typeof window !== 'undefined') {
      window.addEventListener('focus', handleVisibilityOrFocus);
    }
    if (typeof document !== 'undefined') {
      document.addEventListener('visibilitychange', handleVisibilityOrFocus);
    }

    return () => {
      cancelled = true;
      globalThis.clearInterval(timer);
      if (typeof window !== 'undefined') {
        window.removeEventListener('focus', handleVisibilityOrFocus);
      }
      if (typeof document !== 'undefined') {
        document.removeEventListener('visibilitychange', handleVisibilityOrFocus);
      }
    };
  }, [currentVersion, pollIntervalMs]);

  const dismiss = useCallback(() => {
    if (availableVersion) {
      setDismissedVersion(availableVersion);
    }
  }, [availableVersion]);

  const applyUpdate = useCallback(() => {
    if (typeof window !== 'undefined') {
      window.location.reload();
    }
  }, []);

  return {
    availableVersion,
    isDismissed: Boolean(availableVersion && dismissedVersion === availableVersion),
    dismiss,
    applyUpdate,
  };
}
