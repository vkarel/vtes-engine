import { describe, expect, it } from 'vitest';

import { formatPairedActionOptionLabel } from '../components/cardInteractionUtils';
import { formatStrikeOptionLabel } from '../components/combatPromptUtils';
import { buildReferendumTally } from '../components/referendumOverlayUtils';
import i18n, {
  translateActionDescription,
  translateActionState,
  translateArgumentLabel,
  translateCombatRange,
  translateCombatStep,
  translateEntityType,
  translateGameAction,
  translateGameActionState,
  translateLocalizedText,
  translateOptionDomain,
  translateOptionLabel,
  translatePhase,
  translateReferendumState,
  translateRegion,
  translateUnit,
} from './index';
import cs from './locales/cs.json';
import en from './locales/en.json';

function collectLeafKeys(obj: Record<string, unknown>, prefix = ''): string[] {
  const keys: string[] = [];
  for (const [key, value] of Object.entries(obj)) {
    const path = prefix ? `${prefix}.${key}` : key;
    if (value && typeof value === 'object' && !Array.isArray(value)) {
      const nested = collectLeafKeys(value as Record<string, unknown>, path);
      if (nested.length === 0) {
        keys.push(path);
      } else {
        keys.push(...nested);
      }
    } else {
      keys.push(path);
    }
  }
  return keys.sort();
}

describe('i18n', () => {
  it('keeps en.json and cs.json key structures in sync', () => {
    expect(collectLeafKeys(cs)).toEqual(collectLeafKeys(en));
  });

  it('translates phases, regions, actions, units, and arguments across languages with fallbacks', async () => {
    await i18n.changeLanguage('en');
    expect(translatePhase(i18n.t, 'MINION')).toBe('Minion');
    expect(translatePhase(i18n.t, null)).toBe('-');
    expect(translateRegion(i18n.t, 'TORPOR')).toBe('Torpor');
    expect(translateGameAction(i18n.t, 'standard_hunt')).toBe('Hunt');
    expect(translateUnit(i18n.t, 'transfers')).toBe('transfers');
    expect(translateArgumentLabel(i18n.t, 'standard_rescue', 'targetMinion')).toBe(
      'Target Minion',
    );

    await i18n.changeLanguage('cs');
    expect(translatePhase(i18n.t, 'INFLUENCE')).toBe('Vliv');
    expect(translateRegion(i18n.t, 'ASH_HEAP')).toBe('Hromádka popela');
    expect(translateGameAction(i18n.t, 'standard_hunt')).toBe('Lov');
    expect(translateGameAction(i18n.t, 'custom_unknown', 'Fallback Name')).toBe('Fallback Name');
    expect(translateUnit(i18n.t, 'transfers')).toBe('přesunů');
    expect(translateUnit(i18n.t, 'custom_unit')).toBe('custom_unit');
    expect(translateArgumentLabel(i18n.t, 'standard_rescue', 'targetMinion')).toBe(
      'Cílový minion',
    );
    expect(translateArgumentLabel(i18n.t, 'standard_rescue', 'unknownArg')).toBe('unknownArg');
    expect(translateEntityType(i18n.t, 'PLAYER')).toBe('Hráč');
    expect(translateOptionDomain(i18n.t, 'DISCIPLINE')).toBe('Disciplína');
    expect(translateOptionLabel(i18n.t, 'CLAN', 'TOREADOR', 'Toreador')).toBe('Toreador');

    await i18n.changeLanguage('en');
    expect(translateEntityType(i18n.t, 'PLAYER')).toBe('Player');
    expect(translateOptionDomain(i18n.t, 'DISCIPLINE')).toBe('Discipline');
  });

  it('translates all action states in English and Czech with raw-code fallback', async () => {
    const allStates = [
      'DECLARED',
      'AS_THE_ACTION_IS_ANNOUNCED',
      'MODIFY_ACTION',
      'SELECT_BLOCKERS',
      'BLOCK_ATTEMPT',
      'ACTION_BLOCKED',
      'BLOCKS_DECLINED',
      'REFERENDUM',
      'IN_COMBAT',
      'POST_BLOCK',
      'POST_ACTION',
      'RESOLVING',
      'RESOLVED',
    ] as const;

    await i18n.changeLanguage('en');
    for (const state of allStates) {
      const label = translateActionState(i18n.t, state);
      expect(label).not.toBe(state);
      expect(label.length).toBeGreaterThan(0);
    }
    expect(translateActionState(i18n.t, 'AS_THE_ACTION_IS_ANNOUNCED')).toBe('Action Announced');
    expect(translateActionState(i18n.t, 'SELECT_BLOCKERS')).toBe('Select Blockers');
    expect(translateActionState(i18n.t, 'UNKNOWN_STATE')).toBe('UNKNOWN_STATE');
    expect(translateActionState(i18n.t, null)).toBe('-');

    await i18n.changeLanguage('cs');
    for (const state of allStates) {
      const label = translateActionState(i18n.t, state);
      expect(label).not.toBe(state);
      expect(label.length).toBeGreaterThan(0);
    }
    expect(translateActionState(i18n.t, 'AS_THE_ACTION_IS_ANNOUNCED')).toBe('Akce oznámena');
    expect(translateActionState(i18n.t, 'SELECT_BLOCKERS')).toBe('Výběr blokerů');
    expect(translateActionState(i18n.t, 'ACTION_BLOCKED')).toBe('Akce zablokována');

    await i18n.changeLanguage('en');
  });

  it('translates all game action states in English and Czech with raw-code fallback', async () => {
    const allStates = [
      'INITIALIZING',
      'GATHERING_ARGUMENTS',
      'READY',
      'CANCEL_WINDOW',
      'RESOLVED',
      'CANCELLED',
    ] as const;

    await i18n.changeLanguage('en');
    for (const state of allStates) {
      const label = translateGameActionState(i18n.t, state);
      expect(label).not.toBe(state);
      expect(label.length).toBeGreaterThan(0);
    }
    expect(translateGameActionState(i18n.t, 'CANCEL_WINDOW')).toBe('Cancel Window');
    expect(translateGameActionState(i18n.t, 'CUSTOM_STATE')).toBe('CUSTOM_STATE');
    expect(translateGameActionState(i18n.t, null)).toBe('-');

    await i18n.changeLanguage('cs');
    for (const state of allStates) {
      const label = translateGameActionState(i18n.t, state);
      expect(label).not.toBe(state);
      expect(label.length).toBeGreaterThan(0);
    }
    expect(translateGameActionState(i18n.t, 'CANCEL_WINDOW')).toBe('Okno zrušení');

    await i18n.changeLanguage('en');
  });

  it('translates all combat steps and ranges in English and Czech with raw-code fallback', async () => {
    const allSteps = [
      'BEFORE_RANGE',
      'DETERMINE_RANGE',
      'BEFORE_STRIKES',
      'CHOOSE_STRIKES',
      'RESOLVE_STRIKES',
      'DAMAGE_RESOLUTION',
      'GAIN_ADDITIONAL_STRIKE',
      'PRESS',
      'END_OF_ROUND',
      'END_OF_COMBAT',
    ] as const;

    await i18n.changeLanguage('en');
    for (const step of allSteps) {
      const label = translateCombatStep(i18n.t, step);
      expect(label).not.toBe(step);
      expect(label.length).toBeGreaterThan(0);
    }
    expect(translateCombatStep(i18n.t, 'DETERMINE_RANGE')).toBe('Determine Range');
    expect(translateCombatStep(i18n.t, 'CHOOSE_STRIKES')).toBe('Choose Strikes');
    expect(translateCombatStep(i18n.t, 'UNKNOWN_STEP')).toBe('UNKNOWN_STEP');
    expect(translateCombatStep(i18n.t, null)).toBe('-');
    expect(translateCombatRange(i18n.t, 'CLOSE')).toBe('Close Range');
    expect(translateCombatRange(i18n.t, 'LONG')).toBe('Long Range');
    expect(translateCombatRange(i18n.t, null)).toBe('-');

    await i18n.changeLanguage('cs');
    for (const step of allSteps) {
      const label = translateCombatStep(i18n.t, step);
      expect(label).not.toBe(step);
      expect(label.length).toBeGreaterThan(0);
    }
    expect(translateCombatStep(i18n.t, 'DETERMINE_RANGE')).toBe('Určení dosahu');
    expect(translateCombatRange(i18n.t, 'CLOSE')).toBe('Na blízko');
    expect(translateCombatRange(i18n.t, 'LONG')).toBe('Na dálku');

    await i18n.changeLanguage('en');
  });

  it('localizes paired action labels, combat strikes, and referendum tally entries in Czech', async () => {
    await i18n.changeLanguage('cs');

    const cardChoices = [
      { actionId: '100001', subjectId: 'm1', providerId: 'c1' },
      { actionId: '100001_2', subjectId: 'm1', providerId: 'c1' },
    ];
    expect(
      formatPairedActionOptionLabel(
        cardChoices[0],
        0,
        cardChoices,
        { id: '100001', name: 'Test', url: '', types: ['Action'], disciplines: ['dom'] },
        i18n.t,
      ),
    ).toBe('Nižší [dom]');
    expect(
      formatPairedActionOptionLabel(
        cardChoices[1],
        1,
        cardChoices,
        { id: '100001', name: 'Test', url: '', types: ['Action'], disciplines: ['dom'] },
        i18n.t,
      ),
    ).toBe('Vyšší [DOM]');

    expect(
      formatStrikeOptionLabel(
        { kind: 'HAND_STRIKE', firstStrike: true, allowedRanges: ['CLOSE'] },
        2,
        () => null,
        i18n.t,
      ),
    ).toBe('Úder rukou (Síla 2, Na blízko) [První úder]');

    const tally = buildReferendumTally(
      {
        id: 'ref-1',
        referendumDefinitionId: 'krc',
        callingPlayerId: 'p1',
        state: 'POLLING',
        consecutivePasses: 0,
        castVotesFor: 1,
        castVotesAgainst: 0,
        effectiveVotesFor: 2,
        effectiveVotesAgainst: 1,
        priscusVotesFor: 1,
        priscusVotesAgainst: 0,
        ballotsFor: 0,
        ballotsAgainst: 1,
        passedBy: 1,
        edgeBurned: false,
        castVotes: [
          { kind: 'PLAYER', sourceId: 'p1', playerId: 'p1', side: 'FOR', amount: 1 },
        ],
        castBallots: [{ minionId: 'm2', playerId: 'p2', side: 'AGAINST' }],
      },
      {},
      {},
      {},
      i18n.t,
    );
    expect(tally.inFavor.voters.map((v) => v.label)).toEqual(['p1', 'Blok Prisků']);
    expect(tally.against.voters[0]?.amountLabel).toBe('Hlas');

    await i18n.changeLanguage('en');
  });

  it('translates structured ClientLocalizedText action and strike descriptions in EN and CS', async () => {
    const dustUpCel = {
      parts: [
        { key: 'actionDesc.strike.dodge', fallback: 'Dodge' },
        { key: 'actionDesc.combat.limitedAdditionalStrike', fallback: '+1 limited additional strike' },
      ],
      separator: ', ',
      fallback: 'Dodge, +1 limited additional strike',
    };
    const dustUpPot = {
      key: 'actionDesc.strike.handStrikeFor',
      params: { amount: 3 },
      fallback: 'Hand strike for 3',
    };
    const dustUpAni = {
      key: 'actionDesc.withQualifiers',
      params: {
        base: {
          key: 'actionDesc.strike.handStrikeFor',
          params: { amount: 2 },
          fallback: 'Hand strike for 2',
        },
        qualifiers: {
          key: 'actionDesc.qualifier.undodgeable',
          fallback: 'undodgeable',
        },
      },
      fallback: 'Hand strike for 2 (undodgeable)',
    };
    const blurSup = {
      key: 'actionDesc.combat.additionalStrikeMany',
      params: { count: 2 },
      fallback: '+2 additional strikes',
    };
    const bleedStealth = {
      key: 'actionDesc.action.withStealth',
      params: {
        action: { key: 'actionDesc.action.bleed', fallback: 'Bleed' },
        stealth: 1,
      },
      fallback: 'Bleed (+1 stealth)',
    };
    const customUnknown = {
      key: 'actionDesc.byAction.custom_card',
      fallback: 'Custom effect fallback',
    };

    await i18n.changeLanguage('en');
    expect(translateLocalizedText(i18n.t, dustUpCel)).toBe('Dodge, +1 limited additional strike');
    expect(translateLocalizedText(i18n.t, dustUpPot)).toBe('Hand strike for 3');
    expect(translateLocalizedText(i18n.t, dustUpAni)).toBe('Hand strike for 2 (undodgeable)');
    expect(translateLocalizedText(i18n.t, blurSup)).toBe('+2 additional strikes');
    expect(translateLocalizedText(i18n.t, bleedStealth)).toBe('Bleed (+1 stealth)');
    expect(translateLocalizedText(i18n.t, customUnknown)).toBe('Custom effect fallback');

    await i18n.changeLanguage('cs');
    expect(translateLocalizedText(i18n.t, dustUpCel)).toBe('Úhyb, +1 omezený další úder');
    expect(translateLocalizedText(i18n.t, dustUpPot)).toBe('Úder rukou za 3');
    expect(translateLocalizedText(i18n.t, dustUpAni)).toBe('Úder rukou za 2 (nelze uhnout)');
    expect(translateLocalizedText(i18n.t, blurSup)).toBe('+2 další údery');
    expect(translateLocalizedText(i18n.t, bleedStealth)).toBe('Bleed (+1 nenápadnost)');
    expect(translateLocalizedText(i18n.t, customUnknown)).toBe('Custom effect fallback');
    expect(translateActionDescription(i18n.t, null, 'Plain fallback')).toBe('Plain fallback');

    expect(
      formatPairedActionOptionLabel(
        {
          actionId: '100597_cel',
          subjectId: 'm1',
          providerId: 'c1',
          label: 'Dust Up [cel]',
          description: 'Dodge, +1 limited additional strike',
          descriptionI18n: dustUpCel,
        },
        0,
        [],
        undefined,
        i18n.t,
      ),
    ).toBe('Dust Up [cel] — Úhyb, +1 omezený další úder');

    await i18n.changeLanguage('en');
  });

  it('uses "in favor" and "against" wording for English referendum voting controls and tally', async () => {
    await i18n.changeLanguage('en');
    expect(i18n.t('actionPanel.referendum.voteFor', { source: 'Anson', votes: 2 })).toBe(
      'Vote in favor (Anson, 2)',
    );
    expect(i18n.t('actionPanel.referendum.voteAgainst', { source: 'Anson', votes: 2 })).toBe(
      'Vote against (Anson, 2)',
    );
    expect(i18n.t('actionPanel.referendum.burnEdgeFor')).toBe('Burn Edge: Vote in favor');
    expect(i18n.t('actionPanel.referendum.burnEdgeAgainst')).toBe('Burn Edge: Vote against');
    expect(i18n.t('contextOverlay.referendum.inFavor')).toBe('In favor');
    expect(i18n.t('contextOverlay.referendum.opposed')).toBe('Against');
  });

  it('translates referendum states in English and Czech with raw-code fallback', async () => {
    await i18n.changeLanguage('en');
    expect(translateReferendumState(i18n.t, 'PRE_POLLING')).toBe('Before votes are cast');
    expect(translateReferendumState(i18n.t, 'POLLING')).toBe('Casting votes');
    expect(translateReferendumState(i18n.t, 'POST_POLLING')).toBe('After votes are tallied');
    expect(translateReferendumState(i18n.t, 'POST_REFERENDUM')).toBe('After votes are tallied');
    expect(translateReferendumState(i18n.t, 'RESOLVING')).toBe('Resolving referendum');
    expect(translateReferendumState(i18n.t, 'RESOLVED')).toBe('Resolved');
    expect(translateReferendumState(i18n.t, 'UNKNOWN_STATE')).toBe('UNKNOWN_STATE');
    expect(translateReferendumState(i18n.t, null)).toBe('-');

    await i18n.changeLanguage('cs');
    expect(translateReferendumState(i18n.t, 'PRE_POLLING')).toBe('Před odevzdáním hlasů');
    expect(translateReferendumState(i18n.t, 'POLLING')).toBe('Hlasování');
    expect(translateReferendumState(i18n.t, 'POST_POLLING')).toBe('Po sečtení hlasů');
    expect(translateReferendumState(i18n.t, 'POST_REFERENDUM')).toBe('Po sečtení hlasů');

    await i18n.changeLanguage('en');
  });
});
