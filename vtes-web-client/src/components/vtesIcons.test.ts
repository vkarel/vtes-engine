import { describe, expect, it } from 'vitest';

import type { ClientEntity } from '../types/protocol';
import {
  extractDisciplineCodeIcons,
  extractEntityDisciplines,
  KRCG_CLAN_SVG_BASE,
  KRCG_DISC_SVG_BASE,
  KRCG_ICON_SVG_BASE,
  resolveActionLogCardTypeIcons,
  resolveCardTypeIconUrl,
  resolveClanIconUrl,
  resolveDisciplineCodeIcon,
  resolveDisciplineDisplayName,
  resolveDisciplineIconUrl,
  resolvePlayModeDisciplineIcons,
} from './vtesIcons';

describe('vtesIcons', () => {
  it('resolves KRCG clan SVG URLs for standard and multi-word clans', () => {
    expect(resolveClanIconUrl('Ventrue')).toBe(`${KRCG_CLAN_SVG_BASE}/ventrue.svg`);
    expect(resolveClanIconUrl('Banu Haqim')).toBe(`${KRCG_CLAN_SVG_BASE}/banuhaqim.svg`);
    expect(resolveClanIconUrl('Ventrue antitribu')).toBe(
      `${KRCG_CLAN_SVG_BASE}/ventrueantitribu.svg`,
    );
    expect(resolveClanIconUrl('Daughters of Cacophony')).toBe(
      `${KRCG_CLAN_SVG_BASE}/daughtersofcacophony.svg`,
    );
    expect(resolveClanIconUrl('Daughter of Cacophony')).toBe(
      `${KRCG_CLAN_SVG_BASE}/daughtersofcacophony.svg`,
    );
    expect(resolveClanIconUrl('DAUGHTER_OF_CACOPHONY')).toBe(
      `${KRCG_CLAN_SVG_BASE}/daughtersofcacophony.svg`,
    );
    expect(resolveClanIconUrl('Abomination')).toBe(`${KRCG_CLAN_SVG_BASE}/abominations.svg`);
    expect(resolveClanIconUrl('Ahrimane')).toBe(`${KRCG_CLAN_SVG_BASE}/ahrimanes.svg`);
    expect(resolveClanIconUrl('Blood Brother')).toBe(`${KRCG_CLAN_SVG_BASE}/bloodbrothers.svg`);
    expect(resolveClanIconUrl('Gargoyle')).toBe(`${KRCG_CLAN_SVG_BASE}/gargoyles.svg`);
    expect(resolveClanIconUrl('Harbinger of Skulls')).toBe(
      `${KRCG_CLAN_SVG_BASE}/harbingersofskulls.svg`,
    );
    expect(resolveClanIconUrl('Follower of Set')).toBe(
      `${KRCG_CLAN_SVG_BASE}/followersofset.svg`,
    );
    expect(resolveClanIconUrl('VENTRUE_ANTITRIBU')).toBe(
      `${KRCG_CLAN_SVG_BASE}/ventrueantitribu.svg`,
    );
    expect(resolveClanIconUrl(null)).toBeNull();
    expect(resolveClanIconUrl('')).toBeNull();
  });

  it('resolves KRCG discipline SVG URLs for inferior, superior, and Blood Sorcery', () => {
    expect(resolveDisciplineIconUrl('Auspex', 'INFERIOR')).toBe(
      `${KRCG_DISC_SVG_BASE}/inf/aus.svg`,
    );
    expect(resolveDisciplineIconUrl('Presence', 'SUPERIOR')).toBe(
      `${KRCG_DISC_SVG_BASE}/sup/pre.svg`,
    );
    expect(resolveDisciplineIconUrl('Blood Sorcery', 'SUPERIOR')).toBe(
      `${KRCG_DISC_SVG_BASE}/sup/tha.svg`,
    );
    expect(resolveDisciplineIconUrl('Flight', 'SUPERIOR')).toBe(
      `${KRCG_DISC_SVG_BASE}/inf/fli.svg`,
    );
    expect(resolveDisciplineIconUrl('Auspex', 'NONE')).toBeNull();
    expect(resolveDisciplineIconUrl('Unknown', 'INFERIOR')).toBeNull();
  });

  it('extracts current evaluated disciplines ordered inferior before superior', () => {
    const entity: ClientEntity = {
      id: 'v1',
      type: 'MINION',
      region: 'READY',
      controllerId: 'p1',
      cardId: '200427',
      attributes: null,
      evaluatedAttributes: {
        clan: { value: 'Toreador', explanations: [] },
        Celerity: { value: 'INFERIOR', explanations: [] },
        Auspex: { value: 'SUPERIOR', explanations: [] },
        Dominate: { value: 'SUPERIOR', explanations: [] },
        Presence: { value: 'SUPERIOR', explanations: [] },
        'Blood Sorcery': { value: 'NONE', explanations: [] },
      },
      usableGameActions: null,
    };

    const icons = extractEntityDisciplines(entity);
    expect(icons.map((i) => `${i.code}:${i.level}`)).toEqual([
      'cel:INFERIOR',
      'aus:SUPERIOR',
      'dom:SUPERIOR',
      'pre:SUPERIOR',
    ]);
  });

  it('resolves 3-letter discipline codes and bracketed tokens to KRCG discipline icons', () => {
    expect(resolveDisciplineCodeIcon('dom')).toEqual({
      name: 'Dominate',
      code: 'dom',
      level: 'INFERIOR',
      url: `${KRCG_DISC_SVG_BASE}/inf/dom.svg`,
    });
    expect(resolveDisciplineCodeIcon('DOM')).toEqual({
      name: 'Dominate',
      code: 'dom',
      level: 'SUPERIOR',
      url: `${KRCG_DISC_SVG_BASE}/sup/dom.svg`,
    });
    expect(resolveDisciplineCodeIcon('FLI')?.url).toBe(`${KRCG_DISC_SVG_BASE}/inf/fli.svg`);
    expect(resolveDisciplineCodeIcon('zzz')).toBeNull();

    expect(extractDisciplineCodeIcons('[dom][FOR]').map((d) => `${d.code}:${d.level}`)).toEqual([
      'dom:INFERIOR',
      'for:SUPERIOR',
    ]);
  });

  it('resolves VTES card type and action type icon URLs with card-type precedence', () => {
    expect(resolveCardTypeIconUrl('Action Modifier')).toBe(`${KRCG_ICON_SVG_BASE}/modifier.svg`);
    expect(resolveCardTypeIconUrl('Political Action')).toBe(`${KRCG_ICON_SVG_BASE}/political.svg`);
    expect(resolveCardTypeIconUrl('REACTION')).toBe(`${KRCG_ICON_SVG_BASE}/reaction.svg`);
    expect(resolveCardTypeIconUrl('USE')).toBeNull();

    expect(resolveActionLogCardTypeIcons(['Action Modifier', 'Reaction'], 'MODIFIER')).toEqual([
      { label: 'Action Modifier', url: `${KRCG_ICON_SVG_BASE}/modifier.svg` },
      { label: 'Reaction', url: `${KRCG_ICON_SVG_BASE}/reaction.svg` },
    ]);
    expect(resolveActionLogCardTypeIcons(undefined, 'COMBAT')).toEqual([
      { label: 'COMBAT', url: `${KRCG_ICON_SVG_BASE}/combat.svg` },
    ]);
    expect(resolveActionLogCardTypeIcons(undefined, 'USE')).toEqual([]);
  });

  it('resolves play-mode discipline icons for inferior, superior, multi-discipline, and single-discipline fallback', () => {
    expect(resolvePlayModeDisciplineIcons('inferior', ['dom'])).toEqual([
      {
        name: 'Dominate',
        code: 'dom',
        level: 'INFERIOR',
        url: `${KRCG_DISC_SVG_BASE}/inf/dom.svg`,
      },
    ]);

    expect(resolvePlayModeDisciplineIcons('superior', ['DOM'])).toEqual([
      {
        name: 'Dominate',
        code: 'dom',
        level: 'SUPERIOR',
        url: `${KRCG_DISC_SVG_BASE}/sup/dom.svg`,
      },
    ]);

    // Mixed-case multi-discipline preserves per-discipline inferior vs superior icons
    expect(
      resolvePlayModeDisciplineIcons('superior', ['dom', 'FOR']).map((d) => `${d.code}:${d.level}`),
    ).toEqual(['dom:INFERIOR', 'for:SUPERIOR']);

    // Multi-discipline inferior selection (e.g. Anarch multi-discipline opt-out cards)
    expect(
      resolvePlayModeDisciplineIcons('inferior', ['ani', 'obf', 'pre']).map(
        (d) => `${d.code}:${d.level}`,
      ),
    ).toEqual(['ani:INFERIOR', 'obf:INFERIOR', 'pre:INFERIOR']);

    // Lowercase explicit code upgraded when effectLevel is superior
    expect(resolvePlayModeDisciplineIcons('superior', ['dom'])).toEqual([
      {
        name: 'Dominate',
        code: 'dom',
        level: 'SUPERIOR',
        url: `${KRCG_DISC_SVG_BASE}/sup/dom.svg`,
      },
    ]);

    // Explicit disciplines without effectLevel infer level from token casing
    expect(resolvePlayModeDisciplineIcons(null, ['obf']).map((d) => `${d.code}:${d.level}`)).toEqual(
      ['obf:INFERIOR'],
    );
    expect(resolvePlayModeDisciplineIcons(null, ['OBF']).map((d) => `${d.code}:${d.level}`)).toEqual(
      ['obf:SUPERIOR'],
    );

    // Single-discipline card fallback when protocol omits explicit disciplines
    expect(resolvePlayModeDisciplineIcons('superior', null, ['dom'])).toEqual([
      {
        name: 'Dominate',
        code: 'dom',
        level: 'SUPERIOR',
        url: `${KRCG_DISC_SVG_BASE}/sup/dom.svg`,
      },
    ]);
    expect(resolvePlayModeDisciplineIcons('inferior', [], ['aus'])).toEqual([
      {
        name: 'Auspex',
        code: 'aus',
        level: 'INFERIOR',
        url: `${KRCG_DISC_SVG_BASE}/inf/aus.svg`,
      },
    ]);

    // Multi-discipline card fallback is never guessed when explicit disciplines are absent
    expect(resolvePlayModeDisciplineIcons('superior', null, ['dom', 'for'])).toEqual([]);

    // No chosen mode yields empty list even if card has a printed discipline
    expect(resolvePlayModeDisciplineIcons(null, null, ['dom'])).toEqual([]);

    // Full discipline names and single-level codes (e.g. Flight) resolve cleanly
    expect(resolvePlayModeDisciplineIcons('superior', ['Blood Sorcery'])[0]?.url).toBe(
      `${KRCG_DISC_SVG_BASE}/sup/tha.svg`,
    );
    expect(resolvePlayModeDisciplineIcons('superior', ['FLI'])[0]?.url).toBe(
      `${KRCG_DISC_SVG_BASE}/inf/fli.svg`,
    );
  });

  it('resolves 3-letter discipline codes to full display names and preserves unknown/full names', () => {
    expect(resolveDisciplineDisplayName('ani')).toBe('Animalism');
    expect(resolveDisciplineDisplayName('DOM')).toBe('Dominate');
    expect(resolveDisciplineDisplayName('tha')).toBe('Blood Sorcery');
    expect(resolveDisciplineDisplayName('fli')).toBe('Flight');
    expect(resolveDisciplineDisplayName('def')).toBe('Defense');
    expect(resolveDisciplineDisplayName('Auspex')).toBe('Auspex');
    expect(resolveDisciplineDisplayName('  ')).toBe('');
  });
});
