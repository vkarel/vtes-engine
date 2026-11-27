import { createAsyncThunk, createSlice } from '@reduxjs/toolkit';

import type { KrcgCard, RawKrcgCard } from '../types/protocol';

export const DEFAULT_KRCG_DATA_URL = 'https://static.krcg.org/data/vtes.json';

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

/**
 * Normalizes raw KRCG catalog entries into a string-ID lookup map matching {@code ClientEntity.cardId}.
 */
export function normalizeKrcgCatalog(rawCards: RawKrcgCard[]): Record<string, KrcgCard> {
  const byId: Record<string, KrcgCard> = {};
  for (const entry of rawCards) {
    if (entry.id === undefined || entry.id === null || !entry.name || !entry.url) {
      continue;
    }
    const id = String(entry.id);
    byId[id] = {
      id,
      name: entry.name,
      url: entry.url,
      types: Array.isArray(entry.types) ? entry.types : [],
      clans: Array.isArray(entry.clans) ? entry.clans : undefined,
      capacity: typeof entry.capacity === 'number' ? entry.capacity : undefined,
      cardText: typeof entry.card_text === 'string' ? entry.card_text : undefined,
      disciplines: Array.isArray(entry.disciplines) ? entry.disciplines : undefined,
      group: typeof entry.group === 'string' ? entry.group : undefined,
    };
  }
  return byId;
}

export const loadKrcgCards = createAsyncThunk<Record<string, KrcgCard>, string | undefined>(
  'cards/loadKrcgCards',
  async (url = DEFAULT_KRCG_DATA_URL) => {
    const response = await fetch(url);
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

export const selectCardsStatus = (state: { cards: CardsState }): CardsState['status'] =>
  state.cards.status;

export const selectCardsCount = (state: { cards: CardsState }): number => state.cards.count;

export default cardsSlice.reducer;
