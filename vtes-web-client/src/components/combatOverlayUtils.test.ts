import { describe, expect, it } from 'vitest';

import i18n from '../i18n';
import type { ClientCombat, ClientCombatPrompt, ClientEntity, KrcgCard } from '../types/protocol';
import {
  buildCombatantActions,
  buildCombatantEffects,
  resolveCombatantVitals,
  resolveCombatLogSide,
} from './combatOverlayUtils';

const COMBAT: ClientCombat = {
  id: 'c1',
  actingMinionId: 'm1',
  defendingMinionId: 'm2',
  actingPlayerId: 'p1',
  defendingPlayerId: 'p2',
  round: 1,
  step: 'CHOOSE_STRIKES',
  range: 'CLOSE',
  strikePass: 0,
  consecutivePasses: 0,
  pressContinues: false,
  combatEndedByStrike: false,
  continueActionAfterCombat: false,
  actingStrength: 2,
  defendingStrength: 1,
  actingAdditionalStrikes: 0,
  defendingAdditionalStrikes: 0,
  actingDodged: false,
  defendingDodged: false,
  effects: [
    {
      id: 'eff1',
      definitionId: '100999',
      duration: 'COMBAT',
      index: 0,
      usesRemaining: 1,
      subjectId: 'm1',
      cardId: '100999',
      effectLevel: 'SUPERIOR',
    },
    {
      id: 'eff2',
      definitionId: '100888',
      duration: 'COMBAT',
      index: 1,
      usesRemaining: 0,
      subjectId: 'm1',
      cardId: '100888',
    },
  ],
};

const ENTITIES: Record<string, ClientEntity> = {
  m1: {
    id: 'm1',
    type: 'CARD',
    region: 'READY',
    controllerId: 'p1',
    cardId: '200001',
    usableGameActions: [{ actionId: '100777', subjectId: 'm1', providerId: 'hand1' }],
  },
};

const CARDS: Record<string, KrcgCard> = {
  '100999': { id: '100999', name: 'Immortal Grapple', types: ['Combat'], url: '' },
  '100888': { id: '100888', name: 'Used Effect', types: ['Combat'], url: '' },
  '100777': { id: '100777', name: 'Torn Signpost', types: ['Combat'], url: '' },
};

describe('buildCombatantActions', () => {
  it('collects usable prompt options, usable game actions, and unused combat effects while filtering exhausted ones', async () => {
    await i18n.changeLanguage('en');
    const prompt: ClientCombatPrompt = {
      combatId: 'c1',
      step: 'CHOOSE_STRIKES',
      minionId: 'm1',
      canPassImpulse: false,
      mandatoryManeuverRequired: false,
      mandatoryPressRequired: false,
      maneuverOptions: [],
      strikeOptions: [{ kind: 'HAND_STRIKE', firstStrike: false, allowedRanges: ['CLOSE'] }],
      preventionOptions: [],
      pressOptions: [],
    };

    const items = buildCombatantActions({
      minionId: 'm1',
      gameId: 'g1',
      viewerPlayerId: 'p1',
      combat: COMBAT,
      combatPrompt: prompt,
      entitiesById: ENTITIES,
      cardsById: CARDS,
      t: i18n.t,
    });

    expect(items.some((i) => i.usable && i.command?.type === 'CHOOSE_STRIKE')).toBe(true);
    expect(items.some((i) => i.usable && i.label === 'Torn Signpost')).toBe(true);
    expect(items.some((i) => !i.usable && i.label === 'Immortal Grapple')).toBe(true);
    expect(items.some((i) => i.label === 'Used Effect')).toBe(false);
  });
});

describe('resolveCombatantVitals', () => {
  it('returns blood and capacity for vampires, blood alone when capacity is absent, life for allies, and null otherwise', () => {
    expect(
      resolveCombatantVitals({
        id: 'v1',
        type: 'CARD',
        region: 'READY',
        attributes: { blood: '5', capacity: '7' },
      }),
    ).toEqual({ kind: 'blood', current: '5', capacity: '7' });

    expect(
      resolveCombatantVitals({
        id: 'v2',
        type: 'CARD',
        region: 'READY',
        evaluatedAttributes: { blood: { value: '3', explanations: [] } },
      }),
    ).toEqual({ kind: 'blood', current: '3' });

    expect(
      resolveCombatantVitals({
        id: 'a1',
        type: 'CARD',
        region: 'READY',
        attributes: { life: '2' },
      }),
    ).toEqual({ kind: 'life', current: '2' });

    expect(
      resolveCombatantVitals({
        id: 'e1',
        type: 'CARD',
        region: 'READY',
      }),
    ).toBeNull();
    expect(resolveCombatantVitals(null)).toBeNull();
  });
});

describe('combat side alignment and per-minion effects', () => {
  it('aligns combat log entries to acting, defending, or neutral side by actorMinionId', () => {
    expect(
      resolveCombatLogSide(
        { round: 1, step: 'BEFORE_STRIKES', kind: 'CARD', actorMinionId: 'm1', message: 'Torn Signpost [POT]' },
        COMBAT,
      ),
    ).toBe('acting');
    expect(
      resolveCombatLogSide(
        { round: 1, step: 'CHOOSE_STRIKES', kind: 'STRIKE', actorMinionId: 'm2', message: '.44 Magnum' },
        COMBAT,
      ),
    ).toBe('defending');
    expect(
      resolveCombatLogSide(
        { round: 1, step: 'END_OF_ROUND', kind: 'ROUND', actorMinionId: null, message: 'End of round 1' },
        COMBAT,
      ),
    ).toBe('neutral');
  });

  it('collects ongoing, available, and used combat effects per minion in play order', () => {
    const combatWithOngoing: ClientCombat = {
      ...COMBAT,
      effects: [
        ...(COMBAT.effects ?? []),
        {
          id: 'eff-ongoing',
          definitionId: '100777',
          duration: 'ROUND',
          index: 2,
          usesRemaining: -1,
          subjectId: 'm1',
          cardId: '100777',
          effectLevel: 'superior',
        },
        {
          id: 'eff-def',
          definitionId: '100999',
          duration: 'COMBAT',
          index: 0,
          usesRemaining: 1,
          subjectId: 'm2',
          cardId: '100999',
        },
      ],
    };

    const m1Effects = buildCombatantEffects('m1', combatWithOngoing, ENTITIES, CARDS);
    expect(m1Effects.map((e) => `${e.label}:${e.status}`)).toEqual([
      'Immortal Grapple:available',
      'Used Effect:used',
      'Torn Signpost:ongoing',
    ]);

    const m2Effects = buildCombatantEffects('m2', combatWithOngoing, ENTITIES, CARDS);
    expect(m2Effects.map((e) => `${e.label}:${e.status}`)).toEqual(['Immortal Grapple:available']);
  });
});
