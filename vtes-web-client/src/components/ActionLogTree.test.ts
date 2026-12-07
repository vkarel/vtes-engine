import { describe, expect, it } from 'vitest';

import {
  buildActionLogTree,
  countActionLogDescendants,
  parseActionLogDetailSegments,
  splitLabelDisciplineTokens,
} from './ActionLogTree';
import type { ClientActionLogEntry } from '../types/protocol';

describe('ActionLogTree helpers', () => {
  it('classifies discipline, delta, target, outcome, and default detail segments', () => {
    expect(
      parseActionLogDetailSegments(
        '[DOM] · +3 bleed · target: Bob · redirected to Carol · Bob lost 4 pool (bleed)',
      ),
    ).toEqual([
      { text: '[DOM]', kind: 'discipline' },
      { text: '+3 bleed', kind: 'delta' },
      { text: 'target: Bob', kind: 'target' },
      { text: 'redirected to Carol', kind: 'target' },
      { text: 'Bob lost 4 pool (bleed)', kind: 'outcome' },
    ]);

    expect(
      parseActionLogDetailSegments(
        '+1 intercept · declares block (intercept 1 vs stealth 1) · Referendum passed (3 for, 0 against)',
      ),
    ).toEqual([
      { text: '+1 intercept', kind: 'delta' },
      { text: 'declares block (intercept 1 vs stealth 1)', kind: 'delta' },
      { text: 'Referendum passed (3 for, 0 against)', kind: 'outcome' },
    ]);

    expect(parseActionLogDetailSegments('intercept 0 vs stealth 1')).toEqual([
      { text: 'intercept 0 vs stealth 1', kind: 'delta' },
    ]);

    expect(parseActionLogDetailSegments(null)).toEqual([]);
    expect(parseActionLogDetailSegments('   ')).toEqual([]);
  });

  it('builds multi-level nested trees and counts descendants accurately', () => {
    const entries: ClientActionLogEntry[] = [
      {
        id: 'root',
        parentId: null,
        sequence: 1,
        round: 1,
        phase: 'MINION',
        actionType: 'ACTION',
        gameActionId: 'standard_bleed',
        label: 'Bleed',
        playerId: 'p1',
        playerName: 'Alice',
        minionName: 'Hellene',
        cancelled: false,
      },
      {
        id: 'mod',
        parentId: 'root',
        sequence: 2,
        round: 1,
        phase: 'MINION',
        actionType: 'MODIFIER',
        gameActionId: '100401_2',
        label: 'Conditioning',
        playerId: 'p1',
        playerName: 'Alice',
        minionName: 'Hellene',
        detail: '[DOM] · +3 bleed',
        cancelled: false,
      },
      {
        id: 'cancel',
        parentId: 'mod',
        sequence: 3,
        round: 1,
        phase: 'MINION',
        actionType: 'MASTER',
        gameActionId: '100547',
        label: 'Direct Intervention',
        playerId: 'p2',
        playerName: 'Bob',
        cancelled: false,
      },
      {
        id: 'combat',
        parentId: 'root',
        sequence: 4,
        round: 1,
        phase: 'MINION',
        actionType: 'COMBAT',
        gameActionId: 'combat_strike',
        label: 'Strike',
        playerId: 'p1',
        playerName: 'Alice',
        minionName: 'Hellene',
        detail: 'Hand strike for 1',
        cancelled: false,
      },
    ];

    const roots = buildActionLogTree(entries);
    expect(roots).toHaveLength(1);
    expect(roots[0]?.entry.id).toBe('root');
    expect(roots[0]?.children.map((c) => c.entry.id)).toEqual(['mod', 'combat']);
    expect(roots[0]?.children[0]?.children.map((c) => c.entry.id)).toEqual(['cancel']);
    expect(countActionLogDescendants(roots[0]!)).toBe(3);
    expect(countActionLogDescendants(roots[0]!.children[0]!)).toBe(1);
  });

  it('splits inline bracketed discipline tokens from action log labels', () => {
    const parsed = splitLabelDisciplineTokens('Govern the Unaligned [DOM]');
    expect(parsed.text).toBe('Govern the Unaligned');
    expect(parsed.disciplines.map((d) => `${d.code}:${d.level}`)).toEqual(['dom:SUPERIOR']);

    const multi = splitLabelDisciplineTokens('Dual Action [aus][DEM]');
    expect(multi.text).toBe('Dual Action');
    expect(multi.disciplines.map((d) => `${d.code}:${d.level}`)).toEqual([
      'aus:INFERIOR',
      'dem:SUPERIOR',
    ]);

    expect(splitLabelDisciplineTokens('Bleed')).toEqual({
      text: 'Bleed',
      disciplines: [],
    });
  });
});
