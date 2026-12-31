import { defineConfig } from 'vitest/config';
import react from '@vitejs/plugin-react';

import packageJson from './package.json' with { type: 'json' };

export default defineConfig({
  plugins: [react()],
  define: {
    __APP_BASE_VERSION__: JSON.stringify(packageJson.version ?? '0.0.0'),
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
