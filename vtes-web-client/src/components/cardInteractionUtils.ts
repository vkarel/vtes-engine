import type { TFunction } from 'i18next';

import i18n, { translateActionDescription } from '../i18n';
import type {
  ClientAction,
  ClientActionPrompt,
  ClientArgumentPrompt,
  ClientChooseAction,
  ClientCombat,
  ClientEntity,
  ClientGameAction,
  ClientPlayer,
  KrcgCard,
  NumberRangeSpec,
} from '../types/protocol';

export const INFLUENCE_TO_ACTION_ID = 'standard_influence_to';
export const INFLUENCE_FROM_ACTION_ID = 'standard_influence_from';
export const INFLUENCE_OUT_ACTION_ID = 'standard_influence_out';
export const DOUBLE_CLICK_MS = 450;
export const BLOCKER_MENU_DELAY_MS = 260;

export interface ActionableHighlights {
  actionableIds: Set<string>;
  pairedIds: Set<string>;
}

/**
 * Computes which table/hand entities should be highlighted:
 * - When no entity is selected: highlights all entities that have a usable game action in the
 *   current state (including hand cards playable by minions or by the viewer player).
 * - When a hand card is selected: highlights minions/entities that can use that card.
 * - When a non-hand entity (e.g. a minion) is selected: highlights cards/providers it can use.
 */
export function computeActionableHighlights(
  selectedEntityId: string | null,
  entitiesById: Record<string, ClientEntity>,
  viewer: ClientPlayer | null,
  eligibleBlockerIds?: readonly string[] | null,
): ActionableHighlights {
  const actionableIds = new Set<string>();
  const pairedIds = new Set<string>();

  if (!selectedEntityId) {
    for (const entity of Object.values(entitiesById)) {
      const actions = entity.usableGameActions;
      if (actions && actions.length > 0) {
        actionableIds.add(entity.id);
        for (const choice of actions) {
          if (choice.providerId && entitiesById[choice.providerId]) {
            actionableIds.add(choice.providerId);
          }
        }
      }
    }
    for (const choice of viewer?.possibleGameActions ?? []) {
      if (choice.providerId && entitiesById[choice.providerId]) {
        actionableIds.add(choice.providerId);
      }
      if (choice.subjectId && entitiesById[choice.subjectId]) {
        actionableIds.add(choice.subjectId);
      }
    }
    for (const blockerId of eligibleBlockerIds ?? []) {
      if (entitiesById[blockerId]) {
        actionableIds.add(blockerId);
      }
    }
    return { actionableIds, pairedIds };
  }

  const selectedEntity = entitiesById[selectedEntityId] ?? null;
  if (!selectedEntity) {
    return { actionableIds, pairedIds };
  }

  if (selectedEntity.region === 'HAND') {
    for (const entity of Object.values(entitiesById)) {
      if (entity.id === selectedEntity.id) {
        continue;
      }
      const actions = entity.usableGameActions ?? [];
      if (actions.some((choice) => choice.providerId === selectedEntity.id)) {
        pairedIds.add(entity.id);
      }
    }
    return { actionableIds, pairedIds };
  }

  for (const choice of selectedEntity.usableGameActions ?? []) {
    if (
      choice.providerId &&
      choice.providerId !== selectedEntity.id &&
      entitiesById[choice.providerId]
    ) {
      pairedIds.add(choice.providerId);
    }
  }
  return { actionableIds, pairedIds };
}

/**
 * Collects all usable {@link ClientChooseAction} entries relevant to {@code selectedEntity} in the
 * Card / Entity Inspector: the entity's own {@code usableGameActions} plus any actions on other
 * entities or {@code viewer.possibleGameActions} where {@code selectedEntity} is the provider (or
 * subject for player-level hand cards such as Masters).
 */
export function collectEntityInspectorActions(
  selectedEntity: ClientEntity | null | undefined,
  entitiesById: Record<string, ClientEntity>,
  viewer: ClientPlayer | null | undefined,
): ClientChooseAction[] {
  if (!selectedEntity) {
    return [];
  }
  const results: ClientChooseAction[] = [];
  const seen = new Set<string>();
  const addUnique = (choice: ClientChooseAction) => {
    const key = `${choice.actionId}|${choice.subjectId ?? ''}|${choice.providerId ?? ''}`;
    if (!seen.has(key)) {
      seen.add(key);
      results.push(choice);
    }
  };

  for (const choice of selectedEntity.usableGameActions ?? []) {
    addUnique(choice);
  }
  for (const entity of Object.values(entitiesById)) {
    if (entity.id === selectedEntity.id) {
      continue;
    }
    for (const choice of entity.usableGameActions ?? []) {
      if (choice.providerId === selectedEntity.id) {
        addUnique(choice);
      }
    }
  }
  for (const choice of viewer?.possibleGameActions ?? []) {
    if (choice.providerId === selectedEntity.id || choice.subjectId === selectedEntity.id) {
      addUnique(choice);
    }
  }
  return results;
}

/**
 * Returns usable actions eligible for direct double-click activation on an {@code IN_PLAY}
 * permanent/location (e.g. Warsaw Station, The Labyrinth, Hunting Grounds) or a {@code HAND} card.
 * Excludes minions ({@code READY}, {@code TORPOR}, {@code UNCONTROLLED}) so inspecting or toggling
 * selection on a minion does not accidentally fire an action.
 */
export function getDirectActivateActions(
  entity: ClientEntity | null | undefined,
  entitiesById: Record<string, ClientEntity>,
  viewer: ClientPlayer | null | undefined,
): ClientChooseAction[] {
  if (!entity || (entity.region !== 'IN_PLAY' && entity.region !== 'HAND')) {
    return [];
  }
  return collectEntityInspectorActions(entity, entitiesById, viewer);
}

/**
 * Collects usable minion actions (reactions, action modifiers, wake/intercept abilities, etc.)
 * controlled by {@code viewerPlayerId} so they can be surfaced directly in the Action Window UI.
 * Actions belonging to {@code preferredMinionId} (e.g., the blocking or acting minion) appear first.
 */
export function collectActionWindowMinionActions(
  entitiesById: Record<string, ClientEntity>,
  viewerPlayerId: string | null | undefined,
  preferredMinionId?: string | null,
): ClientChooseAction[] {
  if (!viewerPlayerId) {
    return [];
  }
  const eligibleEntities = Object.values(entitiesById).filter(
    (entity) =>
      entity.controllerId === viewerPlayerId &&
      entity.region !== 'UNCONTROLLED' &&
      entity.usableGameActions &&
      entity.usableGameActions.length > 0,
  );
  if (preferredMinionId) {
    eligibleEntities.sort((a, b) => {
      if (a.id === preferredMinionId && b.id !== preferredMinionId) {
        return -1;
      }
      if (b.id === preferredMinionId && a.id !== preferredMinionId) {
        return 1;
      }
      return 0;
    });
  }
  const results: ClientChooseAction[] = [];
  const seen = new Set<string>();
  for (const entity of eligibleEntities) {
    for (const choice of entity.usableGameActions ?? []) {
      const key = `${choice.actionId}|${choice.subjectId ?? ''}|${choice.providerId ?? ''}`;
      if (!seen.has(key)) {
        seen.add(key);
        results.push(choice);
      }
    }
  }
  return results;
}

export interface ActionOverlayAvailableActions {
  actingActions: ClientChooseAction[];
  blockingActions: ClientChooseAction[];
}

const PHASE_CONTROL_ACTION_IDS = new Set(['standard_end_phase', 'standard_pass_phase']);

/**
 * Partitions usable action-window {@link ClientChooseAction} items into acting-side actions
 * (action modifiers & acting-minion abilities) and blocking/defending-side actions (reactions,
 * wake/intercept/bounce cards, and non-acting player abilities) for the Action View overlay.
 */
export function partitionActionOverlayActions(
  action: ClientAction | null | undefined,
  actionPrompt: ClientActionPrompt | null | undefined,
  viewer: ClientPlayer | null | undefined,
  entitiesById: Record<string, ClientEntity>,
): ActionOverlayAvailableActions {
  if (!action || !actionPrompt || !viewer) {
    return { actingActions: [], blockingActions: [] };
  }

  const allMinionActions = collectActionWindowMinionActions(
    entitiesById,
    viewer.id,
    action.blockingMinionId ?? action.actingMinionId ?? null,
  );

  const actingActions: ClientChooseAction[] = [];
  const blockingActions: ClientChooseAction[] = [];
  const seenActing = new Set<string>();
  const seenBlocking = new Set<string>();

  const pushUnique = (
    target: ClientChooseAction[],
    seen: Set<string>,
    choice: ClientChooseAction,
  ) => {
    const key = `${choice.actionId}|${choice.subjectId ?? ''}|${choice.providerId ?? ''}`;
    if (!seen.has(key)) {
      seen.add(key);
      target.push(choice);
    }
  };

  for (const choice of allMinionActions) {
    if (choice.subjectId === action.actingMinionId) {
      pushUnique(actingActions, seenActing, choice);
    } else {
      pushUnique(blockingActions, seenBlocking, choice);
    }
  }

  for (const choice of viewer.possibleGameActions ?? []) {
    if (PHASE_CONTROL_ACTION_IDS.has(choice.actionId)) {
      continue;
    }
    if (viewer.id === action.actingPlayerId) {
      pushUnique(actingActions, seenActing, choice);
    } else {
      pushUnique(blockingActions, seenBlocking, choice);
    }
  }

  return { actingActions, blockingActions };
}

/**
 * Returns the usable {@link ClientChooseAction} entries that pair {@code selectedEntity} and
 * {@code clickedEntity} (either hand-card -> minion or minion -> hand/provider-card).
 */
export function findPairedActions(
  selectedEntity: ClientEntity | null,
  clickedEntity: ClientEntity | null,
): ClientChooseAction[] {
  if (!selectedEntity || !clickedEntity || selectedEntity.id === clickedEntity.id) {
    return [];
  }
  if (selectedEntity.region === 'HAND') {
    return (clickedEntity.usableGameActions ?? []).filter(
      (choice) => choice.providerId === selectedEntity.id,
    );
  }
  return (selectedEntity.usableGameActions ?? []).filter(
    (choice) => choice.providerId === clickedEntity.id,
  );
}

/**
 * Formats an option label for a paired-action context menu (distinguishing inferior/superior
 * discipline levels when a card provides two variants, or colon-suffixed action names).
 */
export function formatPairedActionOptionLabel(
  choice: ClientChooseAction,
  index: number,
  allChoices: ClientChooseAction[],
  card: KrcgCard | undefined,
  t: TFunction = i18n.t,
): string {
  if (choice.label && choice.label.trim().length > 0) {
    const desc = translateActionDescription(t, choice.descriptionI18n, choice.description);
    return desc ? `${choice.label} — ${desc}` : choice.label;
  }
  if (allChoices.length === 2 && card?.id) {
    const discs = card.disciplines ?? [];
    if (choice.actionId === card.id) {
      return discs.length > 0
        ? t('cardInteraction.inferiorWithDiscs', { discs: discs.join(' ') })
        : t('cardInteraction.inferior');
    }
    if (choice.actionId === `${card.id}_2`) {
      return discs.length > 0
        ? t('cardInteraction.superiorWithDiscs', {
            discs: discs.map((d) => d.toUpperCase()).join(' '),
          })
        : t('cardInteraction.superior');
    }
  }
  const colonIdx = choice.actionId.indexOf(':');
  if (colonIdx > 0 && colonIdx < choice.actionId.length - 1) {
    return choice.actionId.slice(colonIdx + 1);
  }
  return t('cardInteraction.optionFallback', { index: index + 1, actionId: choice.actionId });
}

export interface PendingUncontrolledMenu {
  entityId: string;
  x: number;
  y: number;
  title: string;
  dispatchedSequence: number | null;
}

/**
 * Returns usable game actions for an entity in the {@code UNCONTROLLED} region, or an empty
 * array when the entity is missing, in another region, or has no usable actions.
 */
export function getUncontrolledEntityActions(
  entity: ClientEntity | null | undefined,
): ClientChooseAction[] {
  if (!entity || entity.region !== 'UNCONTROLLED') {
    return [];
  }
  const actions = entity.usableGameActions ?? [];
  return actions.length > 0 ? actions : [];
}

export interface UncontrolledActionGroups {
  transferTo: ClientChooseAction | null;
  transferFrom: ClientChooseAction | null;
  influenceOut: ClientChooseAction | null;
  otherActions: ClientChooseAction[];
}

/**
 * Splits an uncontrolled entity's usable actions into transfer-to, transfer-from, influence-out,
 * and any additional actions so the local context menu can auto-start {@code standard_influence_to}
 * while preserving {@code Influence Out} and other actions in the same menu.
 */
export function splitUncontrolledEntityActions(
  entity: ClientEntity | null | undefined,
): UncontrolledActionGroups {
  const actions = getUncontrolledEntityActions(entity);
  let transferTo: ClientChooseAction | null = null;
  let transferFrom: ClientChooseAction | null = null;
  let influenceOut: ClientChooseAction | null = null;
  const otherActions: ClientChooseAction[] = [];

  for (const choice of actions) {
    if (choice.actionId === INFLUENCE_TO_ACTION_ID && !transferTo) {
      transferTo = choice;
    } else if (choice.actionId === INFLUENCE_FROM_ACTION_ID && !transferFrom) {
      transferFrom = choice;
    } else if (choice.actionId === INFLUENCE_OUT_ACTION_ID && !influenceOut) {
      influenceOut = choice;
    } else {
      otherActions.push(choice);
    }
  }

  return { transferTo, transferFrom, influenceOut, otherActions };
}

/**
 * Returns whether an active {@link ClientArgumentPrompt} belongs to an uncontrolled influence
 * transfer ({@code standard_influence_to} or {@code standard_influence_from}) with a numeric range.
 */
export function isUncontrolledTransferPrompt(
  prompt: ClientArgumentPrompt | null | undefined,
): boolean {
  if (!prompt?.spec || prompt.spec.kind !== 'NUMBER_RANGE') {
    return false;
  }
  return (
    prompt.gameActionDefinitionId === INFLUENCE_TO_ACTION_ID ||
    prompt.gameActionDefinitionId === INFLUENCE_FROM_ACTION_ID
  );
}

/**
 * Expands a {@link NumberRangeSpec} into selectable discrete integer values up to {@code maxCount}.
 */
export function buildNumberRangeValues(spec: NumberRangeSpec, maxCount = 24): number[] {
  const step = spec.step > 0 ? spec.step : 1;
  const values: number[] = [];
  for (let n = spec.min; n <= spec.max && values.length < maxCount; n += step) {
    values.push(n);
  }
  return values;
}

/**
 * Returns whether {@code entityId} is currently eligible to declare a block under {@code actionPrompt}.
 */
export function isEligibleBlocker(
  actionPrompt: ClientActionPrompt | null | undefined,
  entityId: string | null | undefined,
): boolean {
  if (!actionPrompt || !entityId) {
    return false;
  }
  return actionPrompt.eligibleBlockerIds.includes(entityId);
}

export interface TapRecord {
  targetId: string;
  timestamp: number;
}

/**
 * Checks whether a tap on {@code targetId} at {@code now} completes a double-tap relative to
 * {@code lastTap} within {@code thresholdMs}.
 */
export function isDoubleTap(
  lastTap: TapRecord | null,
  targetId: string,
  now: number,
  thresholdMs = DOUBLE_CLICK_MS,
): boolean {
  return (
    lastTap !== null &&
    lastTap.targetId === targetId &&
    now - lastTap.timestamp <= thresholdMs
  );
}

/**
 * Decides whether a previously opened uncontrolled-minion context menu should wait for the
 * server response / argument prompt, reopen with updated actions, or close.
 */
export function shouldReopenUncontrolledMenu(
  pending: PendingUncontrolledMenu | null,
  currentSequence: number | null,
  hasArgumentPrompt: boolean,
  entitiesById: Record<string, ClientEntity>,
): 'WAIT' | 'REOPEN' | 'CLOSE' {
  if (!pending) {
    return 'CLOSE';
  }
  if (hasArgumentPrompt || currentSequence === pending.dispatchedSequence) {
    return 'WAIT';
  }
  const entity = entitiesById[pending.entityId];
  return getUncontrolledEntityActions(entity).length > 0 ? 'REOPEN' : 'CLOSE';
}

export interface PlayModeBadge {
  /** Compact visible text, e.g. "[DOM] sup", "[dom] inf", "sup", or "inf". */
  label: string;
  /** Semantic play mode level for styling. */
  level: 'inferior' | 'superior' | null;
}

/**
 * Formats the chosen play mode ({@code effectLevel} and optional required {@code disciplines})
 * into a compact badge for the action view, cancel window stack, and pending action panel.
 */
export function formatPlayModeBadge(
  effectLevel?: string | null,
  disciplines?: readonly string[] | null,
): PlayModeBadge | null {
  const normalized = effectLevel?.trim().toLowerCase();
  let level: 'inferior' | 'superior' | null = null;
  if (normalized === 'superior' || normalized === 'sup') {
    level = 'superior';
  } else if (normalized === 'inferior' || normalized === 'inf') {
    level = 'inferior';
  }

  const validDiscs = (disciplines ?? []).map((d) => d.trim()).filter(Boolean);
  if (!level && validDiscs.length > 0) {
    const hasSuperiorDisc = validDiscs.some(
      (d) => d === d.toUpperCase() && d !== d.toLowerCase(),
    );
    level = hasSuperiorDisc ? 'superior' : 'inferior';
  }

  if (!level && validDiscs.length === 0) {
    return null;
  }

  const shortLevel = level === 'superior' ? 'sup' : level === 'inferior' ? 'inf' : null;
  const discPart = validDiscs.length > 0 ? validDiscs.map((d) => `[${d}]`).join('') : null;

  if (discPart && shortLevel) {
    return { label: `${discPart} ${shortLevel}`, level };
  }
  if (discPart) {
    return { label: discPart, level };
  }
  return shortLevel ? { label: shortLevel, level } : null;
}

export type TableEntityRole = 'ACTING' | 'BLOCKING' | 'TARGET';

/**
 * Computes active table-card role highlights (acting minion, blocking/defending minion, and
 * targeted minion/card) from the current combat, ongoing action, or pending game action.
 */
export function computeTableEntityRoles(
  action?: ClientAction | null,
  combat?: ClientCombat | null,
  gameAction?: ClientGameAction | null,
): Record<string, TableEntityRole> {
  const roles: Record<string, TableEntityRole> = {};

  if (combat) {
    if (combat.actingMinionId) {
      roles[combat.actingMinionId] = 'ACTING';
    }
    if (combat.defendingMinionId && !roles[combat.defendingMinionId]) {
      roles[combat.defendingMinionId] = 'BLOCKING';
    }
    return roles;
  }

  if (action) {
    if (action.actingMinionId) {
      roles[action.actingMinionId] = 'ACTING';
    }
    if (action.blockingMinionId && !roles[action.blockingMinionId]) {
      roles[action.blockingMinionId] = 'BLOCKING';
    }
    if (action.targetMinionId && !roles[action.targetMinionId]) {
      roles[action.targetMinionId] = 'TARGET';
    }
    if (action.targetCardId && !roles[action.targetCardId]) {
      roles[action.targetCardId] = 'TARGET';
    }
    return roles;
  }

  if (gameAction) {
    if (gameAction.subjectId && gameAction.subjectId !== gameAction.controllerId) {
      roles[gameAction.subjectId] = 'ACTING';
    }
    const targetMinion = gameAction.arguments?.targetMinion;
    if (targetMinion && !roles[targetMinion]) {
      roles[targetMinion] = 'TARGET';
    }
    const targetCard = gameAction.arguments?.targetCard;
    if (targetCard && !roles[targetCard]) {
      roles[targetCard] = 'TARGET';
    }
  }

  return roles;
}
