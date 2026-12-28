import { describe, expect, it } from 'vitest';

import i18n from '../i18n';
import type { ClientCombat, ClientCombatPrompt, ClientEntity, KrcgCard } from '../types/protocol';
import {
  buildCombatantActions,
  buildCombatantEffects,
  buildDamagePacketGroups,
  buildPreventionSummaries,
  collectSideDamagePackets,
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

  it('strips discipline abbreviations for icon rendering and packs duplicate hand combat cards with copyCount', () => {
    const entitiesWithDupHand: Record<string, ClientEntity> = {
      ...ENTITIES,
      h1: { id: 'h1', type: 'CARD', cardId: '101791', region: 'HAND', controllerId: 'p1' },
      h2: { id: 'h2', type: 'CARD', cardId: '101791', region: 'HAND', controllerId: 'p1' },
      m1: {
        ...ENTITIES.m1,
        usableGameActions: [
          {
            actionId: '101791:inf',
            subjectId: 'm1',
            providerId: 'h1',
            label: 'Skin of Steel [for]',
            description: 'Prevent 2 damage.',
            effectLevel: 'inferior',
            disciplines: ['for'],
          },
          {
            actionId: '101791:inf',
            subjectId: 'm1',
            providerId: 'h2',
            label: 'Skin of Steel [for]',
            description: 'Prevent 2 damage.',
            effectLevel: 'inferior',
            disciplines: ['for'],
          },
          {
            actionId: '101791:sup',
            subjectId: 'm1',
            providerId: 'h1',
            label: 'Skin of Steel [FOR]',
            description: 'Prevent 3 damage.',
            effectLevel: 'superior',
            disciplines: ['FOR'],
          },
        ],
      },
    };

    const items = buildCombatantActions({
      minionId: 'm1',
      gameId: 'g1',
      viewerPlayerId: 'p1',
      combat: COMBAT,
      combatPrompt: null,
      entitiesById: entitiesWithDupHand,
      cardsById: CARDS,
      t: i18n.t,
    }).filter((item) => item.usable);

    expect(items).toHaveLength(2);
    expect(items[0]).toMatchObject({
      label: 'Skin of Steel',
      detail: 'Prevent 2 damage.',
      disciplines: ['for'],
      effectLevel: 'inferior',
      copyCount: 2,
      hoverEntityId: 'h1',
    });
    expect(items[1]).toMatchObject({
      label: 'Skin of Steel',
      detail: 'Prevent 3 damage.',
      disciplines: ['FOR'],
      effectLevel: 'superior',
      copyCount: 1,
      hoverEntityId: 'h1',
    });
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
          disciplines: ['POT'],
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
    expect(m1Effects[2]?.disciplines).toEqual(['POT']);

    const m2Effects = buildCombatantEffects('m2', combatWithOngoing, ENTITIES, CARDS);
    expect(m2Effects.map((e) => `${e.label}:${e.status}`)).toEqual(['Immortal Grapple:available']);
    expect(m2Effects[0]?.disciplines).toBeNull();
  });
});

describe('damage packet squares and prevention summaries', () => {
  it('renders normal (red), aggravated (black), and prevented (blue) 1-point squares with tooltips and highlights preventable targets', async () => {
    await i18n.changeLanguage('en');
    const damageCombat: ClientCombat = {
      ...COMBAT,
      step: 'DAMAGE_RESOLUTION',
      effects: [
        {
          id: 'eff-skin',
          definitionId: '101791:sup',
          duration: 'STRIKE',
          index: 0,
          usesRemaining: 1,
          subjectId: 'm1',
          cardId: '101791',
          effectLevel: 'SUPERIOR',
        },
      ],
      pendingDamagePackets: [
        {
          packetId: 0,
          targetMinionId: 'm1',
          sourceKind: 'MINION',
          sourceEntityId: 'm2',
          sourceCardId: '100001',
          damageType: 'NORMAL',
          initialAmount: 3,
          preventedAmount: 1,
          remaining: 2,
        },
        {
          packetId: 1,
          targetMinionId: 'm1',
          sourceKind: 'CARD',
          sourceEntityId: 'e-crows',
          sourceCardId: '100301',
          damageType: 'AGGRAVATED',
          initialAmount: 2,
          preventedAmount: 0,
          remaining: 2,
        },
        {
          packetId: 2,
          targetMinionId: 'ret-1',
          sourceKind: 'RETAINER',
          sourceEntityId: 'ret-opp',
          sourceCardId: '100819',
          damageType: 'NORMAL',
          initialAmount: 1,
          preventedAmount: 0,
          remaining: 1,
        },
      ],
    };

    const dmgEntities: Record<string, ClientEntity> = {
      ...ENTITIES,
      m2: { id: 'm2', type: 'CARD', region: 'READY', controllerId: 'p2', cardId: '200002' },
      'ret-1': {
        id: 'ret-1',
        type: 'CARD',
        region: 'IN_PLAY',
        controllerId: 'p1',
        cardId: '100819',
        attributes: { attachedTo: 'm1' },
      },
    };
    const dmgCards: Record<string, KrcgCard> = {
      ...CARDS,
      '101791': { id: '101791', name: 'Skin of Rock', types: ['Combat'], url: '' },
      '100001': { id: '100001', name: '.44 Magnum', types: ['Equipment'], url: '' },
      '100301': { id: '100301', name: 'Carrion Crows', types: ['Combat'], url: '' },
      '100819': { id: '100819', name: 'Ghoul Retainer', types: ['Retainer'], url: '' },
    };

    const sidePackets = collectSideDamagePackets('m1', damageCombat, dmgEntities);
    expect(sidePackets.map((p) => p.packetId)).toEqual([0, 1, 2]);

    const prompt: ClientCombatPrompt = {
      combatId: 'c1',
      step: 'DAMAGE_RESOLUTION',
      minionId: 'm1',
      canPassImpulse: true,
      mandatoryManeuverRequired: false,
      mandatoryPressRequired: false,
      maneuverOptions: [],
      strikeOptions: [],
      preventionOptions: [
        {
          sourceId: 'eff-skin',
          grantId: 'prevent',
          maxAmount: 2,
          targetPacketIds: [0, 1],
          allowedTypes: ['NORMAL', 'AGGRAVATED'],
          allowedSources: ['MINION', 'RETAINER', 'CARD'],
          usage: 'SINGLE_USE',
        },
        {
          sourceId: 'eff-all',
          grantId: 'prevent_all',
          maxAmount: 2147483647,
          targetPacketIds: [0],
          allowedTypes: ['NORMAL'],
          allowedSources: ['MINION'],
          usage: 'UNLIMITED',
        },
      ],
      pressOptions: [],
    };

    const summaries = buildPreventionSummaries({
      minionId: 'm1',
      combat: damageCombat,
      combatPrompt: prompt,
      entitiesById: dmgEntities,
      cardsById: dmgCards,
      t: i18n.t,
    });
    expect(summaries).toHaveLength(2);
    expect(summaries[0].sourceName).toBe('Skin of Rock');
    expect(summaries[0].remainingLabel).toBe('2 left');
    expect(summaries[0].isPreventAll).toBe(false);
    expect(summaries[1].isPreventAll).toBe(true);
    expect(summaries[1].remainingLabel).toBe('Prevent all');

    const groups = buildDamagePacketGroups({
      minionId: 'm1',
      packets: sidePackets,
      gameId: 'g1',
      viewerPlayerId: 'p1',
      combat: damageCombat,
      activePrevention: summaries[0],
      entitiesById: dmgEntities,
      cardsById: dmgCards,
      t: i18n.t,
    });

    expect(groups).toHaveLength(3);
    // Packet 0: 3 initial, 1 prevented -> 2 red preventable normal + 1 blue non-preventable prevented
    expect(groups[0].squares.map((s) => `${s.kind}:${s.preventable}`)).toEqual([
      'normal:true',
      'normal:true',
      'prevented:false',
    ]);
    expect(groups[0].squares[0].tooltip).toContain('Normal damage');
    expect(groups[0].squares[0].tooltip).toContain('.44 Magnum');
    expect(groups[0].squares[0].tooltip).toContain('Skin of Rock');
    expect(groups[0].squares[0].preventCommand).toEqual({
      type: 'PREVENT_DAMAGE',
      gameId: 'g1',
      playerId: 'p1',
      sourceId: 'eff-skin',
      grantId: 'prevent',
      packetId: 0,
      amount: 1,
    });
    expect(groups[0].squares[2].tooltip).toContain('Prevented normal damage');
    expect(groups[0].squares[2].preventCommand).toBeUndefined();

    // Packet 1: 2 black preventable aggravated squares from Carrion Crows
    expect(groups[1].squares.map((s) => `${s.kind}:${s.preventable}`)).toEqual([
      'aggravated:true',
      'aggravated:true',
    ]);
    expect(groups[1].squares[0].tooltip).toContain('Aggravated damage');
    expect(groups[1].squares[0].tooltip).toContain('Carrion Crows');

    // Packet 2: targets attached retainer, NOT in activePrevention.targetPacketIds -> not highlighted
    expect(groups[2].squares.map((s) => `${s.kind}:${s.preventable}`)).toEqual(['normal:false']);
    expect(groups[2].squares[0].tooltip).toContain('Ghoul Retainer');
    expect(groups[2].squares[0].preventCommand).toBeUndefined();
  });
});
