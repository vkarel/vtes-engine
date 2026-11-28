import { createAsyncThunk, createSlice } from '@reduxjs/toolkit';

import type { ClientEntity, KrcgCard, RawKrcgCard } from '../types/protocol';

export const DEFAULT_KRCG_DATA_URL = 'https://static.krcg.org/data/vtes.json';
export const CRYPT_CARD_BACK_URL = 'https://static.krcg.org/card/cardbackcrypt.jpg';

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
    const url = resolveCardUrl(entry);
    if (!baseName || !url) {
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
      normalizeStringList(entry.disciplines) ?? normalizeStringList(entry.discipline_requirement);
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
    };
  }
  return byId;
}

export const loadKrcgCards = createAsyncThunk<Record<string, KrcgCard>, string | undefined>(
  'cards/loadKrcgCards',
  async (url) => {
    const targetUrl = url && url.trim().length > 0 ? url.trim() : DEFAULT_KRCG_DATA_URL;
    const response = await fetch(targetUrl);
    if (!response.ok) {
      throw new Error(`Failed to fetch KRCG catalog: HTTP ${response.status}`);
    }
    const payload: unknown = await response.json();
    if (!Array.isArray(payload)) {
      throw new Error('Unexpected KRCG catalog payload: expected JSON array');
    }
    return normalizeKrcgCatalog(payload as RawKrcgCard[]);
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
 * {@link CRYPT_CARD_BACK_URL} for other players' face-down uncontrolled crypt cards.
 */
export function resolveEntityCardImageUrl(
  entity: Pick<ClientEntity, 'region' | 'cardId'> | null | undefined,
  krcgCard: Pick<KrcgCard, 'url'> | null | undefined,
): string | null {
  if (!entity) {
    return null;
  }
  if (entity.region === 'UNCONTROLLED' && !entity.cardId) {
    return CRYPT_CARD_BACK_URL;
  }
  return krcgCard?.url ?? null;
}

export const selectCardsStatus = (state: { cards: CardsState }): CardsState['status'] =>
  state.cards.status;

export const selectCardsCount = (state: { cards: CardsState }): number => state.cards.count;

export const selectCardsError = (state: { cards: CardsState }): string | null => state.cards.error;

export default cardsSlice.reducer;
