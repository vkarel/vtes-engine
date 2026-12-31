import { describe, expect, it } from 'vitest';

import type { ClientEntity, ClientPlayer, KrcgCard } from '../types/protocol';
import {
  buildActionMenuChoiceDisplay,
  buildNumberRangeValues,
  collectActionWindowMinionActions,
  collectEntityInspectorActions,
  computeActionableHighlights,
  computeTableEntityRoles,
  DISCARD_CARD_ACTION_ID,
  extractCardModeSummary,
  findPairedActions,
  formatActionChoiceLabel,
  formatPairedActionOptionLabel,
  formatPlayModeBadge,
  getActionableInfluencePhaseEntities,
  getActionableMinionPhaseEntities,
  getDirectActivateActions,
  getDiscardPhaseHandActions,
  getEndPhaseButtonClass,
  getHandCardContextActions,
  getPermanentInPlayActions,
  getUncontrolledEntityActions,
  isDoubleTap,
  isEligibleBlocker,
  isPermanentInPlay,
  isUncontrolledTransferPrompt,
  packDuplicateHandCardActions,
  partitionActionOverlayActions,
  resolveTargetMenuVerb,
  shouldAutoSubmitDiscardCardTarget,
  shouldReopenUncontrolledMenu,
  splitUncontrolledEntityActions,
  STANDARD_ACTION_IDS,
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

    expect(STANDARD_ACTION_IDS.has('standard_go_anarch')).toBe(true);
    expect(
      formatActionChoiceLabel(
        { actionId: 'standard_go_anarch', subjectId: 'vamp1', providerId: null },
        'MINION',
        entitiesById,
        cardsById,
      ),
    ).toBe('Go Anarch');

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
      actingAllyVamp: {
        id: 'actingAllyVamp',
        type: 'CARD',
        cardId: '200017',
        region: 'READY',
        controllerId: 'p1',
        usableGameActions: [
          { actionId: '100362_2', subjectId: 'actingAllyVamp', providerId: 'handCloak', label: 'Cloak the Gathering [OBF]' },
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
    expect(actingPartition.actingActions.map((c) => c.actionId)).toEqual(['101119', '100362_2', '102201:fail_action']);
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

  it('identifies permanents in play and groups their menu actions (permanent/innate before hand)', () => {
    const vamp: ClientEntity = {
      id: 'vamp1',
      type: 'MINION',
      cardId: '200017',
      region: 'READY',
      controllerId: 'p1',
      usableGameActions: [
        { actionId: 'standard_bleed', subjectId: 'vamp1', providerId: null },
        { actionId: '100845', subjectId: 'vamp1', providerId: 'handGovern' },
        { actionId: '100001:use', subjectId: 'vamp1', providerId: 'equip1' },
      ],
    };
    const equip: ClientEntity = {
      id: 'equip1',
      type: 'CARD',
      cardId: '100001',
      region: 'IN_PLAY',
      controllerId: 'p1',
      attributes: { attachedTo: 'vamp1' },
    };
    const loc: ClientEntity = {
      id: 'loc1',
      type: 'CARD',
      cardId: '100588',
      region: 'IN_PLAY',
      controllerId: 'p1',
    };
    const handGovern: ClientEntity = {
      id: 'handGovern',
      type: 'CARD',
      cardId: '100845',
      region: 'HAND',
      controllerId: 'p1',
    };
    const uncontrolled: ClientEntity = {
      id: 'unc1',
      type: 'MINION',
      cardId: '200040',
      region: 'UNCONTROLLED',
      controllerId: 'p1',
      usableGameActions: [{ actionId: 'standard_influence_to', subjectId: 'unc1', providerId: null }],
    };
    const tableEntities: Record<string, ClientEntity> = {
      vamp1: vamp,
      equip1: equip,
      loc1: loc,
      handGovern,
      unc1: uncontrolled,
    };
    const viewer: ClientPlayer = {
      id: 'p1',
      attributes: { name: 'Alice' },
      cryptCount: 4,
      libraryCount: 30,
      handCount: 7,
      possibleGameActions: [
        { actionId: '100588:use', subjectId: 'p1', providerId: 'loc1', label: 'Dreams of the Sphinx' },
      ],
    };

    expect(isPermanentInPlay(vamp)).toBe(true);
    expect(isPermanentInPlay(equip)).toBe(true);
    expect(isPermanentInPlay(loc)).toBe(true);
    expect(isPermanentInPlay(handGovern)).toBe(false);
    expect(isPermanentInPlay(uncontrolled)).toBe(false);

    const vampMenu = getPermanentInPlayActions(vamp, tableEntities, viewer);
    expect(vampMenu.permanentActions.map((c) => c.actionId)).toEqual([
      'standard_bleed',
      '100001:use',
    ]);
    expect(vampMenu.handActions.map((c) => c.actionId)).toEqual(['100845']);

    const locMenu = getPermanentInPlayActions(loc, tableEntities, viewer);
    expect(locMenu.permanentActions.map((c) => c.actionId)).toEqual(['100588:use']);
    expect(locMenu.handActions).toEqual([]);

    const equipMenu = getPermanentInPlayActions(equip, tableEntities, viewer);
    expect(equipMenu.permanentActions.map((c) => c.actionId)).toEqual(['100001:use']);
    expect(equipMenu.handActions).toEqual([]);

    expect(getPermanentInPlayActions(handGovern, tableEntities, viewer)).toEqual({
      permanentActions: [],
      handActions: [],
    });
    expect(getPermanentInPlayActions(uncontrolled, tableEntities, viewer)).toEqual({
      permanentActions: [],
      handActions: [],
    });
  });

  it('builds discard-phase local hand context menu actions and auto-submit matching', () => {
    const normalCard: ClientEntity = {
      id: 'hand-1',
      type: 'CARD',
      cardId: '100845',
      region: 'HAND',
      controllerId: 'p1',
    };
    const eventCard: ClientEntity = {
      id: 'hand-event',
      type: 'CARD',
      cardId: '100011',
      region: 'HAND',
      controllerId: 'p1',
    };
    const inPlayCard: ClientEntity = {
      id: 'loc-1',
      type: 'CARD',
      cardId: '100588',
      region: 'IN_PLAY',
      controllerId: 'p1',
    };
    const tableEntities: Record<string, ClientEntity> = {
      'hand-1': normalCard,
      'hand-event': eventCard,
      'loc-1': inPlayCard,
    };
    const viewer: ClientPlayer = {
      id: 'p1',
      attributes: { name: 'Alice' },
      cryptCount: 4,
      libraryCount: 30,
      handCount: 2,
      possibleGameActions: [
        { actionId: DISCARD_CARD_ACTION_ID, subjectId: 'p1', providerId: null },
        {
          actionId: '100011',
          subjectId: 'p1',
          providerId: 'hand-event',
          label: "Absimiliard's Army",
        },
      ],
    };

    // Normal card in DISCARD phase offers only standard_discard_card
    const normalMenu = getDiscardPhaseHandActions(normalCard, 'DISCARD', tableEntities, viewer);
    expect(normalMenu.discardAction?.actionId).toBe(DISCARD_CARD_ACTION_ID);
    expect(normalMenu.playActions).toEqual([]);

    // Event card in DISCARD phase offers both standard_discard_card and play action
    const eventMenu = getDiscardPhaseHandActions(eventCard, 'DISCARD', tableEntities, viewer);
    expect(eventMenu.discardAction?.actionId).toBe(DISCARD_CARD_ACTION_ID);
    expect(eventMenu.playActions.map((c) => c.actionId)).toEqual(['100011']);

    // Outside DISCARD phase or for non-hand cards, returns empty
    expect(getDiscardPhaseHandActions(normalCard, 'MINION', tableEntities, viewer)).toEqual({
      discardAction: null,
      playActions: [],
    });
    expect(getDiscardPhaseHandActions(inPlayCard, 'DISCARD', tableEntities, viewer)).toEqual({
      discardAction: null,
      playActions: [],
    });

    // Highlights viewer's hand cards as actionable when standard_discard_card is available
    const highlights = computeActionableHighlights(null, tableEntities, viewer);
    expect(highlights.actionableIds.has('hand-1')).toBe(true);
    expect(highlights.actionableIds.has('hand-event')).toBe(true);

    // Auto-submit matcher fires only for standard_discard_card targetCard prompt containing the card
    const discardPrompt = {
      gameActionId: 'ga-discard',
      gameActionDefinitionId: DISCARD_CARD_ACTION_ID,
      argumentName: 'targetCard',
      remainingArgumentNames: ['targetCard'],
      spec: {
        kind: 'ENTITY_CHOICE' as const,
        entityTypes: ['CARD' as const],
        candidateIds: ['hand-1', 'hand-event'],
        minSelections: 1,
        maxSelections: 1,
      },
    };
    expect(shouldAutoSubmitDiscardCardTarget(discardPrompt, 'hand-1')).toBe(true);
    expect(shouldAutoSubmitDiscardCardTarget(discardPrompt, 'other-card')).toBe(false);
    expect(shouldAutoSubmitDiscardCardTarget(discardPrompt, null)).toBe(false);
    expect(
      shouldAutoSubmitDiscardCardTarget(
        { ...discardPrompt, gameActionDefinitionId: '100011' },
        'hand-1',
      ),
    ).toBe(false);
  });

  it('builds structured context-menu displays with discipline icons and exact effect summaries', () => {
    const tierCard: KrcgCard = {
      id: '101984',
      name: 'Tier of Souls',
      types: ['Action'],
      disciplines: ['ani'],
      url: 'https://static.krcg.org/card/tierofsouls.jpg',
      cardText:
        '[ani] (D) Choose a minion controlled by your prey. That minion burns 1 blood or life.\n[ANI] As above, and put this card on the acting vampire for +1 bleed.',
    };
    const spiritCard: KrcgCard = {
      id: '101850',
      name: "Spirit's Touch",
      types: ['Reaction'],
      disciplines: ['aus'],
      url: 'https://static.krcg.org/card/spiritstouch.jpg',
      cardText:
        '[aus] +1 intercept.\n[AUS] +1 intercept, and this reacting vampire gets an optional maneuver in the resulting combat if they block.',
    };
    const conditioningCard: KrcgCard = {
      id: '100405',
      name: 'Conditioning',
      types: ['Action Modifier'],
      disciplines: ['dom'],
      url: 'https://static.krcg.org/card/conditioning.jpg',
      cardText: '[dom] +2 bleed.\n[DOM] +3 bleed.',
    };
    const carfaxCard: KrcgCard = {
      id: '100297',
      name: 'Carfax Abbey',
      types: ['Master'],
      url: 'https://static.krcg.org/card/carfaxabbey.jpg',
      cardText:
        'Unique location. Hunting ground.\nDuring your unlock phase, one of your ready Anarchs gains 1 blood from the blood bank.',
    };

    const cardsById: Record<string, KrcgCard> = {
      '101984': tierCard,
      '101850': spiritCard,
      '100405': conditioningCard,
      '100297': carfaxCard,
    };
    const entitiesById: Record<string, ClientEntity> = {
      tierHand: { id: 'tierHand', type: 'CARD', cardId: '101984', region: 'HAND', controllerId: 'p1' },
      spiritHand: { id: 'spiritHand', type: 'CARD', cardId: '101850', region: 'HAND', controllerId: 'p1' },
      condHand: { id: 'condHand', type: 'CARD', cardId: '100405', region: 'HAND', controllerId: 'p1' },
      carfaxLoc: { id: 'carfaxLoc', type: 'CARD', cardId: '100297', region: 'IN_PLAY', controllerId: 'p1' },
    };

    // Action card with generic engine description falls back to exact KRCG mode paragraph & strips [ani]
    const tierInf = buildActionMenuChoiceDisplay(
      {
        actionId: '101984',
        subjectId: 'v1',
        providerId: 'tierHand',
        label: 'Tier of Souls [ani]',
        description: 'Directed action',
        disciplines: ['ani'],
        effectLevel: 'inferior',
      },
      { entitiesById, cardsById, hideSubjectId: 'v1', viewerPlayerId: 'p1' },
    );
    expect(tierInf.title).toBe('Tier of Souls');
    expect(tierInf.disciplines).toEqual(['ani']);
    expect(tierInf.effectLevel).toBe('inferior');
    expect(tierInf.summary).toContain('Choose a minion controlled by your prey');

    const tierSup = buildActionMenuChoiceDisplay(
      {
        actionId: '101984_2',
        subjectId: 'v1',
        providerId: 'tierHand',
        label: 'Tier of Souls [ANI]',
        description: "(D) Prey's minion burns 1 blood or life; gain 1 blood; attach for +1 bleed",
        disciplines: ['ANI'],
        effectLevel: 'superior',
      },
      { entitiesById, cardsById, hideSubjectId: 'v1', viewerPlayerId: 'p1' },
    );
    expect(tierSup.title).toBe('Tier of Souls');
    expect(tierSup.disciplines).toEqual(['ANI']);
    expect(tierSup.summary).toBe(
      "(D) Prey's minion burns 1 blood or life; gain 1 blood; attach for +1 bleed",
    );

    // Reaction card (Spirit's Touch): keeps discipline icons and exact effect summary
    const spiritSup = buildActionMenuChoiceDisplay(
      {
        actionId: '101850_2',
        subjectId: 'v1',
        providerId: 'spiritHand',
        label: "Spirit's Touch [AUS]",
        description: '+1 intercept; optional maneuver in resulting combat if blocked',
        disciplines: ['AUS'],
        effectLevel: 'superior',
      },
      { entitiesById, cardsById, hideSubjectId: 'v1', viewerPlayerId: 'p1' },
    );
    expect(spiritSup.title).toBe("Spirit's Touch");
    expect(spiritSup.disciplines).toEqual(['AUS']);
    expect(spiritSup.summary).toBe('+1 intercept; optional maneuver in resulting combat if blocked');

    // Action Modifier card (Conditioning): extracts [DOM] summary when engine description is generic
    const condSup = buildActionMenuChoiceDisplay(
      {
        actionId: '100405_2',
        subjectId: 'v1',
        providerId: 'condHand',
        label: 'Conditioning [DOM]',
        description: 'Action modifier',
        disciplines: ['DOM'],
        effectLevel: 'superior',
      },
      { entitiesById, cardsById, hideSubjectId: 'v1', viewerPlayerId: 'p1' },
    );
    expect(condSup.title).toBe('Conditioning');
    expect(condSup.disciplines).toEqual(['DOM']);
    expect(condSup.summary).toBe('+3 bleed.');

    // Card in play (Carfax Abbey): displays dynamic Baron vs non-Baron summary from engine
    const carfaxNoBaron = buildActionMenuChoiceDisplay(
      {
        actionId: '100297',
        subjectId: 'p1',
        providerId: 'carfaxLoc',
        label: 'Carfax Abbey',
        description: 'Anarch gains 1 blood',
      },
      { entitiesById, cardsById, hideSubjectId: 'carfaxLoc', viewerPlayerId: 'p1' },
    );
    expect(carfaxNoBaron.title).toBe('Carfax Abbey');
    expect(carfaxNoBaron.summary).toBe('Anarch gains 1 blood');

    const carfaxBaron = buildActionMenuChoiceDisplay(
      {
        actionId: '100297',
        subjectId: 'p1',
        providerId: 'carfaxLoc',
        label: 'Carfax Abbey',
        description: '(Baron) Two Anarchs gain 1 blood each',
      },
      { entitiesById, cardsById, hideSubjectId: 'carfaxLoc', viewerPlayerId: 'p1' },
    );
    expect(carfaxBaron.summary).toBe('(Baron) Two Anarchs gain 1 blood each');

    // Direct KRCG mode summary extraction for disciplineless location skips trait-only header line
    expect(extractCardModeSummary(carfaxCard.cardText, null, null)).toBe(
      'During your unlock phase, one of your ready Anarchs gains 1 blood from the blood bank.',
    );
  });

  it('collects hand-card Play options across Master, Minion, Combat, Cancel, and Discard states', () => {
    const masterHand: ClientEntity = {
      id: 'hMaster',
      type: 'CARD',
      cardId: '100215',
      region: 'HAND',
      controllerId: 'p1',
    };
    const combatHand: ClientEntity = {
      id: 'hCombat',
      type: 'CARD',
      cardId: '100597',
      region: 'HAND',
      controllerId: 'p1',
    };
    const unplayableHand: ClientEntity = {
      id: 'hUnplayable',
      type: 'CARD',
      cardId: '100001',
      region: 'HAND',
      controllerId: 'p1',
    };
    const opponentHand: ClientEntity = {
      id: 'hOpp',
      type: 'CARD',
      cardId: '100215',
      region: 'HAND',
      controllerId: 'p2',
    };
    const torque: ClientEntity = {
      id: 'torque',
      type: 'CARD',
      cardId: '201820',
      region: 'READY',
      controllerId: 'p1',
      usableGameActions: [
        {
          actionId: '100597_2',
          subjectId: 'torque',
          providerId: 'hCombat',
          label: 'Dust Up [cel]',
          description: 'Dodge, +1 limited additional strike',
          disciplines: ['cel'],
          effectLevel: 'inferior',
        },
        {
          actionId: '100597_3',
          subjectId: 'torque',
          providerId: 'hCombat',
          label: 'Dust Up [pot]',
          description: 'Hand strike (+2)',
          disciplines: ['pot'],
          effectLevel: 'inferior',
        },
      ],
    };

    const allEntities: Record<string, ClientEntity> = {
      hMaster: masterHand,
      hCombat: combatHand,
      hUnplayable: unplayableHand,
      hOpp: opponentHand,
      torque,
    };
    const masterViewer: ClientPlayer = {
      id: 'p1',
      attributes: {},
      cryptCount: 0,
      libraryCount: 0,
      handCount: 3,
      possibleGameActions: [
        {
          actionId: '100215',
          subjectId: 'hMaster',
          providerId: 'hMaster',
          label: 'Blood Doll',
        },
      ],
    };

    // Master phase: playable Master card has 1 Play option and no discard option
    const masterCtx = getHandCardContextActions(masterHand, 'MASTER', allEntities, masterViewer);
    expect(masterCtx.discardAction).toBeNull();
    expect(masterCtx.playActions.map((c) => c.actionId)).toEqual(['100215']);

    // Combat / Minion state: playable Dust Up has both [cel] and [pot] Play options for Torque
    const combatCtx = getHandCardContextActions(combatHand, 'MINION', allEntities, masterViewer);
    expect(combatCtx.discardAction).toBeNull();
    expect(combatCtx.playActions.map((c) => c.actionId)).toEqual(['100597_2', '100597_3']);

    // Unplayable card in non-Discard phase returns empty menu
    expect(getHandCardContextActions(unplayableHand, 'MINION', allEntities, masterViewer)).toEqual({
      discardAction: null,
      playActions: [],
    });

    // Opponent's hand card never exposes Play/Discard options
    expect(getHandCardContextActions(opponentHand, 'MASTER', allEntities, masterViewer)).toEqual({
      discardAction: null,
      playActions: [],
    });

    // Discard phase: returns both playable action(s) and discard action when available
    const discardViewer: ClientPlayer = {
      id: 'p1',
      attributes: {},
      cryptCount: 0,
      libraryCount: 0,
      handCount: 3,
      possibleGameActions: [
        { actionId: DISCARD_CARD_ACTION_ID, subjectId: 'p1', providerId: null },
        { actionId: '100215', subjectId: 'hMaster', providerId: 'hMaster', label: 'Blood Doll' },
      ],
    };
    const discardCtx = getHandCardContextActions(masterHand, 'DISCARD', allEntities, discardViewer);
    expect(discardCtx.discardAction?.actionId).toBe(DISCARD_CARD_ACTION_ID);
    expect(discardCtx.playActions.map((c) => c.actionId)).toEqual(['100215']);
  });

  it('frames playFromHand action menu items with Play verb, discipline icons, minion prefix, and summary', () => {
    const cardsById: Record<string, KrcgCard> = {
      '100215': {
        id: '100215',
        name: 'Blood Doll',
        types: ['Master'],
        cardText: 'Master.\nPut this card on a vampire you control.',
        url: 'https://static.krcg.org/card/blooddoll.jpg',
      },
      '100597': {
        id: '100597',
        name: 'Dust Up',
        types: ['Combat'],
        disciplines: ['ani', 'cel', 'pot'],
        url: 'https://static.krcg.org/card/dustup.jpg',
      },
      '201820': {
        id: '201820',
        name: 'Torque',
        types: ['Vampire'],
        url: 'https://static.krcg.org/card/torque.jpg',
      },
      '100588': {
        id: '100588',
        name: 'Dreams of the Sphinx',
        types: ['Master'],
        cardText: 'Master: unique.\nPut this card in play.',
        url: 'https://static.krcg.org/card/dreamsofthesphinx.jpg',
      },
    };
    const entitiesById: Record<string, ClientEntity> = {
      hMaster: { id: 'hMaster', type: 'CARD', cardId: '100215', region: 'HAND', controllerId: 'p1' },
      hCombat: { id: 'hCombat', type: 'CARD', cardId: '100597', region: 'HAND', controllerId: 'p1' },
      hDreams: { id: 'hDreams', type: 'CARD', cardId: '100588', region: 'HAND', controllerId: 'p1' },
      torque: { id: 'torque', type: 'CARD', cardId: '201820', region: 'READY', controllerId: 'p1' },
    };

    // Player-level Master card: "Play" (no redundant card name or subject prefix) + card summary
    const masterDisplay = buildActionMenuChoiceDisplay(
      { actionId: '100215', subjectId: 'hMaster', providerId: 'hMaster', label: 'Blood Doll' },
      {
        entitiesById,
        cardsById,
        card: cardsById['100215'],
        hideSubjectId: 'hMaster',
        viewerPlayerId: 'p1',
        playFromHand: true,
      },
    );
    expect(masterDisplay.title).toBe('Play');
    expect(masterDisplay.subjectPrefix).toBeNull();
    expect(masterDisplay.summary).toBe('Put this card on a vampire you control.');

    // Minion combat card mode: Torque prefix + "Play" + discipline icon + exact summary
    const dustUpCel = buildActionMenuChoiceDisplay(
      {
        actionId: '100597_2',
        subjectId: 'torque',
        providerId: 'hCombat',
        label: 'Dust Up [cel]',
        description: 'Dodge, +1 limited additional strike',
        disciplines: ['cel'],
        effectLevel: 'inferior',
      },
      {
        entitiesById,
        cardsById,
        card: cardsById['100597'],
        hideSubjectId: 'hCombat',
        viewerPlayerId: 'p1',
        playFromHand: true,
      },
    );
    expect(dustUpCel.title).toBe('Play');
    expect(dustUpCel.subjectPrefix).toBe('Torque');
    expect(dustUpCel.disciplines).toEqual(['cel']);
    expect(dustUpCel.summary).toBe('Dodge, +1 limited additional strike');

    // Multi-mode card with sub-label strips repeated card name into "Play: <mode>"
    const dreamsMode = buildActionMenuChoiceDisplay(
      {
        actionId: '100588:mode1',
        subjectId: 'hDreams',
        providerId: 'hDreams',
        label: 'Dreams of the Sphinx: Draw 2 cards',
      },
      {
        entitiesById,
        cardsById,
        card: cardsById['100588'],
        hideSubjectId: 'hDreams',
        viewerPlayerId: 'p1',
        playFromHand: true,
      },
    );
    expect(dreamsMode.title).toBe('Play: Draw 2 cards');
  });

  it('assigns distinct semantic CSS classes to phase-ending buttons', () => {
    expect(getEndPhaseButtonClass('UNLOCK')).toBe('end-phase-btn is-phase-unlock');
    expect(getEndPhaseButtonClass('MASTER')).toBe('end-phase-btn is-phase-master');
    expect(getEndPhaseButtonClass('MINION')).toBe('end-phase-btn is-phase-minion');
    expect(getEndPhaseButtonClass('INFLUENCE')).toBe('end-phase-btn is-phase-influence');
    expect(getEndPhaseButtonClass('DISCARD')).toBe('end-phase-btn is-phase-discard');
    expect(getEndPhaseButtonClass(undefined)).toBe('end-phase-btn');
  });

  it('collects actionable minions in MINION phase and actionable uncontrolled cards in INFLUENCE phase', () => {
    const readyActive: ClientEntity = {
      id: 'v-ready-1',
      type: 'CARD',
      cardId: '200122',
      region: 'READY',
      controllerId: 'p1',
      usableGameActions: [{ actionId: 'standard_bleed', subjectId: 'v-ready-1', providerId: null }],
    };
    const readyIdle: ClientEntity = {
      id: 'v-ready-2',
      type: 'CARD',
      cardId: '200123',
      region: 'READY',
      controllerId: 'p1',
      usableGameActions: [],
    };
    const torporActive: ClientEntity = {
      id: 'v-torpor-1',
      type: 'CARD',
      cardId: '200124',
      region: 'TORPOR',
      controllerId: 'p1',
      usableGameActions: [
        { actionId: 'standard_leave_torpor', subjectId: 'v-torpor-1', providerId: null },
      ],
    };
    const opponentMinion: ClientEntity = {
      id: 'v-opp',
      type: 'CARD',
      cardId: '200125',
      region: 'READY',
      controllerId: 'p2',
      usableGameActions: [{ actionId: 'standard_bleed', subjectId: 'v-opp', providerId: null }],
    };
    const locationInPlay: ClientEntity = {
      id: 'loc-1',
      type: 'CARD',
      cardId: '100588',
      region: 'IN_PLAY',
      controllerId: 'p1',
      usableGameActions: [{ actionId: '100588:use', subjectId: 'loc-1', providerId: 'loc-1' }],
    };
    const uncontrolledActive: ClientEntity = {
      id: 'u-1',
      type: 'CARD',
      cardId: '200201',
      region: 'UNCONTROLLED',
      controllerId: 'p1',
      attributes: { index: '1', blood: '2', capacity: '5' },
      usableGameActions: [
        { actionId: 'standard_influence_to', subjectId: 'u-1', providerId: null },
      ],
    };
    const uncontrolledSecond: ClientEntity = {
      id: 'u-0',
      type: 'CARD',
      cardId: '200202',
      region: 'UNCONTROLLED',
      controllerId: 'p1',
      attributes: { index: '0', blood: '4', capacity: '4' },
      usableGameActions: [
        { actionId: 'standard_influence_out', subjectId: 'u-0', providerId: null },
      ],
    };
    const uncontrolledIdle: ClientEntity = {
      id: 'u-idle',
      type: 'CARD',
      cardId: '200203',
      region: 'UNCONTROLLED',
      controllerId: 'p1',
      usableGameActions: [],
    };
    const tableEntities: Record<string, ClientEntity> = {
      'v-ready-1': readyActive,
      'v-ready-2': readyIdle,
      'v-torpor-1': torporActive,
      'v-opp': opponentMinion,
      'loc-1': locationInPlay,
      'u-1': uncontrolledActive,
      'u-0': uncontrolledSecond,
      'u-idle': uncontrolledIdle,
    };
    const viewer: ClientPlayer = {
      id: 'p1',
      attributes: { name: 'Alice' },
      cryptCount: 4,
      libraryCount: 30,
      handCount: 4,
    };

    const minionEntities = getActionableMinionPhaseEntities(tableEntities, viewer, 'MINION');
    expect(minionEntities.map((entry) => entry.entity.id)).toEqual(['v-ready-1', 'v-torpor-1']);
    expect(getActionableMinionPhaseEntities(tableEntities, viewer, 'INFLUENCE')).toEqual([]);

    const influenceEntities = getActionableInfluencePhaseEntities(
      tableEntities,
      viewer,
      'INFLUENCE',
    );
    expect(influenceEntities.map((entry) => entry.entity.id)).toEqual(['u-0', 'u-1']);
    expect(getActionableInfluencePhaseEntities(tableEntities, viewer, 'MINION')).toEqual([]);
  });

  it('resolves descriptive target menu verbs from engine prompt overrides, standard actions, and descriptions', () => {
    const cardsById: Record<string, KrcgCard> = {
      '100297': {
        id: '100297',
        name: 'Carfax Abbey',
        types: ['Master'],
        url: '',
      },
    };

    // 1. Engine EntityChoiceSpec targetActionLabel override wins over everything
    const engineOverride = resolveTargetMenuVerb(
      {
        gameActionId: 'ga-1',
        gameActionDefinitionId: 'custom_action',
        argumentName: 'targetMinion',
        remainingArgumentNames: ['targetMinion'],
        spec: {
          kind: 'ENTITY_CHOICE',
          entityTypes: ['MINION'],
          candidateIds: ['v1'],
          minSelections: 1,
          maxSelections: 1,
          targetActionLabel: 'Gain 1 blood',
        },
      },
      cardsById,
    );
    expect(engineOverride).toEqual({ label: 'Gain 1 blood', isSpecific: true });

    // 2. Engine localized targetActionLabelI18n resolves via i18n
    const engineI18nOverride = resolveTargetMenuVerb(
      {
        gameActionId: 'ga-2',
        gameActionDefinitionId: 'standard_discard_card',
        argumentName: 'targetCard',
        remainingArgumentNames: ['targetCard'],
        spec: {
          kind: 'ENTITY_CHOICE',
          entityTypes: ['CARD'],
          candidateIds: ['c1'],
          minSelections: 1,
          maxSelections: 1,
          targetActionLabel: 'Discard',
          targetActionLabelI18n: { key: 'targetAction.discard', fallback: 'Discard' },
        },
      },
      cardsById,
    );
    expect(engineI18nOverride).toEqual({ label: 'Discard', isSpecific: true });

    // 2b. Parameterized localized targetActionLabelI18n ("Add 3 blood to this vampire")
    const addBloodOverride = resolveTargetMenuVerb(
      {
        gameActionId: 'ga-2b',
        gameActionDefinitionId: '100845:1',
        argumentName: 'targetCard',
        remainingArgumentNames: ['targetCard'],
        actionDescription: '[DOM] (+1 stealth)',
        spec: {
          kind: 'ENTITY_CHOICE',
          entityTypes: ['CARD'],
          candidateIds: ['u1'],
          minSelections: 1,
          maxSelections: 1,
          targetActionLabel: 'Add 3 blood to this vampire',
          targetActionLabelI18n: {
            key: 'targetAction.addBloodToVampire',
            params: { amount: 3 },
            fallback: 'Add 3 blood to this vampire',
          },
        },
      },
      cardsById,
    );
    expect(addBloodOverride).toEqual({ label: 'Add 3 blood to this vampire', isSpecific: true });

    // 2c. Bare discipline-only actionDescription ("[PRE] (+1 stealth)") is rejected as non-descriptive
    const bareDisciplineOnly = resolveTargetMenuVerb(
      {
        gameActionId: 'ga-2c',
        gameActionDefinitionId: 'custom_disc',
        argumentName: 'targetCard',
        remainingArgumentNames: ['targetCard'],
        actionDescription: '[PRE] (+1 stealth)',
      },
      cardsById,
    );
    expect(bareDisciplineOnly).toEqual({ label: 'Target', isSpecific: false });

    // 3. Action description i18n ("Enter combat (+1 stealth)") resolves cleanly to "Enter combat"
    const enterCombat = resolveTargetMenuVerb(
      {
        gameActionId: 'ga-3',
        gameActionDefinitionId: '100246',
        argumentName: 'targetMinion',
        remainingArgumentNames: ['targetMinion'],
        actionDescription: 'Enter combat (+1 stealth)',
        actionDescriptionI18n: {
          key: 'actionDesc.action.withStealth',
          params: {
            action: { key: 'actionDesc.action.enterCombat', fallback: 'Enter combat' },
            stealth: 1,
          },
          fallback: 'Enter combat (+1 stealth)',
        },
      },
      cardsById,
    );
    expect(enterCombat).toEqual({ label: 'Enter combat', isSpecific: true });

    // 4. Argument description verb phrase ("Choose a location to burn") resolves to "Burn"
    const burnLocation = resolveTargetMenuVerb(
      {
        gameActionId: 'ga-4',
        gameActionDefinitionId: 'custom_burn',
        argumentName: 'targetCard',
        argumentDescription: 'Choose a location to burn',
        remainingArgumentNames: ['targetCard'],
      },
      cardsById,
    );
    expect(burnLocation).toEqual({ label: 'Burn', isSpecific: true });

    // 5. Card ability actionName suffix ("Carfax Abbey: Gain 1 blood") resolves to "Gain 1 blood"
    const cardSuffix = resolveTargetMenuVerb(
      {
        gameActionId: 'ga-5',
        gameActionDefinitionId: '100297:use',
        sourceCardId: '100297',
        actionName: 'Carfax Abbey: Gain 1 blood',
        argumentName: 'targetMinion',
        remainingArgumentNames: ['targetMinion'],
      },
      cardsById,
    );
    expect(cardSuffix).toEqual({ label: 'Gain 1 blood', isSpecific: true });

    // 6. Vague action without specific verb falls back to generic "Target"
    const genericFallback = resolveTargetMenuVerb(
      {
        gameActionId: 'ga-6',
        gameActionDefinitionId: 'unknown_card',
        actionDescription: 'Directed action',
        argumentName: 'targetMinion',
        argumentDescription: 'Choose a ready minion',
        remainingArgumentNames: ['targetMinion'],
      },
      cardsById,
    );
    expect(genericFallback).toEqual({ label: 'Target', isSpecific: false });
  });

  it('packs identical hand-card actions while keeping distinct minions, modes, and in-play cards separate', () => {
    const entitiesById: Record<string, ClientEntity> = {
      h1: { id: 'h1', type: 'CARD', cardId: '101792', region: 'HAND', controllerId: 'p1' },
      h2: { id: 'h2', type: 'CARD', cardId: '101792', region: 'HAND', controllerId: 'p1' },
      e1: { id: 'e1', type: 'CARD', cardId: '100001', region: 'READY', controllerId: 'p1' },
      e2: { id: 'e2', type: 'CARD', cardId: '100001', region: 'READY', controllerId: 'p1' },
    };

    const packed = packDuplicateHandCardActions(
      [
        {
          actionId: '101792:inf',
          subjectId: 'm1',
          providerId: 'h1',
          label: 'Skin of Steel [for]',
          effectLevel: 'inferior',
          disciplines: ['for'],
        },
        {
          actionId: '101792:inf',
          subjectId: 'm1',
          providerId: 'h2',
          label: 'Skin of Steel [for]',
          effectLevel: 'inferior',
          disciplines: ['for'],
        },
        {
          actionId: '101792:sup',
          subjectId: 'm1',
          providerId: 'h1',
          label: 'Skin of Steel [FOR]',
          effectLevel: 'superior',
          disciplines: ['FOR'],
        },
        {
          actionId: '101792:inf',
          subjectId: 'm2',
          providerId: 'h1',
          label: 'Skin of Steel [for]',
          effectLevel: 'inferior',
          disciplines: ['for'],
        },
        { actionId: '100001:use', subjectId: 'm1', providerId: 'e1', label: '.44 Magnum' },
        { actionId: '100001:use', subjectId: 'm1', providerId: 'e2', label: '.44 Magnum' },
      ],
      entitiesById,
    );

    expect(packed).toHaveLength(5);
    expect(packed[0]).toMatchObject({ count: 2, choice: { actionId: '101792:inf', providerId: 'h1' } });
    expect(packed[1]).toMatchObject({ count: 1, choice: { actionId: '101792:sup', providerId: 'h1' } });
    expect(packed[2]).toMatchObject({ count: 1, choice: { actionId: '101792:inf', subjectId: 'm2' } });
    expect(packed[3]).toMatchObject({ count: 1, choice: { providerId: 'e1' } });
    expect(packed[4]).toMatchObject({ count: 1, choice: { providerId: 'e2' } });
  });
});
