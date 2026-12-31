import { useEffect, useState } from 'react';

import { SERVER_VERSION_URL } from '../config';
import { DEFAULT_API_BASE_URL } from '../store/lobbySlice';

export interface ServerVersions {
  backend: string | null;
  gateway: string | null;
}

/**
 * Fetches the running backend and gateway version strings from {@code GET /api/v1/frontend/version}.
 * Silently falls back to {@code null} entries when the server is unreachable.
 */
export function useServerVersions(refreshTrigger?: string): ServerVersions {
  const [versions, setVersions] = useState<ServerVersions>({ backend: null, gateway: null });

  useEffect(() => {
    let cancelled = false;
    const url = `${DEFAULT_API_BASE_URL}${SERVER_VERSION_URL}`;

    fetch(url, { headers: { Accept: 'application/json' } })
      .then((res) => (res.ok ? res.json() : null))
      .then((data: { backend?: unknown; frontend?: unknown } | null) => {
        if (cancelled || !data) {
          return;
        }
        const backend =
          typeof data.backend === 'string' && data.backend.trim() ? data.backend.trim() : null;
        const gateway =
          typeof data.frontend === 'string' && data.frontend.trim() ? data.frontend.trim() : null;
        setVersions({ backend, gateway });
      })
      .catch(() => {
        // Ignore version lookup failures when server is offline
      });

    return () => {
      cancelled = true;
    };
  }, [refreshTrigger]);

  return versions;
}
