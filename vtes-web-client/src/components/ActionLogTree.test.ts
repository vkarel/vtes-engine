import { describe, expect, it } from 'vitest';

import {
  buildActionLogTree,
  collectCollapsibleNodeIds,
  countActionLogDescendants,
  EMPTY_ACTION_LOG_COLLAPSE_STATE,
  parseActionLogDetailSegments,
  reconcileActionLogCollapseState,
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

  it('auto-collapses concluded actions and all nested details while keeping active actions open and respecting manual toggles', () => {
    const bleedEntries: ClientActionLogEntry[] = [
      {
        id: 'root-1',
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
        id: 'mod-1',
        parentId: 'root-1',
        sequence: 2,
        round: 1,
        phase: 'MINION',
        actionType: 'MODIFIER',
        gameActionId: '100401_2',
        label: 'Conditioning',
        playerId: 'p1',
        playerName: 'Alice',
        minionName: 'Hellene',
        cancelled: false,
      },
      {
        id: 'cancel-1',
        parentId: 'mod-1',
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
    ];
    const roots1 = buildActionLogTree(bleedEntries);
    expect(collectCollapsibleNodeIds(roots1[0]!)).toEqual(['root-1', 'mod-1']);

    // While root-1 is active, neither root-1 nor mod-1 is collapsed
    const whileActive = reconcileActionLogCollapseState(
      EMPTY_ACTION_LOG_COLLAPSE_STATE,
      roots1,
      new Set(['root-1']),
    );
    expect(whileActive.collapsedIds.size).toBe(0);

    // Once root-1 concludes (removed from activeLogIds), root-1 and nested mod-1 both collapse automatically
    const afterConcluded = reconcileActionLogCollapseState(whileActive, roots1, new Set());
    expect(afterConcluded.collapsedIds.has('root-1')).toBe(true);
    expect(afterConcluded.collapsedIds.has('mod-1')).toBe(true);

    // User manually re-expands root-1; a later concluded action does not re-collapse root-1
    const manuallyExpanded = {
      ...afterConcluded,
      collapsedIds: new Set(['mod-1']),
    };
    const withSecondAction = buildActionLogTree([
      ...bleedEntries,
      {
        id: 'root-2',
        parentId: null,
        sequence: 4,
        round: 1,
        phase: 'MINION',
        actionType: 'ACTION',
        gameActionId: 'standard_hunt',
        label: 'Hunt',
        playerId: 'p1',
        playerName: 'Alice',
        minionName: 'Hellene',
        cancelled: false,
      },
      {
        id: 'child-2',
        parentId: 'root-2',
        sequence: 5,
        round: 1,
        phase: 'MINION',
        actionType: 'USE',
        gameActionId: 'blocks_declined',
        label: 'Blocks declined',
        playerId: 'p2',
        playerName: 'Bob',
        cancelled: false,
      },
    ]);
    const afterSecondConcluded = reconcileActionLogCollapseState(
      manuallyExpanded,
      withSecondAction,
      new Set(),
    );
    expect(afterSecondConcluded.collapsedIds.has('root-1')).toBe(false);
    expect(afterSecondConcluded.collapsedIds.has('root-2')).toBe(true);

    // Resetting entries clears collapse tracking
    const reset = reconcileActionLogCollapseState(afterSecondConcluded, [], new Set());
    expect(reset.collapsedIds.size).toBe(0);
    expect(reset.seenRootIds.size).toBe(0);
  });
});
