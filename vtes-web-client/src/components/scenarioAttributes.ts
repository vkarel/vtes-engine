export type AttributeScope = 'game' | 'player' | 'card';
export type AttributeValueType = 'number' | 'boolean' | 'enum' | 'string';

export interface AttributeMetadata {
  key: string;
  label: string;
  scope: AttributeScope;
  valueType: AttributeValueType;
  description: string;
  defaultValue: string;
  options?: readonly string[];
  min?: number;
  max?: number;
}

export const SECT_OPTIONS = [
  'CAMARILLA',
  'SABBAT',
  'ANARCH',
  'LAIBON',
  'INDEPENDENT',
] as const;

export const TITLE_OPTIONS = [
  'PRIMOGEN',
  'BISHOP',
  'BARON',
  'PRINCE',
  'ARCHBISHOP',
  'CARDINAL',
  'JUSTICAR',
  'INNER_CIRCLE',
  'REGENT',
  'LIAISON',
  'PRISCUS',
  'MAGAJI',
  'VOTES_1',
  'VOTES_2',
] as const;

export const EFFECT_LEVEL_OPTIONS = ['inferior', 'superior'] as const;
export const GAME_MODE_OPTIONS = ['NORMAL', 'TWO_PLAYER'] as const;

export const SCENARIO_ATTRIBUTES: readonly AttributeMetadata[] = [
  // Card / Permanent / Minion attributes
  {
    key: 'blood',
    label: 'Blood',
    scope: 'card',
    valueType: 'number',
    description: 'Current blood counters on a vampire (READY vampires default to capacity).',
    defaultValue: '4',
    min: 0,
  },
  {
    key: 'life',
    label: 'Life',
    scope: 'card',
    valueType: 'number',
    description: 'Current life counters on an ally or retainer.',
    defaultValue: '1',
    min: 0,
  },
  {
    key: 'capacity',
    label: 'Capacity',
    scope: 'card',
    valueType: 'number',
    description: 'Override vampire capacity.',
    defaultValue: '4',
    min: 1,
  },
  {
    key: 'locked',
    label: 'Locked',
    scope: 'card',
    valueType: 'boolean',
    description: 'Whether the minion or permanent is currently locked (tapped).',
    defaultValue: 'false',
    options: ['false', 'true'],
  },
  {
    key: 'contested',
    label: 'Contested',
    scope: 'card',
    valueType: 'boolean',
    description: 'Marks a unique permanent or vampire as contested.',
    defaultValue: 'false',
    options: ['false', 'true'],
  },
  {
    key: 'effectLevel',
    label: 'Effect Level',
    scope: 'card',
    valueType: 'enum',
    description: 'Play mode for attached permanents/cards (e.g. inferior vs superior).',
    defaultValue: 'inferior',
    options: EFFECT_LEVEL_OPTIONS,
  },
  {
    key: 'strength',
    label: 'Strength',
    scope: 'card',
    valueType: 'number',
    description: 'Base combat strength bonus or override on a minion.',
    defaultValue: '1',
    min: 0,
  },
  {
    key: 'bleedAmount',
    label: 'Bleed Amount',
    scope: 'card',
    valueType: 'number',
    description: 'Base bleed bonus or override on a minion or permanent.',
    defaultValue: '1',
    min: 0,
  },
  {
    key: 'stealth',
    label: 'Stealth',
    scope: 'card',
    valueType: 'number',
    description: 'Innate stealth bonus on a minion or permanent.',
    defaultValue: '1',
    min: 0,
  },
  {
    key: 'intercept',
    label: 'Intercept',
    scope: 'card',
    valueType: 'number',
    description: 'Innate intercept bonus on a minion or permanent.',
    defaultValue: '1',
    min: 0,
  },
  {
    key: 'votes',
    label: 'Votes',
    scope: 'card',
    valueType: 'number',
    description: 'Flat bonus votes granted to a vampire or permanent.',
    defaultValue: '1',
    min: 0,
  },
  {
    key: 'huntAmount',
    label: 'Hunt Amount',
    scope: 'card',
    valueType: 'number',
    description: 'Blood gained when this vampire hunts (defaults to 1).',
    defaultValue: '1',
    min: 0,
  },
  {
    key: 'sect',
    label: 'Sect',
    scope: 'card',
    valueType: 'enum',
    description: 'Override vampire sect.',
    defaultValue: 'CAMARILLA',
    options: SECT_OPTIONS,
  },
  {
    key: 'title',
    label: 'Title',
    scope: 'card',
    valueType: 'enum',
    description: 'Override vampire political title.',
    defaultValue: 'PRINCE',
    options: TITLE_OPTIONS,
  },
  {
    key: 'clan',
    label: 'Clan',
    scope: 'card',
    valueType: 'string',
    description: 'Override vampire clan name (e.g. Ventrue, Toreador).',
    defaultValue: 'Ventrue',
  },

  // Player attributes
  {
    key: 'pool',
    label: 'Pool',
    scope: 'player',
    valueType: 'number',
    description: 'Starting pool for this Methuselah (default 30).',
    defaultValue: '30',
    min: 0,
  },
  {
    key: 'transfers',
    label: 'Transfers',
    scope: 'player',
    valueType: 'number',
    description: 'Transfers available during influence phase (scenarios default to 4).',
    defaultValue: '4',
    min: 0,
  },
  {
    key: 'masterActions',
    label: 'Master Actions',
    scope: 'player',
    valueType: 'number',
    description: 'Master phase actions available (default 1).',
    defaultValue: '1',
    min: 0,
  },
  {
    key: 'handSize',
    label: 'Hand Size',
    scope: 'player',
    valueType: 'number',
    description: 'Maximum hand size (default 7).',
    defaultValue: '7',
    min: 0,
  },
  {
    key: 'victoryPoints',
    label: 'Victory Points',
    scope: 'player',
    valueType: 'number',
    description: 'Accumulated victory points.',
    defaultValue: '0',
    min: 0,
  },
  {
    key: 'discardActions',
    label: 'Discard Actions',
    scope: 'player',
    valueType: 'number',
    description: 'Discard phase actions available.',
    defaultValue: '1',
    min: 0,
  },
  {
    key: 'ousted',
    label: 'Ousted',
    scope: 'player',
    valueType: 'boolean',
    description: 'Whether this player starts already ousted.',
    defaultValue: 'false',
    options: ['false', 'true'],
  },

  // Game attributes
  {
    key: 'gameMode',
    label: 'Game Mode',
    scope: 'game',
    valueType: 'enum',
    description: 'Ruleset variant (NORMAL or TWO_PLAYER).',
    defaultValue: 'NORMAL',
    options: GAME_MODE_OPTIONS,
  },
  {
    key: 'nextInfluenceTransfers',
    label: 'Next Influence Transfers',
    scope: 'game',
    valueType: 'number',
    description: 'Transfer cap for the next influence phase.',
    defaultValue: '4',
    min: 1,
    max: 4,
  },
  {
    key: 'edgeUnlockUsed',
    label: 'Edge Unlock Used',
    scope: 'game',
    valueType: 'boolean',
    description: 'Whether The Edge +1 pool bonus has already been used this unlock phase.',
    defaultValue: 'false',
    options: ['false', 'true'],
  },
] as const;

export function attributesForScope(scope: AttributeScope): AttributeMetadata[] {
  return SCENARIO_ATTRIBUTES.filter((attr) => attr.scope === scope);
}

export function findAttributeMetadata(
  scope: AttributeScope,
  key: string,
): AttributeMetadata | undefined {
  return SCENARIO_ATTRIBUTES.find((attr) => attr.scope === scope && attr.key === key);
}
