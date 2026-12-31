import { describe, expect, it } from 'vitest';

import i18n from '../i18n';
import type { ClientEntity, ClientPlayer } from '../types/protocol';
import {
  buildEntityStats,
  formatPixiEffectLevelBadge,
  parseCorruptionCounters,
  parseEntityEffectDisciplines,
  splitCardTextByEffectLevel,
  splitFirstLineRequirementRuns,
  tokenizeCardTextLine,
} from './entityStatsUtils';
import { KRCG_DISC_SVG_BASE, KRCG_ICON_SVG_BASE } from './vtesIcons';

describe('buildEntityStats', () => {
  it('formats sect/title without legend, combines blood/capacity, orders bleed/strength/hunt, and gates stealth/intercept to > 0', async () => {
    await i18n.changeLanguage('en');
    const entity: ClientEntity = {
      id: 'v1',
      type: 'CARD',
      region: 'READY',
      evaluatedAttributes: {
        sect: { value: 'Sabbat', explanations: ['Changed to Sabbat'] },
        title: { value: 'Archbishop', explanations: ['Archbishop of Budapest'] },
        city: { value: 'Budapest', explanations: [] },
        path: { value: 'Caine', explanations: ['Path of Caine'] },
        blood: { value: '4', explanations: [] },
        capacity: { value: '8', explanations: ['+1 capacity from Bloodline'] },
        bleedAmount: { value: '2', explanations: ['+1 bleed from Conditioning'] },
        strength: { value: '1', explanations: [] },
        huntAmount: { value: '1', explanations: [] },
        stealth: { value: '0', explanations: ['+1 stealth -1 stealth'] },
        intercept: { value: '1', explanations: ['+1 intercept from Sport Bike'] },
      },
    };

    const stats = buildEntityStats(entity, i18n.t);
    expect(stats.map((s) => s.key)).toEqual([
      'sectTitle',
      'path',
      'bloodCapacity',
      'bleedAmount',
      'strength',
      'huntAmount',
      'intercept',
    ]);

    const byKey = Object.fromEntries(stats.map((s) => [s.key, s]));
    expect(byKey.sectTitle?.label).toBe('Sabbat / Archbishop (Budapest)');
    expect(byKey.sectTitle?.tooltip).toContain('Sect: Sabbat');
    expect(byKey.sectTitle?.tooltip).toContain('Title: Archbishop (Budapest) (2 votes)');
    expect(byKey.sectTitle?.explanations).toEqual(['Changed to Sabbat', 'Archbishop of Budapest']);

    expect(byKey.bloodCapacity?.label).toBe('Blood 4 / 8');
    expect(byKey.bloodCapacity?.tooltip).toContain('Cap 8');
    expect(byKey.bloodCapacity?.tooltip).toContain('+1 capacity from Bloodline');
    expect(byKey.bloodCapacity?.explanations).toEqual(['+1 capacity from Bloodline']);

    expect(byKey.bleedAmount?.label).toBe('Bleed 2');
    expect(byKey.bleedAmount?.tooltip).toContain('+1 bleed from Conditioning');
    expect(byKey.strength?.label).toBe('Strength 1');
    expect(byKey.huntAmount?.label).toBe('Hunt 1');
    expect(byKey.intercept?.label).toBe('Intercept 1');
    expect(byKey.intercept?.explanations).toEqual(['+1 intercept from Sport Bike']);
    // Stealth == 0 is omitted even when explanations exist
    expect(byKey.stealth).toBeUndefined();
  });

  it('displays huntAmount for vampires, omits it for allies, and omits non-positive stealth/intercept', async () => {
    await i18n.changeLanguage('en');
    const vampire: ClientEntity = {
      id: 'v1',
      type: 'CARD',
      region: 'READY',
      evaluatedAttributes: {
        sect: { value: 'Camarilla', explanations: [] },
        capacity: { value: '6', explanations: [] },
        blood: { value: '6', explanations: [] },
        huntAmount: { value: '2', explanations: ["+1 hunt from Aaron's Feeding Razor"] },
        stealth: { value: '-1', explanations: ['-1 stealth'] },
        intercept: { value: '0', explanations: [] },
      },
    };
    const ally: ClientEntity = {
      id: 'a1',
      type: 'CARD',
      region: 'READY',
      evaluatedAttributes: {
        life: { value: '4', explanations: [] },
        strength: { value: '2', explanations: [] },
        huntAmount: { value: '2', explanations: ["+1 hunt from Aaron's Feeding Razor"] },
        stealth: { value: '1', explanations: ['+1 stealth'] },
      },
    };

    const vampByKey = Object.fromEntries(buildEntityStats(vampire, i18n.t).map((s) => [s.key, s]));
    const allyByKey = Object.fromEntries(buildEntityStats(ally, i18n.t).map((s) => [s.key, s]));

    expect(vampByKey.sectTitle?.label).toBe('Camarilla');
    expect(vampByKey.bloodCapacity?.label).toBe('Blood 6 / 6');
    expect(vampByKey.huntAmount?.label).toBe('Hunt 2');
    expect(vampByKey.stealth).toBeUndefined();
    expect(vampByKey.intercept).toBeUndefined();

    expect(allyByKey.huntAmount).toBeUndefined();
    expect(allyByKey.life?.label).toBe('Life 4');
    expect(allyByKey.stealth?.label).toBe('Stealth 1');
  });

  it('normalizes uppercase enum sects and titles and shows title votes plus additional votes/ballots in tooltip', async () => {
    await i18n.changeLanguage('en');
    const innerCircle: ClientEntity = {
      id: 'v-ic',
      type: 'CARD',
      region: 'READY',
      evaluatedAttributes: {
        sect: { value: 'CAMARILLA', explanations: [] },
        title: { value: 'INNER_CIRCLE', explanations: [] },
        votes: { value: '2', explanations: ['+2 votes from Crown of Thorns'] },
        ballots: { value: '1', explanations: ['+1 ballot from Gerald Windham'] },
      },
    };
    const priscus: ClientEntity = {
      id: 'v-pr',
      type: 'CARD',
      region: 'READY',
      evaluatedAttributes: {
        sect: { value: 'SABBAT', explanations: [] },
        title: { value: 'PRISCUS', explanations: [] },
      },
    };
    const anarchBaron: ClientEntity = {
      id: 'v-an',
      type: 'CARD',
      region: 'READY',
      evaluatedAttributes: {
        sect: { value: 'ANARCH', explanations: [] },
        title: { value: 'BARON', explanations: [] },
        contestedTitle: { value: 'true', explanations: [] },
      },
    };
    const laibonMagaji: ClientEntity = {
      id: 'v-lb',
      type: 'CARD',
      region: 'READY',
      evaluatedAttributes: {
        sect: { value: 'LAIBON', explanations: [] },
        title: { value: 'MAGAJI', explanations: [] },
      },
    };
    const independentVotes: ClientEntity = {
      id: 'v-in',
      type: 'CARD',
      region: 'READY',
      evaluatedAttributes: {
        sect: { value: 'INDEPENDENT', explanations: [] },
        title: { value: 'VOTES_2', explanations: [] },
      },
    };

    const icStat = buildEntityStats(innerCircle, i18n.t).find((s) => s.key === 'sectTitle');
    expect(icStat?.label).toBe('Camarilla / Inner circle');
    expect(icStat?.tooltip).toContain('Sect: Camarilla');
    expect(icStat?.tooltip).toContain('Title: Inner circle (4 votes)');
    expect(icStat?.tooltip).toContain('Additional votes: +2 votes');
    expect(icStat?.tooltip).toContain('+2 votes from Crown of Thorns');
    expect(icStat?.tooltip).toContain('Additional ballots: +1 ballot');
    expect(icStat?.tooltip).toContain('+1 ballot from Gerald Windham');

    const prStat = buildEntityStats(priscus, i18n.t).find((s) => s.key === 'sectTitle');
    expect(prStat?.label).toBe('Sabbat / Priscus');
    expect(prStat?.tooltip).toContain('Title: Priscus (1 ballot)');

    const anStat = buildEntityStats(anarchBaron, i18n.t).find((s) => s.key === 'sectTitle');
    expect(anStat?.label).toBe('Anarch / Contested Title: Baron');
    expect(anStat?.tooltip).toContain('Title: Baron (0 votes)');

    const lbStat = buildEntityStats(laibonMagaji, i18n.t).find((s) => s.key === 'sectTitle');
    expect(lbStat?.label).toBe('Laibon / Magaji');
    expect(lbStat?.tooltip).toContain('Title: Magaji (2 votes)');

    const inStat = buildEntityStats(independentVotes, i18n.t).find((s) => s.key === 'sectTitle');
    expect(inStat?.label).toBe('Independent / 2 votes');
    expect(inStat?.tooltip).toContain('Title: 2 votes (2 votes)');
  });

  it('includes a merged stat pill when merged attribute is true and omits it otherwise', () => {
    const mergedVamp: ClientEntity = {
      id: 'v-merged',
      type: 'CARD',
      region: 'READY',
      evaluatedAttributes: {
        merged: { value: 'true', explanations: [] },
        mergedCardId: { value: '201362', explanations: [] },
      },
    };
    const normalVamp: ClientEntity = {
      id: 'v-normal',
      type: 'CARD',
      region: 'READY',
      evaluatedAttributes: {
        blood: { value: '5', explanations: [] },
      },
    };

    const mergedStat = buildEntityStats(mergedVamp, i18n.t).find((s) => s.key === 'merged');
    expect(mergedStat).toBeDefined();
    expect(mergedStat?.label).toBe('Merged');
    expect(mergedStat?.tooltip).toContain('Advanced and base card abilities');

    expect(buildEntityStats(normalVamp, i18n.t).find((s) => s.key === 'merged')).toBeUndefined();
  });
});

describe('ally/permanent effectLevel UI helpers', () => {
  it('formats PixiJS tile badges for inferior and superior discipline levels', () => {
    const supAlly: ClientEntity = {
      id: 'a1',
      type: 'CARD',
      region: 'READY',
      evaluatedAttributes: { effectLevel: { value: 'superior', explanations: [] } },
    };
    const infAlly: ClientEntity = {
      id: 'a2',
      type: 'CARD',
      region: 'UNCONTROLLED',
      attributes: { effectLevel: 'inferior' },
    };
    const multiDisc: ClientEntity = {
      id: 'a3',
      type: 'CARD',
      region: 'READY',
      evaluatedAttributes: {
        effectLevel: { value: 'superior', explanations: [] },
        effectDisciplines: { value: 'ani, pro', explanations: [] },
      },
    };
    const plainAlly: ClientEntity = {
      id: 'a4',
      type: 'CARD',
      region: 'READY',
      evaluatedAttributes: { life: { value: '4', explanations: [] } },
    };

    expect(formatPixiEffectLevelBadge(supAlly, ['nec'])).toEqual({
      label: 'NEC',
      isSuperior: true,
    });
    expect(formatPixiEffectLevelBadge(infAlly, ['nec'])).toEqual({
      label: 'nec',
      isSuperior: false,
    });
    expect(formatPixiEffectLevelBadge(supAlly, ['ani', 'pro'])).toEqual({
      label: 'SUP',
      isSuperior: true,
    });
    expect(parseEntityEffectDisciplines(multiDisc)).toEqual(['ani', 'pro']);
    expect(formatPixiEffectLevelBadge(multiDisc, ['ani', 'pro'])).toEqual({
      label: 'ANI/PRO',
      isSuperior: true,
    });
    expect(formatPixiEffectLevelBadge(plainAlly, ['nec'])).toBeNull();
  });

  it('highlights active tier and dims inactive tier in card text, preserving "As above" inheritance', () => {
    const distinctText = [
      'Wraith with 1 life. 1 strength, 0 bleed.',
      '[nec] Puppeteer can take control of an ally.',
      '[NEC] Puppeteer can take control of a vampire with capacity less than 4.',
    ].join('\n');

    expect(splitCardTextByEffectLevel(distinctText, 'inferior')).toEqual([
      { text: 'Wraith with 1 life. 1 strength, 0 bleed.', tier: 'neutral' },
      { text: '[nec] Puppeteer can take control of an ally.', tier: 'active' },
      {
        text: '[NEC] Puppeteer can take control of a vampire with capacity less than 4.',
        tier: 'inactive',
      },
    ]);

    expect(splitCardTextByEffectLevel(distinctText, 'superior')).toEqual([
      { text: 'Wraith with 1 life. 1 strength, 0 bleed.', tier: 'neutral' },
      { text: '[nec] Puppeteer can take control of an ally.', tier: 'inactive' },
      {
        text: '[NEC] Puppeteer can take control of a vampire with capacity less than 4.',
        tier: 'active',
      },
    ]);

    const additiveText = [
      'Demon with 2 life. 1 strength, 1 bleed.',
      '[dai] Once per combat, burn 1 life to prevent 2 damage.',
      '[DAI] As above, and gets +1 stealth.',
    ].join('\n');

    expect(splitCardTextByEffectLevel(additiveText, 'superior')).toEqual([
      { text: 'Demon with 2 life. 1 strength, 1 bleed.', tier: 'neutral' },
      { text: '[dai] Once per combat, burn 1 life to prevent 2 damage.', tier: 'active' },
      { text: '[DAI] As above, and gets +1 stealth.', tier: 'active' },
    ]);

    expect(splitCardTextByEffectLevel(additiveText, null).every((s) => s.tier === 'neutral')).toBe(
      true,
    );
  });

  it('tokenizes inline bracketed discipline, action-type, merged, and conviction mentions into KRCG icons', () => {
    const tokens = tokenizeCardTextLine(
      '[dom][FOR] Give an acting vampire with Dementation [dem] +1 bleed. [ACTION] [ACTION MODIFIER] [COMBAT] [POLITICAL ACTION] [REACTION] [REFLEX] [FLIGHT] [MERGED] [2 CONVICTION] [UNKNOWN]',
    );

    expect(tokens).toEqual([
      {
        kind: 'discipline',
        raw: '[dom]',
        icon: {
          name: 'Dominate',
          code: 'dom',
          level: 'INFERIOR',
          url: `${KRCG_DISC_SVG_BASE}/inf/dom.svg`,
        },
      },
      {
        kind: 'discipline',
        raw: '[FOR]',
        icon: {
          name: 'Fortitude',
          code: 'for',
          level: 'SUPERIOR',
          url: `${KRCG_DISC_SVG_BASE}/sup/for.svg`,
        },
      },
      { kind: 'text', text: ' Give an acting vampire with Dementation ' },
      {
        kind: 'discipline',
        raw: '[dem]',
        icon: {
          name: 'Dementation',
          code: 'dem',
          level: 'INFERIOR',
          url: `${KRCG_DISC_SVG_BASE}/inf/dem.svg`,
        },
      },
      { kind: 'text', text: ' +1 bleed. ' },
      {
        kind: 'symbol',
        raw: '[ACTION]',
        label: 'Action',
        url: `${KRCG_ICON_SVG_BASE}/action.svg`,
      },
      { kind: 'text', text: ' ' },
      {
        kind: 'symbol',
        raw: '[ACTION MODIFIER]',
        label: 'Action Modifier',
        url: `${KRCG_ICON_SVG_BASE}/modifier.svg`,
      },
      { kind: 'text', text: ' ' },
      {
        kind: 'symbol',
        raw: '[COMBAT]',
        label: 'Combat',
        url: `${KRCG_ICON_SVG_BASE}/combat.svg`,
      },
      { kind: 'text', text: ' ' },
      {
        kind: 'symbol',
        raw: '[POLITICAL ACTION]',
        label: 'Political Action',
        url: `${KRCG_ICON_SVG_BASE}/political.svg`,
      },
      { kind: 'text', text: ' ' },
      {
        kind: 'symbol',
        raw: '[REACTION]',
        label: 'Reaction',
        url: `${KRCG_ICON_SVG_BASE}/reaction.svg`,
      },
      { kind: 'text', text: ' ' },
      {
        kind: 'symbol',
        raw: '[REFLEX]',
        label: 'Reflex',
        url: `${KRCG_ICON_SVG_BASE}/reflex.svg`,
      },
      { kind: 'text', text: ' ' },
      {
        kind: 'discipline',
        raw: '[FLIGHT]',
        icon: {
          name: 'Flight',
          code: 'fli',
          level: 'INFERIOR',
          url: `${KRCG_DISC_SVG_BASE}/inf/fli.svg`,
        },
      },
      { kind: 'text', text: ' ' },
      {
        kind: 'symbol',
        raw: '[MERGED]',
        label: 'Merged',
        url: `${KRCG_ICON_SVG_BASE}/merged.svg`,
      },
      { kind: 'text', text: ' ' },
      {
        kind: 'symbol',
        raw: '[2 CONVICTION]',
        label: '2 Conviction',
        url: `${KRCG_ICON_SVG_BASE}/conviction.svg`,
        countPrefix: '2',
      },
      { kind: 'text', text: ' [UNKNOWN]' },
    ]);
  });

  it('bolds leading requirement/usability sentences on the first line while preserving trait prefixes and effect text', () => {
    const summarizeRuns = (line: string) =>
      splitFirstLineRequirementRuns(line).map((run) => ({
        bold: run.bold,
        text: run.tokens.map((tok) => (tok.kind === 'text' ? tok.text : tok.raw)).join(''),
      }));

    // Multi-sentence requirement header (all bold)
    expect(
      summarizeRuns(
        'Requires a baron. Only usable if a minion is bleeding you, after blocks are declined.',
      ),
    ).toEqual([
      {
        bold: true,
        text: 'Requires a baron. Only usable if a minion is bleeding you, after blocks are declined.',
      },
    ]);

    // Short card-trait prefix followed by requirement sentence
    expect(
      summarizeRuns('Unique melee weapon. Only usable by a vampire with capacity 6 or more.'),
    ).toEqual([
      { bold: false, text: 'Unique melee weapon. ' },
      { bold: true, text: 'Only usable by a vampire with capacity 6 or more.' },
    ]);

    // Single-line card: bold only the leading requirement sentences, not the effect body
    expect(
      summarizeRuns(
        'Only usable before range is determined. Retainers on the opposing minion lose their abilities this combat.',
      ),
    ).toEqual([
      { bold: true, text: 'Only usable before range is determined. ' },
      { bold: false, text: 'Retainers on the opposing minion lose their abilities this combat.' },
    ]);

    // Discipline-prefixed first line stays normal weight (with icons tokenized)
    const discLine = splitFirstLineRequirementRuns('[for] Only usable by a vampire being burned.');
    expect(discLine).toHaveLength(1);
    expect(discLine[0]?.bold).toBe(false);
    expect(discLine[0]?.tokens[0]?.kind).toBe('discipline');

    // Crypt vampire text is never falsely bolded
    expect(summarizeRuns('Camarilla: Madison gets +1 bleed.')).toEqual([
      { bold: false, text: 'Camarilla: Madison gets +1 bleed.' },
    ]);
  });

  it('parses per-player corruptionCounters strings and ignores malformed or non-positive entries', () => {
    expect(parseCorruptionCounters(null)).toEqual({ total: 0, entries: [] });
    expect(parseCorruptionCounters('')).toEqual({ total: 0, entries: [] });
    expect(parseCorruptionCounters('p1:2,p2:1,bad,p3:0,p4:-2,:3,p5:abc')).toEqual({
      total: 3,
      entries: [
        { playerId: 'p1', count: 2 },
        { playerId: 'p2', count: 1 },
      ],
    });
    expect(parseCorruptionCounters('p1:1, p1:2')).toEqual({
      total: 3,
      entries: [{ playerId: 'p1', count: 3 }],
    });
  });

  it('includes a corruption stat pill with per-player tooltip breakdown when a minion has corruption counters', async () => {
    await i18n.changeLanguage('en');
    const playersById: Record<string, ClientPlayer> = {
      '11111111-1111-1111-1111-111111111111': {
        id: '11111111-1111-1111-1111-111111111111',
        attributes: { name: 'Alice' },
        evaluatedAttributes: {},
        cryptCount: 12,
        libraryCount: 60,
        handCount: 7,
      },
      '22222222-2222-2222-2222-222222222222': {
        id: '22222222-2222-2222-2222-222222222222',
        attributes: { name: 'Bob' },
        evaluatedAttributes: {},
        cryptCount: 12,
        libraryCount: 60,
        handCount: 7,
      },
    };
    const corrupted: ClientEntity = {
      id: 'v-corrupt',
      type: 'CARD',
      region: 'READY',
      controllerId: '22222222-2222-2222-2222-222222222222',
      attributes: {
        blood: '3',
        capacity: '6',
        corruptionCounters:
          '11111111-1111-1111-1111-111111111111:2,22222222-2222-2222-2222-222222222222:1',
      },
      evaluatedAttributes: {},
    };
    const stats = buildEntityStats(corrupted, i18n.t, playersById);
    const corruptionStat = stats.find((s) => s.key === 'corruptionCounters');
    expect(corruptionStat).toEqual({
      key: 'corruptionCounters',
      label: 'Corruption 3',
      explanations: [],
      tooltip: 'Corruption 3\nAlice: 2\nBob: 1',
    });

    const clean: ClientEntity = {
      id: 'v-clean',
      type: 'CARD',
      region: 'READY',
      controllerId: '22222222-2222-2222-2222-222222222222',
      attributes: { blood: '3', capacity: '6' },
      evaluatedAttributes: {},
    };
    expect(buildEntityStats(clean, i18n.t, playersById).find((s) => s.key === 'corruptionCounters'))
      .toBeUndefined();
  });
});
