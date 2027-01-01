/** Default WebSocket gateway URL, overridable via {@code VITE_WS_URL}. */
export const DEFAULT_WS_URL: string = import.meta.env.VITE_WS_URL ?? 'ws://localhost:8080/ws';

/** Optional KRCG card metadata JSON URL override via {@code VITE_KRCG_DATA_URL}. */
export const KRCG_DATA_URL: string | undefined = import.meta.env.VITE_KRCG_DATA_URL;

/** Default relative endpoint returning live backend & gateway versions. */
export const SERVER_VERSION_URL = '/api/v1/frontend/version';

/** Static manifest emitted at build time describing the latest deployed web-client version. */
export const CLIENT_VERSION_URL = '/version.json';

/**
 * Formats a semantic version string with an optional CI build number as
 * {@code <baseVersion>+<buildNumber>}, or {@code <baseVersion>} when absent.
 */
export function formatVersion(baseVersion: string, buildNumber?: string | null): string {
  const base = baseVersion.trim() || 'dev';
  const build = buildNumber?.trim();
  return build ? `${base}+${build}` : base;
}

/** Distinct web-client (frontend) version compiled into this bundle. */
export const FRONTEND_VERSION: string = formatVersion(
  typeof __APP_BASE_VERSION__ === 'string' ? __APP_BASE_VERSION__ : 'dev',
  import.meta.env.VITE_BUILD_NUMBER,
);
