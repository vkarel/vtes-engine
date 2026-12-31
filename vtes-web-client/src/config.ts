/** Default WebSocket gateway URL, overridable via {@code VITE_WS_URL}. */
export const DEFAULT_WS_URL: string = import.meta.env.VITE_WS_URL ?? 'ws://localhost:8080/ws';

/** Optional KRCG card metadata JSON URL override via {@code VITE_KRCG_DATA_URL}. */
export const KRCG_DATA_URL: string | undefined = import.meta.env.VITE_KRCG_DATA_URL;
