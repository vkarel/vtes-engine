import { describe, expect, it } from 'vitest';

import i18n from '../i18n';
import type { ClientEntity } from '../types/protocol';
import {
  buildEntityStats,
  formatPixiEffectLevelBadge,
  parseEntityEffectDisciplines,
  splitCardTextByEffectLevel,
  splitFirstLineRequirementRuns,
  tokenizeCardTextLine,
} from './entityStatsUtils';
import { KRCG_DISC_SVG_BASE, KRCG_ICON_SVG_BASE } from './vtesIcons';

describe('buildEntityStats', () => {
  it('attaches evaluated attribute explanations for modified stats and sect/path', async () => {
    await i18n.changeLanguage('en');
    const entity: ClientEntity = {
      id: 'v1',
      type: 'CARD',
      region: 'READY',
      evaluatedAttributes: {
        sect: { value: 'Sabbat', explanations: [] },
        path: { value: 'Caine', explanations: ['Path of Caine'] },
        blood: { value: '4', explanations: [] },
        bleedAmount: { value: '2', explanations: ['+1 bleed from Conditioning'] },
        strength: { value: '2', explanations: ['+1 strength from Potence'] },
        stealth: { value: '0', explanations: [] },
        intercept: { value: '1', explanations: ['+1 intercept from Sport Bike'] },
      },
    };

    const stats = buildEntityStats(entity, i18n.t);
    const byKey = Object.fromEntries(stats.map((s) => [s.key, s]));

    expect(byKey.sect?.label).toBe('Sect: Sabbat');
    expect(byKey.path?.label).toBe('Path: Caine');
    expect(byKey.path?.explanations).toEqual(['Path of Caine']);
    expect(byKey.bleedAmount?.explanations).toEqual(['+1 bleed from Conditioning']);
    expect(byKey.strength?.explanations).toEqual(['+1 strength from Potence']);
    expect(byKey.intercept?.explanations).toEqual(['+1 intercept from Sport Bike']);
    expect(byKey.stealth).toBeUndefined();
  });

  it('displays huntAmount for vampires but omits it for allies', async () => {
    await i18n.changeLanguage('en');
    const vampire: ClientEntity = {
      id: 'v1',
      type: 'CARD',
      region: 'READY',
      evaluatedAttributes: {
        capacity: { value: '6', explanations: [] },
        blood: { value: '6', explanations: [] },
        huntAmount: { value: '2', explanations: ['+1 hunt from Aaron\'s Feeding Razor'] },
      },
    };
    const ally: ClientEntity = {
      id: 'a1',
      type: 'CARD',
      region: 'READY',
      evaluatedAttributes: {
        life: { value: '4', explanations: [] },
        strength: { value: '2', explanations: [] },
        huntAmount: { value: '2', explanations: ['+1 hunt from Aaron\'s Feeding Razor'] },
      },
    };

    const vampByKey = Object.fromEntries(buildEntityStats(vampire, i18n.t).map((s) => [s.key, s]));
    const allyByKey = Object.fromEntries(buildEntityStats(ally, i18n.t).map((s) => [s.key, s]));

    expect(vampByKey.huntAmount?.label).toBe('Hunt 2');
    expect(allyByKey.huntAmount).toBeUndefined();
    expect(allyByKey.life?.label).toBe('Life 4');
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
});
