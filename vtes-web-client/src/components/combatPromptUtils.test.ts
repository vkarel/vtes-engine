import { describe, expect, it } from 'vitest';

import type {
  ClientCombat,
  ClientEntity,
  ClientPreventionOption,
  ClientStrikeOption,
  KrcgCard,
} from '../types/protocol';
import {
  buildChooseStrikeCommand,
  buildCombatPromptActionItems,
  computePreventionAmount,
  formatStrikeOptionLabel,
  getCombatantStrength,
  resolveCombatSourceName,
} from './combatPromptUtils';

const sampleCombat: ClientCombat = {
  id: 'combat-1',
  actingMinionId: 'minion-a',
  defendingMinionId: 'minion-b',
  actingPlayerId: 'player-a',
  defendingPlayerId: 'player-b',
  round: 1,
  step: 'CHOOSE_STRIKES',
  range: 'CLOSE',
  strikePass: 0,
  consecutivePasses: 0,
  pressContinues: false,
  combatEndedByStrike: false,
  continueActionAfterCombat: false,
  actingStrength: 2,
  defendingStrength: 3,
  actingAdditionalStrikes: 0,
  defendingAdditionalStrikes: 0,
  actingDodged: false,
  defendingDodged: false,
  pendingDamagePackets: [
    {
      packetId: 0,
      targetMinionId: 'minion-b',
      sourceKind: 'MINION_STRIKE',
      sourceEntityId: 'minion-a',
      damageType: 'NORMAL',
      initialAmount: 3,
      preventedAmount: 1,
      remaining: 2,
    },
  ],
};

describe('combatPromptUtils', () => {
  it('resolves combatant strength for acting, defending, and unknown minions', () => {
    expect(getCombatantStrength(sampleCombat, 'minion-a')).toBe(2);
    expect(getCombatantStrength(sampleCombat, 'minion-b')).toBe(3);
    expect(getCombatantStrength(sampleCombat, 'minion-other')).toBeNull();
    expect(getCombatantStrength(null, 'minion-a')).toBeNull();
  });

  it('formats strike option labels including HAND_STRIKE, WEAPON_STRIKE, NONE, DODGE, COMBAT_ENDS, and first strike', () => {
    const resolveName = (id: string | null | undefined) =>
      id === 'weapon-1' ? '.44 Magnum' : null;

    const handStrike: ClientStrikeOption = {
      kind: 'HAND_STRIKE',
      firstStrike: false,
      allowedRanges: ['CLOSE'],
    };
    expect(formatStrikeOptionLabel(handStrike, 2, resolveName)).toBe(
      'Hand Strike (Strength 2, Close)',
    );
    expect(formatStrikeOptionLabel(handStrike, null, resolveName)).toBe(
      'Hand Strike (Close)',
    );
    expect(
      formatStrikeOptionLabel({ ...handStrike, damage: 5 }, 3, resolveName),
    ).toBe('Hand Strike (Strength 5, Close)');

    const weaponStrike: ClientStrikeOption = {
      kind: 'WEAPON_STRIKE',
      weaponCardId: 'weapon-1',
      strikeDefinitionId: 'weapon_44_magnum',
      firstStrike: true,
      allowedRanges: ['CLOSE', 'LONG'],
    };
    expect(formatStrikeOptionLabel(weaponStrike, 2, resolveName)).toBe(
      '.44 Magnum (Weapon Strike) [First Strike]',
    );

    expect(
      formatStrikeOptionLabel(
        { kind: 'NONE', firstStrike: false, allowedRanges: [] },
        1,
        resolveName,
      ),
    ).toBe('No Strike');
    expect(
      formatStrikeOptionLabel(
        { kind: 'DODGE', firstStrike: false, allowedRanges: ['CLOSE', 'LONG'] },
        1,
        resolveName,
      ),
    ).toBe('Dodge');
    expect(
      formatStrikeOptionLabel(
        { kind: 'COMBAT_ENDS', firstStrike: false, allowedRanges: ['CLOSE', 'LONG'] },
        1,
        resolveName,
      ),
    ).toBe('Strike: Combat Ends');
  });

  it('builds CHOOSE_STRIKE commands preserving optional weapon/source/definition IDs', () => {
    const handCommand = buildChooseStrikeCommand('game-1', 'player-a', {
      kind: 'HAND_STRIKE',
      firstStrike: false,
      allowedRanges: ['CLOSE'],
    });
    expect(handCommand).toEqual({
      type: 'CHOOSE_STRIKE',
      gameId: 'game-1',
      playerId: 'player-a',
      kind: 'HAND_STRIKE',
      firstStrike: false,
    });

    const weaponCommand = buildChooseStrikeCommand('game-1', 'player-a', {
      kind: 'WEAPON_STRIKE',
      weaponCardId: 'weapon-1',
      strikeDefinitionId: 'weapon_44_magnum',
      firstStrike: true,
      allowedRanges: ['CLOSE', 'LONG'],
    });
    expect(weaponCommand).toEqual({
      type: 'CHOOSE_STRIKE',
      gameId: 'game-1',
      playerId: 'player-a',
      kind: 'WEAPON_STRIKE',
      weaponCardId: 'weapon-1',
      strikeDefinitionId: 'weapon_44_magnum',
      firstStrike: true,
    });
  });

  it('clamps prevention amount to remaining packet damage', () => {
    const option: ClientPreventionOption = {
      sourceId: 'effect-1',
      grantId: 'prevent-1',
      maxAmount: 5,
      targetPacketIds: [0],
      allowedTypes: ['NORMAL'],
      allowedSources: ['MINION_STRIKE'],
      usage: 'ONCE_PER_ROUND',
    };
    expect(computePreventionAmount(option, 0, sampleCombat)).toBe(2);
    expect(computePreventionAmount(option, 99, sampleCombat)).toBe(5);
  });

  it('resolves combat effect source names and distinguishes card-effect hand/dodge strikes', () => {
    const combatWithEffect = {
      ...sampleCombat,
      effects: [
        {
          id: 'eff-dust-up',
          definitionId: '100597:pot',
          duration: 'STRIKE' as const,
          index: 0,
          usesRemaining: 1,
          subjectId: 'minion-a',
          cardId: '100597',
        },
      ],
    };
    const entities = {
      'weapon-1': { id: 'weapon-1', type: 'CARD' as const, region: 'IN_PLAY' as const, cardId: '100001' },
    };
    const cards = {
      '100597': { id: '100597', name: 'Dust Up', types: ['Combat'], url: '' },
      '100001': { id: '100001', name: '.44 Magnum', types: ['Equipment'], url: '' },
    };

    expect(resolveCombatSourceName('weapon-1', combatWithEffect, entities, cards)).toBe('.44 Magnum');
    expect(resolveCombatSourceName('eff-dust-up', combatWithEffect, entities, cards)).toBe('Dust Up');

    const resolveName = (id: string | null | undefined) =>
      resolveCombatSourceName(id, combatWithEffect, entities, cards);

    expect(
      formatStrikeOptionLabel(
        {
          kind: 'HAND_STRIKE',
          sourceCardId: 'eff-dust-up',
          strikeDefinitionId: '100597:pot',
          firstStrike: false,
          allowedRanges: ['CLOSE'],
        },
        1,
        resolveName,
      ),
    ).toBe('Dust Up — Hand Strike (Strength 1, Close)');

    expect(
      formatStrikeOptionLabel(
        {
          kind: 'DODGE',
          sourceCardId: 'eff-dust-up',
          firstStrike: false,
          allowedRanges: ['CLOSE', 'LONG'],
        },
        1,
        resolveName,
      ),
    ).toBe('Dust Up — Dodge');
  });

  it('builds grouped maneuver, strike, prevention, and EITHER press action items', () => {
    const entities: Record<string, ClientEntity> = {
      magnum: { id: 'magnum', type: 'CARD', region: 'IN_PLAY', cardId: '100001' },
    };
    const cards: Record<string, KrcgCard> = {
      '100001': { id: '100001', name: '.44 Magnum', types: ['Equipment'], url: '' },
    };
    const combat: ClientCombat = {
      ...sampleCombat,
      id: 'c1',
      actingMinionId: 'm1',
      defendingMinionId: 'm2',
      actingPlayerId: 'p1',
      defendingPlayerId: 'p2',
      step: 'PRESS',
      actingStrength: 2,
      defendingStrength: 1,
      effects: [],
      pendingDamagePackets: [
        {
          packetId: 0,
          targetMinionId: 'm1',
          sourceKind: 'MINION',
          sourceEntityId: 'm2',
          damageType: 'NORMAL',
          initialAmount: 2,
          preventedAmount: 0,
          remaining: 2,
        },
      ],
    };

    const items = buildCombatPromptActionItems({
      gameId: 'g1',
      playerId: 'p1',
      combat,
      combatPrompt: {
        combatId: 'c1',
        step: 'PRESS',
        minionId: 'm1',
        canPassImpulse: true,
        mandatoryManeuverRequired: false,
        mandatoryPressRequired: false,
        maneuverOptions: [
          {
            sourceId: 'magnum',
            grantId: 'maneuver',
            targetRange: 'LONG',
            mandatory: false,
            usage: 'ONCE_PER_COMBAT',
          },
        ],
        strikeOptions: [{ kind: 'HAND_STRIKE', firstStrike: false, allowedRanges: ['CLOSE'] }],
        preventionOptions: [
          {
            sourceId: 'magnum',
            grantId: 'prev',
            maxAmount: 3,
            usage: 'SINGLE_USE',
            allowedTypes: ['NORMAL'],
            allowedSources: ['MINION'],
            targetPacketIds: [0],
          },
        ],
        pressOptions: [
          {
            sourceId: 'magnum',
            grantId: 'press',
            direction: 'EITHER',
            mandatory: false,
            usage: 'ONCE_PER_COMBAT',
          },
        ],
      },
      strength: 2,
      entitiesById: entities,
      cardsById: cards,
    });

    expect(items.map((i) => i.group)).toEqual(['maneuver', 'strike', 'prevent', 'press', 'press']);
    expect(items[0].command).toMatchObject({ type: 'DECLARE_MANEUVER', targetRange: 'LONG' });
    expect(items[2].command).toMatchObject({ type: 'PREVENT_DAMAGE', packetId: 0, amount: 2 });
    expect(items[3].command).toMatchObject({ type: 'DECLARE_PRESS', direction: 'CONTINUE' });
    expect(items[4].command).toMatchObject({ type: 'DECLARE_PRESS', direction: 'END' });
  });
});
