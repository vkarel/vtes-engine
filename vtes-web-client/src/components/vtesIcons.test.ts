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
  resolveDisciplineIconUrl,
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
});
