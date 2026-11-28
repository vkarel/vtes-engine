import { Assets, Texture } from 'pixi.js';

const FAILURE_RETRY_COOLDOWN_MS = 15_000;

const loadedTextures = new Map<string, Texture>();
const pendingLoads = new Map<string, Promise<Texture | null>>();
const failedTimestamps = new Map<string, number>();

function loadViaHtmlImage(url: string): Promise<Texture | null> {
  if (typeof Image === 'undefined') {
    return Promise.resolve(null);
  }
  return new Promise((resolve) => {
    const img = new Image();
    img.crossOrigin = 'anonymous';
    img.onload = () => {
      try {
        resolve(Texture.from(img));
      } catch {
        resolve(null);
      }
    };
    img.onerror = () => resolve(null);
    img.src = url;
  });
}

/**
 * Returns a cached non-destroyed PixiJS {@link Texture} for {@code url}, if available.
 */
export function getCachedCardTexture(url: string): Texture | null {
  const cached = loadedTextures.get(url);
  if (!cached) {
    return null;
  }
  if (cached.destroyed) {
    loadedTextures.delete(url);
    return null;
  }
  return cached;
}

/**
 * Asynchronously loads and caches a KRCG card texture using PixiJS {@code Assets.load}, falling
 * back to CORS-enabled HTML {@code Image} decoding when needed. Failed URLs observe a short
 * cooldown before retrying.
 */
export function loadCardTexture(url: string): Promise<Texture | null> {
  const existing = getCachedCardTexture(url);
  if (existing) {
    return Promise.resolve(existing);
  }

  const inFlight = pendingLoads.get(url);
  if (inFlight) {
    return inFlight;
  }

  const lastFailure = failedTimestamps.get(url);
  if (lastFailure !== undefined && Date.now() - lastFailure < FAILURE_RETRY_COOLDOWN_MS) {
    return Promise.resolve(null);
  }

  const promise = (async (): Promise<Texture | null> => {
    let resolved: Texture | null = null;
    try {
      const loaded = await Assets.load<Texture>({ src: url, loadParser: 'loadTextures' });
      if (loaded instanceof Texture && !loaded.destroyed) {
        resolved = loaded;
      }
    } catch {
      resolved = null;
    }

    if (!resolved) {
      resolved = await loadViaHtmlImage(url);
    }

    if (resolved && !resolved.destroyed) {
      loadedTextures.set(url, resolved);
      failedTimestamps.delete(url);
      return resolved;
    }

    failedTimestamps.set(url, Date.now());
    return null;
  })().finally(() => {
    pendingLoads.delete(url);
  });

  pendingLoads.set(url, promise);
  return promise;
}

/**
 * Clears cached card textures and failure cooldown state.
 */
export function clearCardTextureCache(): void {
  loadedTextures.clear();
  pendingLoads.clear();
  failedTimestamps.clear();
}
