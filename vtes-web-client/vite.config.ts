import { defineConfig, type Plugin } from 'vitest/config';
import react from '@vitejs/plugin-react';

import packageJson from './package.json' with { type: 'json' };

const appBaseVersion = (packageJson.version ?? '0.0.0').trim() || 'dev';

function formatBundleVersion(buildNumber?: string): string {
  const build = buildNumber?.trim();
  return build ? `${appBaseVersion}+${build}` : appBaseVersion;
}

function emitVersionManifest(): Plugin {
  let resolvedVersion = appBaseVersion;
  return {
    name: 'vtes-version-manifest',
    configResolved(config) {
      resolvedVersion = formatBundleVersion(
        typeof config.env?.VITE_BUILD_NUMBER === 'string' ? config.env.VITE_BUILD_NUMBER : undefined,
      );
    },
    configureServer(server) {
      server.middlewares.use('/version.json', (_req, res) => {
        res.setHeader('Content-Type', 'application/json; charset=utf-8');
        res.setHeader('Cache-Control', 'no-store, no-cache, must-revalidate');
        res.end(JSON.stringify({ version: resolvedVersion }));
      });
    },
    generateBundle() {
      this.emitFile({
        type: 'asset',
        fileName: 'version.json',
        source: `${JSON.stringify({ version: resolvedVersion })}\n`,
      });
    },
  };
}

export default defineConfig({
  plugins: [react(), emitVersionManifest()],
  define: {
    __APP_BASE_VERSION__: JSON.stringify(appBaseVersion),
  },
  build: {
    rolldownOptions: {
      output: {
        codeSplitting: {
          groups: [
            {
              name: 'pixi-rendering',
              test: /node_modules\/pixi\.js\/lib\/rendering\//,
              priority: 25,
            },
            {
              name: 'pixi-core',
              test: /node_modules\/(pixi\.js|@pixi|earcut|eventemitter3|parse-svg-path)/,
              priority: 20,
            },
            {
              name: 'react-redux',
              test: /node_modules\/(react|react-dom|scheduler|@reduxjs|redux|react-redux|immer|reselect)/,
              priority: 15,
            },
            {
              name: 'i18n',
              test: /node_modules\/(i18next|react-i18next)/,
              priority: 10,
            },
            {
              name: 'vendor',
              test: /node_modules/,
              priority: 1,
            },
          ],
        },
      },
    },
  },
  server: {
    port: 5173,
    proxy: {
      '/api': 'http://localhost:8080',
      '/ws': {
        target: 'ws://localhost:8080',
        ws: true,
      },
    },
  },
  test: {
    environment: 'node',
    globals: false,
  },
});
