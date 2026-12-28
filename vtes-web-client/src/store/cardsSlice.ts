import { createAsyncThunk, createSlice } from '@reduxjs/toolkit';

import type { ClientEntity, KrcgCard, KrcgCardI18nEntry, RawKrcgCard } from '../types/protocol';

export const DEFAULT_KRCG_DATA_URL = 'https://static.krcg.org/data/vtes.json';
export const DEFAULT_BACKEND_CARDS_URL = '/api/v1/frontend/cards';
export const KRCG_FETCH_TIMEOUT_MS = 10_000;
export const CRYPT_CARD_BACK_URL = 'https://static.krcg.org/card/cardbackcrypt.jpg';
export const LIBRARY_CARD_BACK_URL = 'https://static.krcg.org/card/cardbacklibrary.jpg';

export interface CardsState {
  status: 'idle' | 'loading' | 'loaded' | 'failed';
  cardsById: Record<string, KrcgCard>;
  count: number;
  error: string | null;
}

const initialState: CardsState = {
  status: 'idle',
  cardsById: {},
  count: 0,
  error: null,
};

function normalizeStringList(value: string | string[] | undefined): string[] | undefined {
  if (Array.isArray(value)) {
    const cleaned = value.map((item) => item.trim()).filter(Boolean);
    return cleaned.length > 0 ? cleaned : undefined;
  }
  if (typeof value === 'string') {
    const trimmed = value.trim();
    return trimmed ? [trimmed] : undefined;
  }
  return undefined;
}

function normalizeDisciplineRequirement(
  value: RawKrcgCard['discipline_requirement'],
): string[] | undefined {
  if (!value) {
    return undefined;
  }
  if (typeof value === 'object' && !Array.isArray(value)) {
    return normalizeStringList(value.disciplines);
  }
  return normalizeStringList(value);
}

function resolveCardUrl(entry: RawKrcgCard): string | null {
  if (typeof entry.url === 'string' && entry.url.trim().length > 0) {
    return entry.url.trim();
  }
  if (Array.isArray(entry.prints)) {
    for (const print of entry.prints) {
      if (typeof print?.url === 'string' && print.url.trim().length > 0) {
        return print.url.trim();
      }
    }
  }
  return null;
}

/**
 * Normalizes raw KRCG catalog entries into a string-ID lookup map matching {@code ClientEntity.cardId}.
 */
export function normalizeKrcgCatalog(rawCards: RawKrcgCard[]): Record<string, KrcgCard> {
  const byId: Record<string, KrcgCard> = {};
  for (const entry of rawCards) {
    if (entry.id === undefined || entry.id === null) {
      continue;
    }
    const baseName =
      (typeof entry.printed_name === 'string' ? entry.printed_name.trim() : '') ||
      (typeof entry.name === 'string' ? entry.name.trim() : '');
    const url = resolveCardUrl(entry) ?? '';
    if (!baseName) {
      continue;
    }

    const suffix = typeof entry.suffix === 'string' ? entry.suffix.trim() : '';
    const displayName =
      suffix && !baseName.endsWith(`(${suffix})`) ? `${baseName} (${suffix})` : baseName;
    const rawText = typeof entry.text === 'string' ? entry.text : entry.card_text;
    const cardText = typeof rawText === 'string' && rawText.trim().length > 0 ? rawText : undefined;
    const clans =
      normalizeStringList(entry.clans) ??
      normalizeStringList(entry.clan) ??
      normalizeStringList(entry.clan_requirement);
    const disciplines =
      normalizeStringList(entry.disciplines) ??
      normalizeDisciplineRequirement(entry.discipline_requirement);
    const group = typeof entry.group === 'string' && entry.group.trim().length > 0
      ? entry.group.trim()
      : undefined;
    const title = typeof entry.title === 'string' && entry.title.trim().length > 0
      ? entry.title.trim()
      : undefined;
    const kind = typeof entry.kind === 'string' && entry.kind.trim().length > 0
      ? entry.kind.trim()
      : undefined;
    const cost =
      typeof entry.cost === 'string'
        ? entry.cost.trim() || undefined
        : typeof entry.cost === 'number'
          ? String(entry.cost)
          : undefined;

    const aliasSet = new Set<string>();
    const pushAlias = (raw: unknown) => {
      if (typeof raw === 'string') {
        const trimmed = raw.trim();
        if (trimmed && trimmed !== displayName) {
          aliasSet.add(trimmed);
        }
      }
    };
    pushAlias(entry._name);
    pushAlias(entry.name);
    pushAlias(entry.printed_name);
    if (Array.isArray(entry.name_variants)) {
      for (const variant of entry.name_variants) {
        pushAlias(variant);
      }
    }

    let i18nMap: Record<string, KrcgCardI18nEntry> | undefined;
    if (entry._i18n && typeof entry._i18n === 'object' && !Array.isArray(entry._i18n)) {
      const parsed: Record<string, KrcgCardI18nEntry> = {};
      for (const [rawLang, rawValue] of Object.entries(entry._i18n)) {
        if (!rawValue || typeof rawValue !== 'object') {
          continue;
        }
        const lang = rawLang.trim().toLowerCase();
        if (!lang) {
          continue;
        }
        const i18nName = typeof rawValue.name === 'string' ? rawValue.name.trim() : '';
        const rawI18nText =
          typeof rawValue.card_text === 'string' ? rawValue.card_text : rawValue.text;
        const i18nText =
          typeof rawI18nText === 'string' && rawI18nText.trim().length > 0
            ? rawI18nText
            : undefined;
        const i18nUrl =
          typeof rawValue.url === 'string' && rawValue.url.trim().length > 0
            ? rawValue.url.trim()
            : undefined;
        if (i18nName) {
          pushAlias(i18nName);
        }
        if (i18nName || i18nText || i18nUrl) {
          parsed[lang] = {
            ...(i18nName ? { name: i18nName } : {}),
            ...(i18nText ? { cardText: i18nText } : {}),
            ...(i18nUrl ? { url: i18nUrl } : {}),
          };
        }
      }
      if (Object.keys(parsed).length > 0) {
        i18nMap = parsed;
      }
    }

    const searchAliases = aliasSet.size > 0 ? Array.from(aliasSet) : undefined;

    const id = String(entry.id);
    byId[id] = {
      id,
      name: displayName,
      printedName: baseName,
      suffix: suffix || undefined,
      kind,
      url,
      types: Array.isArray(entry.types) ? entry.types : [],
      clans,
      capacity: typeof entry.capacity === 'number' ? entry.capacity : undefined,
      cardText,
      disciplines,
      group,
      title,
      advanced: typeof entry.advanced === 'boolean' ? entry.advanced : undefined,
      cost,
      ...(searchAliases ? { searchAliases } : {}),
      ...(typeof entry.implemented === 'boolean' ? { implemented: entry.implemented } : {}),
      ...(i18nMap ? { i18n: i18nMap } : {}),
    };
  }
  return byId;
}

async function fetchJsonWithTimeout(url: string, timeoutMs: number): Promise<unknown> {
  const controller = typeof AbortController !== 'undefined' ? new AbortController() : null;
  const timer =
    controller !== null
      ? globalThis.setTimeout(() => {
          controller.abort();
        }, timeoutMs)
      : null;
  try {
    const response = await fetch(
      url,
      controller ? { signal: controller.signal } : undefined,
    );
    if (!response.ok) {
      throw new Error(`Failed to fetch KRCG catalog: HTTP ${response.status}`);
    }
    const payload: unknown = await response.json();
    if (!Array.isArray(payload)) {
      throw new Error('Unexpected KRCG catalog payload: expected JSON array');
    }
    return payload;
  } finally {
    if (timer !== null) {
      globalThis.clearTimeout(timer);
    }
  }
}

export const loadKrcgCards = createAsyncThunk<Record<string, KrcgCard>, string | undefined>(
  'cards/loadKrcgCards',
  async (url) => {
    const targetUrl = url && url.trim().length > 0 ? url.trim() : DEFAULT_KRCG_DATA_URL;
    try {
      const payload = await fetchJsonWithTimeout(targetUrl, KRCG_FETCH_TIMEOUT_MS);
      const catalog = normalizeKrcgCatalog(payload as RawKrcgCard[]);
      if (targetUrl !== DEFAULT_BACKEND_CARDS_URL) {
        try {
          const backendPayload = await fetchJsonWithTimeout(DEFAULT_BACKEND_CARDS_URL, 5_000);
          for (const raw of backendPayload as RawKrcgCard[]) {
            if (raw.id !== undefined && raw.id !== null && typeof raw.implemented === 'boolean') {
              const existing = catalog[String(raw.id)];
              if (existing) {
                existing.implemented = raw.implemented;
              }
            }
          }
        } catch {
          // Non-fatal: keep KRCG catalog without implemented metadata when backend is unavailable
        }
      }
      return catalog;
    } catch (primaryError) {
      if (targetUrl !== DEFAULT_BACKEND_CARDS_URL) {
        try {
          const fallbackPayload = await fetchJsonWithTimeout(DEFAULT_BACKEND_CARDS_URL, 5_000);
          return normalizeKrcgCatalog(fallbackPayload as RawKrcgCard[]);
        } catch {
          // Fall through and report primary error if backend fallback also fails
        }
      }
      throw primaryError;
    }
  },
);

const cardsSlice = createSlice({
  name: 'cards',
  initialState,
  reducers: {},
  extraReducers: (builder) => {
    builder
      .addCase(loadKrcgCards.pending, (state) => {
        state.status = 'loading';
        state.error = null;
      })
      .addCase(loadKrcgCards.fulfilled, (state, action) => {
        state.status = 'loaded';
        state.cardsById = action.payload;
        state.count = Object.keys(action.payload).length;
        state.error = null;
      })
      .addCase(loadKrcgCards.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.error.message ?? 'Failed to load KRCG cards catalog';
      });
  },
});

export const selectCardById = (
  state: { cards: CardsState },
  cardId: string | null | undefined,
): KrcgCard | null => {
  if (!cardId) {
    return null;
  }
  return state.cards.cardsById[cardId] ?? null;
};

export const selectCardImageUrl = (
  state: { cards: CardsState },
  cardId: string | null | undefined,
): string | null => {
  return selectCardById(state, cardId)?.url ?? null;
};

/**
 * Resolves the artwork or card-back URL for a table entity, falling back to
 * {@link CRYPT_CARD_BACK_URL} for other players' face-down uncontrolled crypt cards
 * and {@link CRYPT_CARD_BACK_URL} / {@link LIBRARY_CARD_BACK_URL} for contested out-of-play cards.
 */
export function resolveEntityCardImageUrl(
  entity: Pick<ClientEntity, 'region' | 'cardId'> | null | undefined,
  krcgCard: (Pick<KrcgCard, 'url'> & Partial<Pick<KrcgCard, 'types' | 'group'>>) | null | undefined,
): string | null {
  if (!entity) {
    return null;
  }
  if (entity.region === 'UNCONTROLLED' && !entity.cardId) {
    return CRYPT_CARD_BACK_URL;
  }
  if (entity.region === 'CONTESTED') {
    const isCrypt = Boolean(
      krcgCard?.types?.some((t) => t === 'Vampire' || t === 'Imbued') ||
        (krcgCard?.group !== undefined && krcgCard?.group !== null) ||
        entity.cardId?.startsWith('2'),
    );
    return isCrypt ? CRYPT_CARD_BACK_URL : LIBRARY_CARD_BACK_URL;
  }
  return krcgCard?.url ? krcgCard.url : null;
}

function lookupCardI18nEntry(
  card: KrcgCard | null | undefined,
  language: string,
): KrcgCardI18nEntry | undefined {
  if (!card?.i18n || !language) {
    return undefined;
  }
  const normalized = language.trim().toLowerCase();
  if (!normalized) {
    return undefined;
  }
  if (card.i18n[normalized]) {
    return card.i18n[normalized];
  }
  const base = normalized.split('-')[0];
  return base ? card.i18n[base] : undefined;
}

/**
 * Resolves the localized card name for {@code language} (exact or primary subtag),
 * falling back to the canonical English {@code card.name}.
 */
export function resolveLocalizedCardName(
  card: KrcgCard | null | undefined,
  language: string,
): string | undefined {
  if (!card) {
    return undefined;
  }
  return lookupCardI18nEntry(card, language)?.name ?? card.name;
}

/**
 * Resolves the localized card text for {@code language} (exact or primary subtag),
 * falling back to the canonical English {@code card.cardText}.
 */
export function resolveLocalizedCardText(
  card: KrcgCard | null | undefined,
  language: string,
): string | undefined {
  if (!card) {
    return undefined;
  }
  return lookupCardI18nEntry(card, language)?.cardText ?? card.cardText;
}

/**
 * Resolves the localized card image URL for {@code language} (exact or primary subtag),
 * falling back to the canonical {@code card.url}.
 */
export function resolveLocalizedCardUrl(
  card: KrcgCard | null | undefined,
  language: string,
): string | undefined {
  if (!card) {
    return undefined;
  }
  return lookupCardI18nEntry(card, language)?.url ?? card.url;
}

export const selectCardsStatus = (state: { cards: CardsState }): CardsState['status'] =>
  state.cards.status;

export const selectCardsCount = (state: { cards: CardsState }): number => state.cards.count;

export const selectCardsError = (state: { cards: CardsState }): string | null => state.cards.error;

export default cardsSlice.reducer;
