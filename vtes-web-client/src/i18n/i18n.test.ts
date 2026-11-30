import { describe, expect, it } from 'vitest';

import { formatPairedActionOptionLabel } from '../components/cardInteractionUtils';
import { formatStrikeOptionLabel } from '../components/combatPromptUtils';
import { buildReferendumTally } from '../components/referendumOverlayUtils';
import i18n, {
  translateArgumentLabel,
  translateEntityType,
  translateGameAction,
  translateOptionDomain,
  translateOptionLabel,
  translatePhase,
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
});
