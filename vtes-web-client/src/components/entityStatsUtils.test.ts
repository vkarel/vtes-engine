import { describe, expect, it } from 'vitest';

import i18n from '../i18n';
import type { ClientEntity } from '../types/protocol';
import { buildEntityStats } from './entityStatsUtils';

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
});
