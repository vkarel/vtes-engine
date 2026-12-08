import { type AttributeScope, findAttributeMetadata } from './scenarioAttributes';

export interface AttributeEntry {
  uid: string;
  key: string;
  value: string;
  isCustom?: boolean;
}

export interface DraftCard {
  uid: string;
  cardId: string;
  region: string;
  attachedToUid: string;
  attributes: AttributeEntry[];
}

export interface DraftPlayer {
  uid: string;
  playerExternalId: string;
  name: string;
  preconstructedDeckId: string;
  dealStartingCards: boolean;
  attributes: AttributeEntry[];
  cards: DraftCard[];
  cardSearch: string;
  selectedCardId: string;
  selectedRegion: string;
  selectedAttachedToUid: string;
}

export interface ScenarioDraft {
  phase: string;
  round: number;
  activePlayerIndex: number;
  gameAttributes: AttributeEntry[];
  players: DraftPlayer[];
}

export interface ScenarioFileCardV1 {
  clientId: string;
  cardId: string;
  region: string;
  attachedToClientId?: string;
  attributes?: Record<string, string>;
}

export interface ScenarioFilePlayerV1 {
  name: string;
  preconstructedDeckId?: string;
  dealStartingCards?: boolean;
  attributes?: Record<string, string>;
  cards?: ScenarioFileCardV1[];
}

export interface ScenarioFileV1 {
  version: 1;
  phase: string;
  round: number;
  activePlayerIndex: number;
  gameAttributes?: Record<string, string>;
  players: ScenarioFilePlayerV1[];
}

const VALID_PHASES = new Set(['UNLOCK', 'MASTER', 'MINION', 'INFLUENCE', 'DISCARD']);
const VALID_REGIONS = new Set([
  'READY',
  'UNCONTROLLED',
  'TORPOR',
  'HAND',
  'LIBRARY',
  'CRYPT',
  'ASH_HEAP',
  'IN_PLAY',
]);

function attributesToRecord(entries: AttributeEntry[]): Record<string, string> {
  const out: Record<string, string> = {};
  for (const entry of entries) {
    const key = entry.key.trim();
    if (key.length > 0) {
      out[key] = entry.value;
    }
  }
  return out;
}

function recordToAttributes(
  raw: unknown,
  scope: AttributeScope,
  createUid: () => string,
): AttributeEntry[] {
  if (!raw || typeof raw !== 'object' || Array.isArray(raw)) {
    return [];
  }
  const entries: AttributeEntry[] = [];
  for (const [key, val] of Object.entries(raw as Record<string, unknown>)) {
    const trimmedKey = key.trim();
    if (!trimmedKey) {
      continue;
    }
    const strValue =
      typeof val === 'string'
        ? val
        : typeof val === 'number' || typeof val === 'boolean'
          ? String(val)
          : '';
    const isKnown = findAttributeMetadata(scope, trimmedKey) !== undefined;
    entries.push({
      uid: createUid(),
      key: trimmedKey,
      value: strValue,
      ...(isKnown ? {} : { isCustom: true }),
    });
  }
  return entries;
}

/**
 * Serializes the current Scenario Builder state into a portable v1 JSON structure.
 */
export function serializeScenarioDraft(draft: ScenarioDraft): ScenarioFileV1 {
  return {
    version: 1,
    phase: draft.phase,
    round: Math.max(1, Math.floor(draft.round) || 1),
    activePlayerIndex: Math.max(
      0,
      Math.min(draft.players.length - 1, Math.floor(draft.activePlayerIndex) || 0),
    ),
    gameAttributes: attributesToRecord(draft.gameAttributes),
    players: draft.players.map((p) => ({
      name: p.name,
      ...(p.preconstructedDeckId.trim()
        ? {
            preconstructedDeckId: p.preconstructedDeckId.trim(),
            dealStartingCards: p.dealStartingCards,
          }
        : {}),
      attributes: attributesToRecord(p.attributes),
      cards: p.cards.map((c) => ({
        clientId: c.uid,
        cardId: c.cardId.trim(),
        region: c.region,
        ...(c.attachedToUid ? { attachedToClientId: c.attachedToUid } : {}),
        attributes: attributesToRecord(c.attributes),
      })),
    })),
  };
}

/**
 * Parses and validates a saved scenario JSON file, remapping card UIDs and attachment links
 * so the scenario can be loaded cleanly into {@code ScenarioBuilderPanel}.
 */
export function parseScenarioFile(
  rawText: string,
  createUid: () => string = () => globalThis.crypto.randomUUID(),
): ScenarioDraft {
  let parsed: unknown;
  try {
    parsed = JSON.parse(rawText);
  } catch {
    throw new Error('Invalid JSON file.');
  }
  if (!parsed || typeof parsed !== 'object' || Array.isArray(parsed)) {
    throw new Error('Scenario file must contain a JSON object.');
  }

  const obj = parsed as Record<string, unknown>;
  if (!Array.isArray(obj.players) || obj.players.length < 2) {
    throw new Error('Scenario file must contain at least 2 players.');
  }

  const phase =
    typeof obj.phase === 'string' && VALID_PHASES.has(obj.phase) ? obj.phase : 'MINION';
  const rawRound = typeof obj.round === 'number' ? obj.round : Number(obj.round);
  const round = Number.isFinite(rawRound) && rawRound >= 1 ? Math.floor(rawRound) : 1;
  const rawActiveIdx =
    typeof obj.activePlayerIndex === 'number'
      ? obj.activePlayerIndex
      : Number(obj.activePlayerIndex);
  const activePlayerIndex = Number.isFinite(rawActiveIdx)
    ? Math.max(0, Math.min(obj.players.length - 1, Math.floor(rawActiveIdx)))
    : 0;

  const gameAttributes = recordToAttributes(obj.gameAttributes, 'game', createUid);

  // First pass: generate fresh UIDs for all cards and record old clientId -> new uid mapping
  const cardUidMap = new Map<string, string>();
  const pendingPlayers: Array<{
    name: string;
    preconstructedDeckId: string;
    dealStartingCards: boolean;
    attributes: AttributeEntry[];
    cards: Array<{
      uid: string;
      cardId: string;
      region: string;
      rawAttachedTo: string;
      attributes: AttributeEntry[];
    }>;
  }> = [];

  obj.players.forEach((rawPlayer, playerIdx) => {
    const pObj =
      rawPlayer && typeof rawPlayer === 'object' && !Array.isArray(rawPlayer)
        ? (rawPlayer as Record<string, unknown>)
        : {};
    const name =
      typeof pObj.name === 'string' && pObj.name.trim().length > 0
        ? pObj.name
        : `Player ${playerIdx + 1}`;
    const preconstructedDeckId =
      typeof pObj.preconstructedDeckId === 'string' ? pObj.preconstructedDeckId.trim() : '';
    const dealStartingCards = pObj.dealStartingCards !== false;
    const attributes = recordToAttributes(pObj.attributes, 'player', createUid);
    const rawCards = Array.isArray(pObj.cards) ? pObj.cards : [];
    const cards: Array<{
      uid: string;
      cardId: string;
      region: string;
      rawAttachedTo: string;
      attributes: AttributeEntry[];
    }> = [];

    for (const rawCard of rawCards) {
      if (!rawCard || typeof rawCard !== 'object' || Array.isArray(rawCard)) {
        continue;
      }
      const cObj = rawCard as Record<string, unknown>;
      const cardId =
        typeof cObj.cardId === 'string'
          ? cObj.cardId.trim()
          : typeof cObj.cardId === 'number'
            ? String(cObj.cardId)
            : '';
      if (!cardId) {
        continue;
      }
      const newUid = createUid();
      if (typeof cObj.clientId === 'string' && cObj.clientId.trim().length > 0) {
        cardUidMap.set(cObj.clientId.trim(), newUid);
      }
      const region =
        typeof cObj.region === 'string' && VALID_REGIONS.has(cObj.region) ? cObj.region : 'READY';
      const rawAttachedTo =
        typeof cObj.attachedToClientId === 'string' ? cObj.attachedToClientId.trim() : '';
      cards.push({
        uid: newUid,
        cardId,
        region,
        rawAttachedTo,
        attributes: recordToAttributes(cObj.attributes, 'card', createUid),
      });
    }

    pendingPlayers.push({ name, preconstructedDeckId, dealStartingCards, attributes, cards });
  });

  // Second pass: resolve cross-player or intra-player attachment links
  const players: DraftPlayer[] = pendingPlayers.map((p) => ({
    uid: createUid(),
    playerExternalId: createUid(),
    name: p.name,
    preconstructedDeckId: p.preconstructedDeckId,
    dealStartingCards: p.dealStartingCards,
    attributes: p.attributes,
    cards: p.cards.map((c) => {
      const resolvedHost = c.rawAttachedTo ? (cardUidMap.get(c.rawAttachedTo) ?? '') : '';
      return {
        uid: c.uid,
        cardId: c.cardId,
        region: c.region,
        attachedToUid: resolvedHost !== c.uid ? resolvedHost : '',
        attributes: c.attributes,
      };
    }),
    cardSearch: '',
    selectedCardId: '',
    selectedRegion: 'READY',
    selectedAttachedToUid: '',
  }));

  return {
    phase,
    round,
    activePlayerIndex,
    gameAttributes,
    players,
  };
}
