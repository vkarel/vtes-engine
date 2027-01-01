import { describe, expect, it } from 'vitest';

import {
  buildActionLogHierarchy,
  buildActionLogTree,
  buildCardNameIndex,
  collectCollapsibleNodeIds,
  countActionLogDescendants,
  countPhaseGroupEntries,
  countRoundGroupEntries,
  EMPTY_ACTION_LOG_COLLAPSE_STATE,
  filterActionLogEntries,
  formatChatLogTimestamp,
  GAME_CHAT_ACTION_ID,
  isChatLogEntry,
  parseActionLogDetailSegments,
  reconcileActionLogCollapseState,
  resolveActionLogDetailCardMention,
  splitLabelDisciplineTokens,
} from './ActionLogTree';
import type { ClientActionLogEntry, KrcgCard } from '../types/protocol';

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

  it('builds Round -> Phase -> Action -> Effect hierarchy and counts entries accurately', () => {
    const entries: ClientActionLogEntry[] = [
      {
        id: 'master-1',
        parentId: null,
        sequence: 1,
        round: 1,
        phase: 'MASTER',
        actionType: 'MASTER',
        gameActionId: '100199',
        label: 'Blood Doll',
        playerId: 'p1',
        playerName: 'Alice',
        cancelled: false,
      },
      {
        id: 'root',
        parentId: null,
        sequence: 2,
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
        sequence: 3,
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
        sequence: 4,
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
        sequence: 5,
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
      {
        id: 'r2-master',
        parentId: null,
        sequence: 6,
        round: 2,
        phase: 'MASTER',
        actionType: 'MASTER',
        gameActionId: '102121',
        label: 'Villein',
        playerId: 'p2',
        playerName: 'Bob',
        cancelled: false,
      },
    ];

    const flatRoots = buildActionLogTree(entries);
    expect(flatRoots.map((r) => r.entry.id)).toEqual(['master-1', 'root', 'r2-master']);

    const hierarchy = buildActionLogHierarchy(entries);
    expect(hierarchy.map((r) => r.id)).toEqual(['round:1', 'round:2']);
    expect(hierarchy[0]!.phases.map((p) => p.id)).toEqual([
      'round:1:phase:MASTER:0',
      'round:1:phase:MINION:0',
    ]);
    expect(hierarchy[0]!.phases[1]!.actions[0]!.entry.id).toBe('root');
    expect(hierarchy[0]!.phases[1]!.actions[0]!.children.map((c) => c.entry.id)).toEqual([
      'mod',
      'combat',
    ]);
    expect(
      hierarchy[0]!.phases[1]!.actions[0]!.children[0]!.children.map((c) => c.entry.id),
    ).toEqual(['cancel']);
    expect(countActionLogDescendants(hierarchy[0]!.phases[1]!.actions[0]!)).toBe(3);
    expect(countPhaseGroupEntries(hierarchy[0]!.phases[1]!)).toBe(4);
    expect(countRoundGroupEntries(hierarchy[0]!)).toBe(5);
    expect(countRoundGroupEntries(hierarchy[1]!)).toBe(1);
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

  it('auto-collapses each action, phase, and round upon completion while keeping active branches open and preserving manual toggles', () => {
    const r1Master: ClientActionLogEntry = {
      id: 'master-1',
      parentId: null,
      sequence: 1,
      round: 1,
      phase: 'MASTER',
      actionType: 'MASTER',
      gameActionId: '100199',
      label: 'Blood Doll',
      playerId: 'p1',
      playerName: 'Alice',
      cancelled: false,
    };
    const bleedEntries: ClientActionLogEntry[] = [
      r1Master,
      {
        id: 'root-1',
        parentId: null,
        sequence: 2,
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
        sequence: 3,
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
        sequence: 4,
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

    // Step 1: Round 1, Master phase active
    const hMaster = buildActionLogHierarchy([r1Master]);
    const sMaster = reconcileActionLogCollapseState(
      EMPTY_ACTION_LOG_COLLAPSE_STATE,
      hMaster,
      new Set(['master-1']),
      1,
      'MASTER',
    );
    expect(sMaster.collapsedIds.has('round:1')).toBe(false);
    expect(sMaster.collapsedIds.has('round:1:phase:MASTER:0')).toBe(false);

    // Step 2: Advance to Round 1 Minion phase with active bleed (root-1) -> Master phase closes automatically!
    const hMinion = buildActionLogHierarchy(bleedEntries);
    expect(collectCollapsibleNodeIds(hMinion[0]!.phases[1]!.actions[0]!)).toEqual([
      'root-1',
      'mod-1',
    ]);
    const sMinionActive = reconcileActionLogCollapseState(
      sMaster,
      hMinion,
      new Set(['root-1']),
      1,
      'MINION',
    );
    expect(sMinionActive.collapsedIds.has('round:1')).toBe(false);
    expect(sMinionActive.collapsedIds.has('round:1:phase:MASTER:0')).toBe(true);
    expect(sMinionActive.collapsedIds.has('round:1:phase:MINION:0')).toBe(false);
    expect(sMinionActive.collapsedIds.has('root-1')).toBe(false);
    expect(sMinionActive.collapsedIds.has('mod-1')).toBe(false);

    // Step 3: Bleed concludes (still in Round 1 Minion) -> root-1 & mod-1 close, Minion phase & Round 1 stay open!
    const sBleedDone = reconcileActionLogCollapseState(
      sMinionActive,
      hMinion,
      new Set(),
      1,
      'MINION',
    );
    expect(sBleedDone.collapsedIds.has('round:1')).toBe(false);
    expect(sBleedDone.collapsedIds.has('round:1:phase:MINION:0')).toBe(false);
    expect(sBleedDone.collapsedIds.has('root-1')).toBe(true);
    expect(sBleedDone.collapsedIds.has('mod-1')).toBe(true);

    // Step 4: User manually re-expands root-1; moving to Round 2 closes Round 1 and its Minion phase,
    // while Round 2 Master stays open!
    const manuallyExpandedRoot1 = {
      ...sBleedDone,
      collapsedIds: new Set(['round:1:phase:MASTER:0', 'mod-1']),
    };
    const hRound2 = buildActionLogHierarchy([
      ...bleedEntries,
      {
        id: 'r2-master',
        parentId: null,
        sequence: 5,
        round: 2,
        phase: 'MASTER',
        actionType: 'MASTER',
        gameActionId: '102121',
        label: 'Villein',
        playerId: 'p2',
        playerName: 'Bob',
        cancelled: false,
      },
    ]);
    const sRound2 = reconcileActionLogCollapseState(
      manuallyExpandedRoot1,
      hRound2,
      new Set(['r2-master']),
      2,
      'MASTER',
    );
    expect(sRound2.collapsedIds.has('round:1')).toBe(true);
    expect(sRound2.collapsedIds.has('round:1:phase:MINION:0')).toBe(true);
    expect(sRound2.collapsedIds.has('round:2')).toBe(false);
    expect(sRound2.collapsedIds.has('round:2:phase:MASTER:0')).toBe(false);

    // User manually re-expands Round 1 -> later update in Round 2 preserves manual expansion!
    const manuallyExpandedR1 = {
      ...sRound2,
      collapsedIds: new Set(
        [...sRound2.collapsedIds].filter((id) => id !== 'round:1'),
      ),
    };
    const sRound2Done = reconcileActionLogCollapseState(
      manuallyExpandedR1,
      hRound2,
      new Set(),
      2,
      'MINION',
    );
    expect(sRound2Done.collapsedIds.has('round:1')).toBe(false);
    expect(sRound2Done.collapsedIds.has('round:2:phase:MASTER:0')).toBe(true);
    expect(sRound2Done.collapsedIds.has('round:2')).toBe(false);

    // Resetting entries clears collapse tracking
    const reset = reconcileActionLogCollapseState(sRound2Done, [], new Set(), null, null);
    expect(reset.collapsedIds.size).toBe(0);
    expect(reset.seenNodeIds.size).toBe(0);
  });

  it('indexes card names and resolves hoverable card mentions inside action log detail chips', () => {
    const cardsById: Record<string, KrcgCard> = {
      '100001': {
        id: '100001',
        name: '.44 Magnum',
        printedName: '.44 Magnum',
        types: ['Equipment'],
        url: 'https://static.krcg.org/card/44magnum.jpg',
      },
      '201557': {
        id: '201557',
        name: 'Madison (G6)',
        printedName: 'Madison',
        types: ['Vampire'],
        url: 'https://static.krcg.org/card/madisong6.jpg',
      },
      '100845': {
        id: '100845',
        name: 'Govern the Unaligned',
        printedName: 'Govern the Unaligned',
        types: ['Action'],
        url: '',
      },
    };

    const index = buildCardNameIndex(cardsById);

    expect(resolveActionLogDetailCardMention('target: Madison', index)).toEqual({
      prefix: 'target: ',
      cardText: 'Madison',
      suffix: '',
      card: cardsById['201557'],
    });

    expect(resolveActionLogDetailCardMention('equipped .44 Magnum', index)).toEqual({
      prefix: 'equipped ',
      cardText: '.44 Magnum',
      suffix: '',
      card: cardsById['100001'],
    });

    expect(resolveActionLogDetailCardMention('Madison (G6) gained 1 blood', index)).toEqual({
      prefix: '',
      cardText: 'Madison (G6)',
      suffix: ' gained 1 blood',
      card: cardsById['201557'],
    });

    // Cards without artwork URL or non-card player names do not produce broken hover targets
    expect(resolveActionLogDetailCardMention('target: Govern the Unaligned', index)).toBeNull();
    expect(resolveActionLogDetailCardMention('target: Bob', index)).toBeNull();
  });

  it('identifies and filters in-game chat entries and formats chat timestamps', () => {
    const bleedEntry: ClientActionLogEntry = {
      id: 'act-1',
      parentId: null,
      sequence: 1,
      round: 1,
      phase: 'MINION',
      actionType: 'ACTION',
      gameActionId: 'standard_bleed',
      label: 'Bleed',
      playerId: 'p1',
      playerName: 'Alice',
      cancelled: false,
    };
    const chatEntry: ClientActionLogEntry = {
      id: 'chat-1',
      parentId: null,
      sequence: 2,
      round: 1,
      phase: 'MINION',
      actionType: 'USE',
      gameActionId: GAME_CHAT_ACTION_ID,
      label: 'Deal? No bleed next turn.',
      playerId: 'p2',
      playerName: 'Bob',
      detail: '1767225600000',
      cancelled: false,
    };

    expect(isChatLogEntry(bleedEntry)).toBe(false);
    expect(isChatLogEntry(chatEntry)).toBe(true);
    expect(filterActionLogEntries([bleedEntry, chatEntry], 'all')).toEqual([bleedEntry, chatEntry]);
    expect(filterActionLogEntries([bleedEntry, chatEntry], 'chat')).toEqual([chatEntry]);

    expect(formatChatLogTimestamp('1767225600000')).toMatch(/^\d{2}:\d{2}$/);
    expect(formatChatLogTimestamp('not-a-timestamp')).toBeNull();
    expect(formatChatLogTimestamp(null)).toBeNull();
    expect(formatChatLogTimestamp('')).toBeNull();
  });
});
