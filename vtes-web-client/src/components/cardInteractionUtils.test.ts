import { describe, expect, it } from 'vitest';

import type { ClientEntity, ClientPlayer, KrcgCard } from '../types/protocol';
import { formatActionChoiceLabel } from './ActionPanel';
import {
  buildNumberRangeValues,
  collectActionWindowMinionActions,
  collectEntityInspectorActions,
  computeActionableHighlights,
  computeTableEntityRoles,
  findPairedActions,
  formatPairedActionOptionLabel,
  formatPlayModeBadge,
  getDirectActivateActions,
  getUncontrolledEntityActions,
  isDoubleTap,
  isEligibleBlocker,
  isUncontrolledTransferPrompt,
  partitionActionOverlayActions,
  shouldReopenUncontrolledMenu,
  splitUncontrolledEntityActions,
  type PendingUncontrolledMenu,
} from './cardInteractionUtils';

const GOVERN_CARD: KrcgCard = {
  id: '100845',
  name: 'Govern the Unaligned',
  types: ['Action'],
  disciplines: ['dom'],
  url: 'https://static.krcg.org/card/governtheunaligned.jpg',
};

const HEART_OF_CITY_CARD: KrcgCard = {
  id: '100904',
  name: 'Heart of the City',
  types: ['Action'],
  disciplines: ['pre'],
  url: 'https://static.krcg.org/card/heartofthecity.jpg',
};

describe('cardInteractionUtils', () => {
  const entitiesById: Record<string, ClientEntity> = {
    vamp1: {
      id: 'vamp1',
      type: 'CARD',
      cardId: '200040',
      region: 'READY',
      controllerId: 'p1',
      usableGameActions: [
        { actionId: 'standard_bleed', subjectId: 'vamp1', providerId: null },
        { actionId: '100845', subjectId: 'vamp1', providerId: 'handGovern' },
        { actionId: '100845_2', subjectId: 'vamp1', providerId: 'handGovern' },
      ],
    },
    vamp2: {
      id: 'vamp2',
      type: 'CARD',
      cardId: '200330',
      region: 'READY',
      controllerId: 'p1',
      usableGameActions: [
        { actionId: '100904', subjectId: 'vamp2', providerId: 'handHotc' },
      ],
    },
    vampIdle: {
      id: 'vampIdle',
      type: 'CARD',
      cardId: '200016',
      region: 'TORPOR',
      controllerId: 'p1',
      usableGameActions: [],
    },
    handGovern: {
      id: 'handGovern',
      type: 'CARD',
      cardId: '100845',
      region: 'HAND',
      controllerId: 'p1',
    },
    handHotc: {
      id: 'handHotc',
      type: 'CARD',
      cardId: '100904',
      region: 'HAND',
      controllerId: 'p1',
    },
    handMaster: {
      id: 'handMaster',
      type: 'CARD',
      cardId: '100104',
      region: 'HAND',
      controllerId: 'p1',
    },
    handUnusable: {
      id: 'handUnusable',
      type: 'CARD',
      cardId: '100999',
      region: 'HAND',
      controllerId: 'p1',
    },
  };

  const viewer: ClientPlayer = {
    id: 'p1',
    attributes: { name: 'Alice' },
    cryptCount: 8,
    libraryCount: 40,
    handCount: 4,
    possibleGameActions: [
      { actionId: '100104', subjectId: 'handMaster', providerId: 'handMaster' },
      { actionId: 'standard_end_phase', subjectId: 'p1', providerId: null },
    ],
  };

  it('highlights all actionable entities and hand/provider cards when nothing is selected', () => {
    const result = computeActionableHighlights(null, entitiesById, viewer);
    expect(Array.from(result.actionableIds).sort()).toEqual([
      'handGovern',
      'handHotc',
      'handMaster',
      'vamp1',
      'vamp2',
    ]);
    expect(result.pairedIds.size).toBe(0);
  });

  it('highlights only minions that can use the selected hand card', () => {
    const governResult = computeActionableHighlights('handGovern', entitiesById, viewer);
    expect(Array.from(governResult.pairedIds)).toEqual(['vamp1']);
    expect(governResult.actionableIds.size).toBe(0);

    const hotcResult = computeActionableHighlights('handHotc', entitiesById, viewer);
    expect(Array.from(hotcResult.pairedIds)).toEqual(['vamp2']);
  });

  it('highlights only hand/provider cards usable by the selected minion', () => {
    const vamp1Result = computeActionableHighlights('vamp1', entitiesById, viewer);
    expect(Array.from(vamp1Result.pairedIds)).toEqual(['handGovern']);

    const vamp2Result = computeActionableHighlights('vamp2', entitiesById, viewer);
    expect(Array.from(vamp2Result.pairedIds)).toEqual(['handHotc']);
  });

  it('finds paired actions in both directions (hand -> minion and minion -> hand)', () => {
    expect(findPairedActions(entitiesById.handGovern, entitiesById.vamp1)).toEqual([
      { actionId: '100845', subjectId: 'vamp1', providerId: 'handGovern' },
      { actionId: '100845_2', subjectId: 'vamp1', providerId: 'handGovern' },
    ]);
    expect(findPairedActions(entitiesById.vamp1, entitiesById.handGovern)).toEqual([
      { actionId: '100845', subjectId: 'vamp1', providerId: 'handGovern' },
      { actionId: '100845_2', subjectId: 'vamp1', providerId: 'handGovern' },
    ]);
    expect(findPairedActions(entitiesById.handHotc, entitiesById.vamp2)).toEqual([
      { actionId: '100904', subjectId: 'vamp2', providerId: 'handHotc' },
    ]);
    expect(findPairedActions(entitiesById.handGovern, entitiesById.vamp2)).toEqual([]);
  });

  it('formats inferior/superior and colon-suffixed menu labels cleanly', () => {
    const twoChoices = [
      { actionId: '100845', subjectId: 'vamp1', providerId: 'handGovern' },
      { actionId: '100845_2', subjectId: 'vamp1', providerId: 'handGovern' },
    ];
    expect(formatPairedActionOptionLabel(twoChoices[0], 0, twoChoices, GOVERN_CARD)).toBe(
      'Inferior [dom]',
    );
    expect(formatPairedActionOptionLabel(twoChoices[1], 1, twoChoices, GOVERN_CARD)).toBe(
      'Superior [DOM]',
    );

    const specialChoice = [{ actionId: '101030:add_blood', subjectId: 'p1', providerId: 'x' }];
    expect(
      formatPairedActionOptionLabel(specialChoice[0], 0, specialChoice, HEART_OF_CITY_CARD),
    ).toBe('add_blood');

    const dustUpChoices = [
      {
        actionId: '100597',
        subjectId: 'vamp1',
        providerId: 'handDustUp',
        label: 'Dust Up [ani]',
        description: 'Hand strike',
      },
      {
        actionId: '100597_2',
        subjectId: 'vamp1',
        providerId: 'handDustUp',
        label: 'Dust Up [cel]',
        description: 'Dodge',
      },
      {
        actionId: '100597_3',
        subjectId: 'vamp1',
        providerId: 'handDustUp',
        label: 'Dust Up [pot]',
        description: 'Hand strike',
      },
    ];
    expect(formatPairedActionOptionLabel(dustUpChoices[0], 0, dustUpChoices, undefined)).toBe(
      'Dust Up [ani] — Hand strike',
    );
    expect(formatPairedActionOptionLabel(dustUpChoices[1], 1, dustUpChoices, undefined)).toBe(
      'Dust Up [cel] — Dodge',
    );
    expect(formatPairedActionOptionLabel(dustUpChoices[2], 2, dustUpChoices, undefined)).toBe(
      'Dust Up [pot] — Hand strike',
    );
  });

  it('returns usable actions only for UNCONTROLLED entities with at least one action', () => {
    const uncontrolledWithActions: ClientEntity = {
      id: 'unc1',
      type: 'CARD',
      cardId: '200040',
      region: 'UNCONTROLLED',
      controllerId: 'p1',
      usableGameActions: [
        { actionId: 'standard_influence_to', subjectId: 'unc1', providerId: null },
        { actionId: 'standard_influence_out', subjectId: 'unc1', providerId: null },
      ],
    };
    const uncontrolledEmpty: ClientEntity = {
      id: 'unc2',
      type: 'CARD',
      cardId: '200041',
      region: 'UNCONTROLLED',
      controllerId: 'p1',
      usableGameActions: [],
    };

    expect(getUncontrolledEntityActions(uncontrolledWithActions)).toHaveLength(2);
    expect(getUncontrolledEntityActions(uncontrolledEmpty)).toEqual([]);
    expect(getUncontrolledEntityActions(entitiesById.vamp1)).toEqual([]);
    expect(getUncontrolledEntityActions(null)).toEqual([]);
    expect(getUncontrolledEntityActions(undefined)).toEqual([]);
  });

  it('decides whether to wait, reopen, or close the uncontrolled context menu after action execution', () => {
    const pending: PendingUncontrolledMenu = {
      entityId: 'unc1',
      x: 120,
      y: 200,
      title: 'Anson',
      dispatchedSequence: 10,
    };

    const withActions: Record<string, ClientEntity> = {
      unc1: {
        id: 'unc1',
        type: 'CARD',
        cardId: '200040',
        region: 'UNCONTROLLED',
        controllerId: 'p1',
        usableGameActions: [
          { actionId: 'standard_influence_to', subjectId: 'unc1', providerId: null },
        ],
      },
    };

    expect(shouldReopenUncontrolledMenu(null, 11, false, withActions)).toBe('CLOSE');
    expect(shouldReopenUncontrolledMenu(pending, 10, false, withActions)).toBe('WAIT');
    expect(shouldReopenUncontrolledMenu(pending, 11, true, withActions)).toBe('WAIT');
    expect(shouldReopenUncontrolledMenu(pending, 11, false, withActions)).toBe('REOPEN');

    const noActionsLeft: Record<string, ClientEntity> = {
      unc1: {
        ...withActions.unc1,
        usableGameActions: [],
      },
    };
    expect(shouldReopenUncontrolledMenu(pending, 11, false, noActionsLeft)).toBe('CLOSE');

    const movedToReady: Record<string, ClientEntity> = {
      unc1: {
        ...withActions.unc1,
        region: 'READY',
      },
    };
    expect(shouldReopenUncontrolledMenu(pending, 11, false, movedToReady)).toBe('CLOSE');
    expect(shouldReopenUncontrolledMenu(pending, 11, false, {})).toBe('CLOSE');
  });

  it('collects inspector actions for hand reactions, hand masters, and minions', () => {
    const spiritsTouchHand: ClientEntity = {
      id: 'handSpiritsTouch',
      type: 'CARD',
      cardId: '101850',
      region: 'HAND',
      controllerId: 'p1',
    };
    const blockingVamp: ClientEntity = {
      id: 'blocker1',
      type: 'CARD',
      cardId: '200040',
      region: 'READY',
      controllerId: 'p1',
      usableGameActions: [
        {
          actionId: '101850',
          subjectId: 'blocker1',
          providerId: 'handSpiritsTouch',
          label: "Spirit's Touch [aus]",
          description: "+1 intercept from Spirit's Touch",
        },
        {
          actionId: '101850_2',
          subjectId: 'blocker1',
          providerId: 'handSpiritsTouch',
          label: "Spirit's Touch [AUS]",
          description: "+1 intercept from Spirit's Touch",
        },
      ],
    };
    const reactionEntities: Record<string, ClientEntity> = {
      ...entitiesById,
      blocker1: blockingVamp,
      handSpiritsTouch: spiritsTouchHand,
    };

    expect(collectEntityInspectorActions(spiritsTouchHand, reactionEntities, viewer)).toEqual(
      blockingVamp.usableGameActions,
    );
    expect(collectEntityInspectorActions(entitiesById.handMaster, reactionEntities, viewer)).toEqual([
      { actionId: '100104', subjectId: 'handMaster', providerId: 'handMaster' },
    ]);
    expect(collectEntityInspectorActions(entitiesById.vamp1, reactionEntities, viewer)).toEqual(
      entitiesById.vamp1.usableGameActions,
    );
    expect(collectEntityInspectorActions(entitiesById.handUnusable, reactionEntities, viewer)).toEqual(
      [],
    );
    expect(collectEntityInspectorActions(null, reactionEntities, viewer)).toEqual([]);
  });

  it('collects action window minion actions for viewer and orders preferred minion first', () => {
    const windowEntities: Record<string, ClientEntity> = {
      otherMinion: {
        id: 'otherMinion',
        type: 'CARD',
        cardId: '200330',
        region: 'READY',
        controllerId: 'p1',
        usableGameActions: [
          {
            actionId: '102124',
            subjectId: 'otherMinion',
            providerId: 'handWake',
            label: "Wake with Evening's Freshness",
          },
        ],
      },
      blocker1: {
        id: 'blocker1',
        type: 'CARD',
        cardId: '200040',
        region: 'READY',
        controllerId: 'p1',
        usableGameActions: [
          {
            actionId: '101850',
            subjectId: 'blocker1',
            providerId: 'handSpiritsTouch',
            label: "Spirit's Touch [aus]",
          },
          {
            actionId: '101850_2',
            subjectId: 'blocker1',
            providerId: 'handSpiritsTouch',
            label: "Spirit's Touch [AUS]",
          },
        ],
      },
      uncontrolled: {
        id: 'uncontrolled',
        type: 'CARD',
        cardId: '200041',
        region: 'UNCONTROLLED',
        controllerId: 'p1',
        usableGameActions: [
          { actionId: 'standard_influence_to', subjectId: 'uncontrolled', providerId: null },
        ],
      },
      opponentMinion: {
        id: 'opponentMinion',
        type: 'CARD',
        cardId: '200042',
        region: 'READY',
        controllerId: 'p2',
        usableGameActions: [
          { actionId: '101850', subjectId: 'opponentMinion', providerId: 'oppHand' },
        ],
      },
    };

    const actions = collectActionWindowMinionActions(windowEntities, 'p1', 'blocker1');
    expect(actions.map((c) => c.actionId)).toEqual(['101850', '101850_2', '102124']);
    expect(collectActionWindowMinionActions(windowEntities, null, 'blocker1')).toEqual([]);
  });

  it('formats action choice labels using server display label and description when provided', () => {
    const cardsById: Record<string, KrcgCard> = {
      '101850': {
        id: '101850',
        name: "Spirit's Touch",
        types: ['Reaction'],
        disciplines: ['aus'],
        url: 'https://static.krcg.org/card/spiritstouch.jpg',
      },
    };

    expect(
      formatActionChoiceLabel(
        {
          actionId: '101850',
          subjectId: 'blocker1',
          providerId: 'handSpiritsTouch',
          label: "Spirit's Touch [aus]",
          description: "+1 intercept from Spirit's Touch",
        },
        'MINION',
        entitiesById,
        cardsById,
      ),
    ).toBe("Spirit's Touch [aus] — +1 intercept from Spirit's Touch");

    expect(
      formatActionChoiceLabel(
        {
          actionId: '101850_2',
          subjectId: 'blocker1',
          providerId: 'handSpiritsTouch',
          label: "Spirit's Touch [AUS]",
          description: "+1 intercept from Spirit's Touch",
        },
        'MINION',
        entitiesById,
        cardsById,
      ),
    ).toBe("Spirit's Touch [AUS] — +1 intercept from Spirit's Touch");

    expect(
      formatActionChoiceLabel(
        { actionId: 'standard_bleed', subjectId: 'vamp1', providerId: null },
        'MINION',
        entitiesById,
        cardsById,
      ),
    ).toBe('Bleed');

    expect(
      formatActionChoiceLabel(
        { actionId: '101850', subjectId: 'blocker1', providerId: 'handSpiritsTouch' },
        'MINION',
        entitiesById,
        cardsById,
      ),
    ).toBe("Spirit's Touch");
  });

  it('highlights eligible blockers when nothing is selected', () => {
    const result = computeActionableHighlights(null, entitiesById, viewer, ['vampIdle', 'missing']);
    expect(result.actionableIds.has('vampIdle')).toBe(true);
    expect(result.actionableIds.has('missing')).toBe(false);
  });

  it('splits uncontrolled actions into transferTo, transferFrom, influenceOut, and otherActions', () => {
    const unc: ClientEntity = {
      id: 'unc1',
      type: 'CARD',
      cardId: '200040',
      region: 'UNCONTROLLED',
      controllerId: 'p1',
      usableGameActions: [
        { actionId: 'standard_influence_to', subjectId: 'unc1', providerId: null },
        { actionId: 'standard_influence_from', subjectId: 'unc1', providerId: null },
        { actionId: 'standard_influence_out', subjectId: 'unc1', providerId: null },
        { actionId: '101999:special', subjectId: 'unc1', providerId: 'unc1' },
      ],
    };

    const grouped = splitUncontrolledEntityActions(unc);
    expect(grouped.transferTo?.actionId).toBe('standard_influence_to');
    expect(grouped.transferFrom?.actionId).toBe('standard_influence_from');
    expect(grouped.influenceOut?.actionId).toBe('standard_influence_out');
    expect(grouped.otherActions.map((c) => c.actionId)).toEqual(['101999:special']);
    expect(splitUncontrolledEntityActions(entitiesById.vamp1)).toEqual({
      transferTo: null,
      transferFrom: null,
      influenceOut: null,
      otherActions: [],
    });
  });

  it('detects uncontrolled transfer prompts and expands numeric ranges safely', () => {
    expect(
      isUncontrolledTransferPrompt({
        gameActionId: 'ga1',
        gameActionDefinitionId: 'standard_influence_to',
        argumentName: 'amount',
        remainingArgumentNames: [],
        spec: { kind: 'NUMBER_RANGE', min: 1, max: 4, step: 1, unit: 'transfers' },
      }),
    ).toBe(true);
    expect(
      isUncontrolledTransferPrompt({
        gameActionId: 'ga2',
        gameActionDefinitionId: 'standard_influence_from',
        argumentName: 'amount',
        remainingArgumentNames: [],
        spec: { kind: 'NUMBER_RANGE', min: 1, max: 2, step: 1, unit: 'blood' },
      }),
    ).toBe(true);
    expect(
      isUncontrolledTransferPrompt({
        gameActionId: 'ga3',
        gameActionDefinitionId: '100845',
        argumentName: 'amount',
        remainingArgumentNames: [],
        spec: { kind: 'NUMBER_RANGE', min: 1, max: 3, step: 1 },
      }),
    ).toBe(false);
    expect(
      buildNumberRangeValues({ kind: 'NUMBER_RANGE', min: 1, max: 4, step: 1 }),
    ).toEqual([1, 2, 3, 4]);
    expect(
      buildNumberRangeValues({ kind: 'NUMBER_RANGE', min: 2, max: 6, step: 2 }),
    ).toEqual([2, 4, 6]);
    expect(
      buildNumberRangeValues({ kind: 'NUMBER_RANGE', min: 1, max: 100, step: 1 }, 5),
    ).toEqual([1, 2, 3, 4, 5]);
  });

  it('detects eligible blockers and double-tap timing', () => {
    const prompt = {
      actionId: 'act1',
      state: 'SELECT_BLOCKERS',
      canPassImpulse: false,
      canDeclineBlocks: true,
      canCeaseBlock: false,
      canDeclareBlocked: false,
      eligibleBlockerIds: ['vamp1'],
    };
    expect(isEligibleBlocker(prompt, 'vamp1')).toBe(true);
    expect(isEligibleBlocker(prompt, 'vamp2')).toBe(false);
    expect(isEligibleBlocker(null, 'vamp1')).toBe(false);

    expect(isDoubleTap({ targetId: 'vamp1', timestamp: 1000 }, 'vamp1', 1200, 280)).toBe(true);
    expect(isDoubleTap({ targetId: 'vamp1', timestamp: 1000 }, 'vamp1', 1350, 280)).toBe(false);
    expect(isDoubleTap({ targetId: 'vamp1', timestamp: 1000 }, 'vamp2', 1100, 280)).toBe(false);
    expect(isDoubleTap(null, 'vamp1', 1100, 280)).toBe(false);
  });

  it('resolves direct double-click activation actions for in-play locations and hand cards only', () => {
    const warsawStation: ClientEntity = {
      id: 'warsaw1',
      type: 'CARD',
      cardId: '102149',
      region: 'IN_PLAY',
      controllerId: 'p1',
    };
    const labyrinth: ClientEntity = {
      id: 'labyrinth1',
      type: 'CARD',
      cardId: '101070',
      region: 'IN_PLAY',
      controllerId: 'p1',
    };
    const actingNos: ClientEntity = {
      id: 'nos1',
      type: 'CARD',
      cardId: '201529',
      region: 'READY',
      controllerId: 'p1',
      usableGameActions: [
        {
          actionId: '101070:use',
          subjectId: 'nos1',
          providerId: 'labyrinth1',
          label: 'The Labyrinth: +1 Stealth',
        },
      ],
    };
    const localEntities: Record<string, ClientEntity> = {
      ...entitiesById,
      warsaw1: warsawStation,
      labyrinth1: labyrinth,
      nos1: actingNos,
    };
    const localViewer: ClientPlayer = {
      ...viewer,
      possibleGameActions: [
        ...(viewer.possibleGameActions ?? []),
        {
          actionId: '102149:unlock_nosferatu',
          subjectId: 'p1',
          providerId: 'warsaw1',
          label: 'Warsaw Station: Unlock Acting Nosferatu',
        },
      ],
    };

    // Player-level in-play location (Warsaw Station)
    expect(getDirectActivateActions(warsawStation, localEntities, localViewer)).toEqual([
      {
        actionId: '102149:unlock_nosferatu',
        subjectId: 'p1',
        providerId: 'warsaw1',
        label: 'Warsaw Station: Unlock Acting Nosferatu',
      },
    ]);
    // Minion-provided in-play location (The Labyrinth)
    expect(getDirectActivateActions(labyrinth, localEntities, localViewer)).toEqual([
      {
        actionId: '101070:use',
        subjectId: 'nos1',
        providerId: 'labyrinth1',
        label: 'The Labyrinth: +1 Stealth',
      },
    ]);
    // Hand Master card
    expect(getDirectActivateActions(localEntities.handMaster, localEntities, localViewer)).toEqual([
      { actionId: '100104', subjectId: 'handMaster', providerId: 'handMaster' },
    ]);
    // Minions are excluded from direct double-click activation
    expect(getDirectActivateActions(actingNos, localEntities, localViewer)).toEqual([]);
    expect(getDirectActivateActions(localEntities.vamp1, localEntities, localViewer)).toEqual([]);
  });

  it('partitions usable action-window modifiers, reactions, and player abilities for the action overlay', () => {
    const activeAction = {
      id: 'act1',
      actionDefinitionId: 'standard_bleed',
      actionKind: 'BLEED',
      state: 'BLOCK_ATTEMPT',
      actingMinionId: 'actor1',
      actingPlayerId: 'p1',
      blockingMinionId: 'blocker1',
      currentBlockingPlayerId: 'p2',
      directed: true,
      blockAttempt: 1,
      blockingOrder: ['p2'],
      declinedBlockPlayerIds: [],
      attemptedBlockerIds: [],
      consecutivePasses: 0,
      stealth: 1,
      intercept: 0,
      bleedAmount: 1,
      huntAmount: 0,
      effects: [],
    };
    const prompt = {
      actionId: 'act1',
      state: 'BLOCK_ATTEMPT',
      canPassImpulse: true,
      canDeclineBlocks: false,
      canCeaseBlock: true,
      canDeclareBlocked: false,
      eligibleBlockerIds: [],
    };
    const tableEntities: Record<string, ClientEntity> = {
      actor1: {
        id: 'actor1',
        type: 'CARD',
        cardId: '200040',
        region: 'READY',
        controllerId: 'p1',
        usableGameActions: [
          { actionId: '101119', subjectId: 'actor1', providerId: 'handLost', label: 'Lost in Crowds [obf]' },
        ],
      },
      blocker1: {
        id: 'blocker1',
        type: 'CARD',
        cardId: '200330',
        region: 'READY',
        controllerId: 'p2',
        usableGameActions: [
          { actionId: '101850', subjectId: 'blocker1', providerId: 'handSpirits', label: "Spirit's Touch [aus]" },
        ],
      },
      otherDefender: {
        id: 'otherDefender',
        type: 'CARD',
        cardId: '200016',
        region: 'READY',
        controllerId: 'p2',
        usableGameActions: [
          { actionId: '102124', subjectId: 'otherDefender', providerId: 'handWake', label: "Wake with Evening's Freshness" },
        ],
      },
    };
    const actingViewer: ClientPlayer = {
      id: 'p1',
      attributes: { name: 'Alice' },
      cryptCount: 4,
      libraryCount: 30,
      handCount: 7,
      possibleGameActions: [
        { actionId: 'standard_end_phase', subjectId: 'p1', providerId: null },
        { actionId: '102201:fail_action', subjectId: 'p1', providerId: 'shrine1', label: 'Yoruba Shrine' },
      ],
    };
    const blockingViewer: ClientPlayer = {
      id: 'p2',
      attributes: { name: 'Bob' },
      cryptCount: 4,
      libraryCount: 30,
      handCount: 7,
      possibleGameActions: [
        { actionId: '102201:fail_action', subjectId: 'p2', providerId: 'shrine2', label: 'Yoruba Shrine' },
      ],
    };

    const actingPartition = partitionActionOverlayActions(activeAction, prompt, actingViewer, tableEntities);
    expect(actingPartition.actingActions.map((c) => c.actionId)).toEqual(['101119', '102201:fail_action']);
    expect(actingPartition.blockingActions).toEqual([]);

    const blockingPartition = partitionActionOverlayActions(activeAction, prompt, blockingViewer, tableEntities);
    expect(blockingPartition.actingActions).toEqual([]);
    expect(blockingPartition.blockingActions.map((c) => c.actionId)).toEqual([
      '101850',
      '102124',
      '102201:fail_action',
    ]);

    expect(partitionActionOverlayActions(activeAction, null, blockingViewer, tableEntities)).toEqual({
      actingActions: [],
      blockingActions: [],
    });
  });

  it('formats play mode badges for inferior/superior cards with and without disciplines', () => {
    expect(formatPlayModeBadge('inferior', ['dom'])).toEqual({
      label: '[dom] inf',
      level: 'inferior',
    });
    expect(formatPlayModeBadge('superior', ['DOM'])).toEqual({
      label: '[DOM] sup',
      level: 'superior',
    });
    expect(formatPlayModeBadge('superior', ['DOM', 'FOR'])).toEqual({
      label: '[DOM][FOR] sup',
      level: 'superior',
    });
    expect(formatPlayModeBadge('inferior')).toEqual({
      label: 'inf',
      level: 'inferior',
    });
    expect(formatPlayModeBadge('SUPERIOR')).toEqual({
      label: 'sup',
      level: 'superior',
    });
    expect(formatPlayModeBadge(null, ['obf'])).toEqual({
      label: '[obf] inf',
      level: 'inferior',
    });
    expect(formatPlayModeBadge(null, ['OBF'])).toEqual({
      label: '[OBF] sup',
      level: 'superior',
    });
    expect(formatPlayModeBadge(null, [])).toBeNull();
    expect(formatPlayModeBadge(undefined, undefined)).toBeNull();
  });

  it('computes active table entity role highlights for combat, action, and pending game action', () => {
    expect(computeTableEntityRoles(null, null, null)).toEqual({});

    expect(
      computeTableEntityRoles(
        {
          id: 'act1',
          actionDefinitionId: '100845',
          actionKind: 'BLEED',
          state: 'BLOCK_ATTEMPT',
          actingMinionId: 'm1',
          actingPlayerId: 'p1',
          directed: true,
          blockingMinionId: 'm2',
          targetMinionId: 'm3',
          blockAttempt: 1,
          blockingOrder: [],
          declinedBlockPlayerIds: [],
          attemptedBlockerIds: [],
          consecutivePasses: 0,
          stealth: 1,
          intercept: 1,
          bleedAmount: 2,
          huntAmount: 0,
          effects: [],
        },
        null,
        null,
      ),
    ).toEqual({
      m1: 'ACTING',
      m2: 'BLOCKING',
      m3: 'TARGET',
    });

    expect(
      computeTableEntityRoles(
        null,
        {
          id: 'c1',
          actingMinionId: 'm1',
          defendingMinionId: 'm2',
          actingPlayerId: 'p1',
          defendingPlayerId: 'p2',
          round: 1,
          step: 'CHOOSE_STRIKES',
          range: 'CLOSE',
          strikePass: 0,
          consecutivePasses: 0,
          pressContinues: false,
          combatEndedByStrike: false,
          continueActionAfterCombat: false,
          actingStrength: 1,
          defendingStrength: 1,
          actingAdditionalStrikes: 0,
          defendingAdditionalStrikes: 0,
          actingDodged: false,
          defendingDodged: false,
        },
        null,
      ),
    ).toEqual({
      m1: 'ACTING',
      m2: 'BLOCKING',
    });

    expect(
      computeTableEntityRoles(null, null, {
        id: 'ga1',
        gameActionId: '100845',
        actionType: 'ACTION',
        state: 'CANCEL_WINDOW',
        controllerId: 'p1',
        subjectId: 'm1',
        arguments: { targetCard: 'u1' },
      }),
    ).toEqual({
      m1: 'ACTING',
      u1: 'TARGET',
    });
  });
});
