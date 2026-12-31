/// <reference types="vite/client" />

declare const __APP_BASE_VERSION__: string;

interface ImportMetaEnv {
  readonly VITE_WS_URL?: string;
  readonly VITE_API_BASE_URL?: string;
  readonly VITE_KRCG_DATA_URL?: string;
  readonly VITE_BUILD_NUMBER?: string;
}

interface ImportMeta {
  readonly env: ImportMetaEnv;
}
