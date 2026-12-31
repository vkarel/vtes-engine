import type { TFunction } from 'i18next';

import i18n, { translateActionDescription, translateGameAction } from '../i18n';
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
import {
  extractDisciplineCodeIcons,
  resolvePlayModeDisciplineIcons,
} from './vtesIcons';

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
      if (choice.actionId === DISCARD_CARD_ACTION_ID && viewer) {
        for (const entity of Object.values(entitiesById)) {
          if (entity.region === 'HAND' && entity.controllerId === viewer.id) {
            actionableIds.add(entity.id);
          }
        }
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
 * Regions representing permanents currently in play on the table (locations, equipment, retainers,
 * ready/torpor/incapacitated minions, and contested cards).
 */
export const IN_PLAY_PERMANENT_REGIONS: ReadonlySet<string> = new Set([
  'IN_PLAY',
  'READY',
  'TORPOR',
  'INCAPACITATED',
  'CONTESTED',
]);

export interface PermanentInPlayActionGroups {
  permanentActions: ClientChooseAction[];
  handActions: ClientChooseAction[];
}

/**
 * Returns whether {@code entity} is a permanent currently in play on the table.
 */
export function isPermanentInPlay(entity: ClientEntity | null | undefined): boolean {
  return Boolean(entity && IN_PLAY_PERMANENT_REGIONS.has(entity.region));
}

/**
 * Collects usable actions for a permanent currently in play, partitioned into innate / in-play
 * actions first and hand-card actions second so single-click context menus remain scannable.
 */
export function getPermanentInPlayActions(
  entity: ClientEntity | null | undefined,
  entitiesById: Record<string, ClientEntity>,
  viewer: ClientPlayer | null | undefined,
): PermanentInPlayActionGroups {
  if (!isPermanentInPlay(entity)) {
    return { permanentActions: [], handActions: [] };
  }
  const all = collectEntityInspectorActions(entity, entitiesById, viewer);
  const permanentActions: ClientChooseAction[] = [];
  const handActions: ClientChooseAction[] = [];
  for (const choice of all) {
    const provider = choice.providerId ? entitiesById[choice.providerId] : undefined;
    if (provider?.region === 'HAND') {
      handActions.push(choice);
    } else {
      permanentActions.push(choice);
    }
  }
  return { permanentActions, handActions };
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

/** Standard game action ID for discarding a card during Discard phase. */
export const DISCARD_CARD_ACTION_ID = 'standard_discard_card';

export interface DiscardPhaseHandActions {
  /** Standard {@code standard_discard_card} choice if available to the viewer. */
  discardAction: ClientChooseAction | null;
  /** Any playable direct card actions for this hand card during discard phase (e.g., Event cards). */
  playActions: ClientChooseAction[];
}

export type HandCardContextActions = DiscardPhaseHandActions;

/**
 * Collects local context-menu actions for a card in the viewer's hand across any game phase/window:
 * all usable play options for that card (player-level Masters/Events/Cancels and minion-level
 * Actions/Modifiers/Reactions/Combat cards) plus {@code standard_discard_card} during
 * {@code DISCARD} phase.
 */
export function getHandCardContextActions(
  entity: ClientEntity | null | undefined,
  phase: string | null | undefined,
  entitiesById: Record<string, ClientEntity>,
  viewer: ClientPlayer | null | undefined,
): HandCardContextActions {
  if (!entity || entity.region !== 'HAND' || !viewer || entity.controllerId !== viewer.id) {
    return { discardAction: null, playActions: [] };
  }
  const playActions = getDirectActivateActions(entity, entitiesById, viewer).filter(
    (c) => c.actionId !== DISCARD_CARD_ACTION_ID,
  );
  const discardAction =
    phase?.toUpperCase() === 'DISCARD'
      ? (viewer.possibleGameActions?.find((c) => c.actionId === DISCARD_CARD_ACTION_ID) ?? null)
      : null;
  return { discardAction, playActions };
}

/**
 * Collects local context-menu actions for a card in the viewer's hand during {@code DISCARD}
 * phase: the standard {@code standard_discard_card} game action (when available) and any
 * playable direct card actions (such as Event cards).
 */
export function getDiscardPhaseHandActions(
  entity: ClientEntity | null | undefined,
  phase: string | null | undefined,
  entitiesById: Record<string, ClientEntity>,
  viewer: ClientPlayer | null | undefined,
): DiscardPhaseHandActions {
  if (phase?.toUpperCase() !== 'DISCARD') {
    return { discardAction: null, playActions: [] };
  }
  return getHandCardContextActions(entity, phase, entitiesById, viewer);
}

/**
 * Returns whether an incoming {@link ClientArgumentPrompt} is the {@code targetCard} prompt for
 * {@code standard_discard_card} matching a hand card the user already selected from the discard
 * phase local context menu.
 */
export function shouldAutoSubmitDiscardCardTarget(
  argumentPrompt: ClientArgumentPrompt | null | undefined,
  pendingDiscardCardId: string | null | undefined,
): boolean {
  if (!argumentPrompt || !pendingDiscardCardId) {
    return false;
  }
  if (
    argumentPrompt.gameActionDefinitionId !== DISCARD_CARD_ACTION_ID ||
    argumentPrompt.argumentName !== 'targetCard'
  ) {
    return false;
  }
  if (argumentPrompt.spec?.kind === 'ENTITY_CHOICE') {
    return argumentPrompt.spec.candidateIds.includes(pendingDiscardCardId);
  }
  return true;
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

export interface PackedActionChoice {
  choice: ClientChooseAction;
  count: number;
}

/**
 * Packs duplicate {@link ClientChooseAction} options provided by identical physical cards in
 * {@code HAND} into a single representative entry with its copy {@code count}. Actions from
 * in-play permanents, distinct minions, or distinct play modes are preserved separately.
 */
export function packDuplicateHandCardActions(
  choices: readonly ClientChooseAction[],
  entitiesById: Record<string, ClientEntity>,
): PackedActionChoice[] {
  const packed: PackedActionChoice[] = [];
  const indexByKey = new Map<string, number>();

  for (const choice of choices) {
    const provider = choice.providerId ? entitiesById[choice.providerId] : undefined;
    if (provider && provider.region === 'HAND' && provider.cardId) {
      const discsKey = (choice.disciplines ?? []).join(',');
      const key = `${choice.actionId}|${choice.subjectId ?? ''}|${provider.cardId}|${choice.effectLevel ?? ''}|${discsKey}|${choice.label ?? ''}`;
      const existingIdx = indexByKey.get(key);
      if (existingIdx !== undefined) {
        packed[existingIdx].count += 1;
        continue;
      }
      indexByKey.set(key, packed.length);
    }
    packed.push({ choice, count: 1 });
  }

  return packed;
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
    const subjectEntity = choice.subjectId ? entitiesById[choice.subjectId] : undefined;
    const isActingSide =
      choice.subjectId === action.actingMinionId ||
      (subjectEntity?.controllerId != null && subjectEntity.controllerId === action.actingPlayerId);
    if (isActingSide) {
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

const GENERIC_ACTION_DESC_KEYS = [
  'actionDesc.action.directed',
  'actionDesc.action.undirected',
  'actionDesc.action.bleed',
  'actionDesc.action.hunt',
  'actionDesc.action.political',
  'actionDesc.action.enterCombat',
  'actionDesc.action.rescue',
  'actionDesc.action.equip',
  'actionDesc.action.employ',
  'actionDesc.action.recruit',
  'actionDesc.modifier.reaction',
  'actionDesc.modifier.actionModifier',
] as const;

const HEADER_ONLY_LINE_RE =
  /^(?:(?:master|unique|location|hunting ground|trifle|out-of-turn|anarch|black hand|camarilla|sabbat|laibon|independent|requires\b|only usable\b)[^.]*\.\s*)+$/i;

const BRACKET_DISC_STRIP_RE = /\s*\[[a-zA-Z]{3}\]\s*/g;

function truncateSummary(text: string, maxLen = 160): string {
  const normalized = text.replace(/\s+/g, ' ').trim();
  if (normalized.length <= maxLen) {
    return normalized;
  }
  return `${normalized.slice(0, maxLen - 1).trimEnd()}…`;
}

/**
 * Extracts a concise effect summary from printed KRCG {@code cardText} matching the chosen
 * discipline code(s) and play-mode {@code effectLevel} (stripping the leading bracketed
 * discipline tokens when discipline SVG icons are rendered). For disciplineless cards/locations,
 * returns the first substantive effect line.
 */
export function extractCardModeSummary(
  cardText: string | null | undefined,
  disciplines?: readonly string[] | null,
  effectLevel?: string | null,
): string | null {
  if (!cardText || !cardText.trim()) {
    return null;
  }
  const lines = cardText
    .split(/\r?\n/)
    .map((line) => line.trim())
    .filter(Boolean);
  if (lines.length === 0) {
    return null;
  }

  const modeIcons = resolvePlayModeDisciplineIcons(effectLevel, disciplines);
  if (modeIcons.length > 0) {
    const tokens = modeIcons.map((d) => (d.level === 'SUPERIOR' ? d.code.toUpperCase() : d.code));
    const exactPrefix = new RegExp(
      `^${tokens.map((tok) => `\\[${tok}\\]`).join('\\s*')}\\s*(.+)$`,
    );
    for (const line of lines) {
      const match = exactPrefix.exec(line);
      if (match && match[1]?.trim()) {
        return truncateSummary(match[1]);
      }
    }
    if (tokens.length > 1) {
      const matchedParts: string[] = [];
      for (const tok of tokens) {
        const singlePrefix = new RegExp(`^\\[${tok}\\]\\s*(.+)$`);
        for (const line of lines) {
          const match = singlePrefix.exec(line);
          if (match && match[1]?.trim()) {
            matchedParts.push(match[1].trim());
            break;
          }
        }
      }
      if (matchedParts.length > 0) {
        return truncateSummary(matchedParts.join(' · '));
      }
    }
    return null;
  }

  const substantive = lines.find((line) => !HEADER_ONLY_LINE_RE.test(line));
  return truncateSummary(substantive ?? lines[0]);
}

function isGenericActionDescription(text: string | null | undefined, t: TFunction): boolean {
  if (!text) {
    return true;
  }
  const normalized = text.trim().toLowerCase();
  if (!normalized || DISCIPLINE_ONLY_RE.test(normalized)) {
    return true;
  }
  for (const key of GENERIC_ACTION_DESC_KEYS) {
    const localized = t(key, { defaultValue: '' }).trim().toLowerCase();
    if (localized && normalized === localized) {
      return true;
    }
  }
  return false;
}

export interface ActionMenuChoiceDisplay {
  /** Optional acting minion prefix when the action belongs to a different minion than the menu target. */
  subjectPrefix: string | null;
  /** Primary action title (with redundant bracketed discipline tokens stripped when icons render). */
  title: string;
  /** Concise effect summary describing what choosing this action does, or {@code null}. */
  summary: string | null;
  /** Chosen discipline code(s) for rendering official VTES discipline SVG icon(s). */
  disciplines: string[] | null;
  /** Chosen play-mode level ({@code "inferior"} / {@code "superior"}) for icon resolution. */
  effectLevel: string | null;
  /** Fallback printed card disciplines for single-discipline cards when {@code disciplines} is absent. */
  fallbackCardDisciplines: readonly string[] | null;
}

export interface ActionMenuChoiceDisplayOptions {
  entitiesById: Record<string, ClientEntity>;
  cardsById: Record<string, KrcgCard>;
  t?: TFunction;
  /** Optional explicit card associated with this menu (e.g. paired hand card). */
  card?: KrcgCard;
  /** Entity ID whose name should not be repeated as a subject prefix. */
  hideSubjectId?: string | null;
  /** Viewer player ID (never shown as a subject prefix). */
  viewerPlayerId?: string | null;
  /** Optional sibling choices (used for paired inferior/superior fallback labeling). */
  allChoices?: ClientChooseAction[];
  /** Index of {@code choice} within {@code allChoices}. */
  choiceIndex?: number;
  /** When true, frames the option title as a "Play" action inside a hand-card context menu. */
  playFromHand?: boolean;
}

export const STANDARD_ACTION_IDS = new Set([
  'standard_bleed',
  'standard_hunt',
  'standard_rescue',
  'standard_rescue_from_torpor',
  'standard_diablerie',
  'standard_influence_to',
  'standard_influence_from',
  'standard_influence_out',
  'standard_influence_choose_path',
  'standard_influence_draw_crypt',
  'standard_draw_card',
  'standard_discard',
  'standard_discard_card',
  'standard_unlock_edge',
  'standard_leave_torpor',
  'standard_pass_cancel_priority',
  'standard_cast_votes',
  'standard_cast_ballot',
  'standard_pay_title_contest',
  'standard_yield_title_contest',
  'standard_pass_phase',
  'standard_go_anarch',
  'payRemainingCost',
]);

/**
 * Formats the End Phase button label for the active turn phase.
 */
export function formatEndPhaseLabel(phase: string | undefined, t: TFunction = i18n.t): string {
  switch (phase) {
    case 'UNLOCK':
      return t('endPhase.UNLOCK');
    case 'MASTER':
      return t('endPhase.MASTER');
    case 'MINION':
      return t('endPhase.MINION');
    case 'INFLUENCE':
      return t('endPhase.INFLUENCE');
    case 'DISCARD':
      return t('endPhase.DISCARD');
    default:
      return t('endPhase.default');
  }
}

/**
 * Formats player and entity game action buttons using human-readable standard names and resolved
 * KRCG card names instead of raw definition or numeric card IDs.
 */
export function formatActionChoiceLabel(
  choice: ClientChooseAction,
  phase: string | undefined,
  entitiesById: Record<string, ClientEntity>,
  cardsById: Record<string, KrcgCard>,
  t: TFunction = i18n.t,
): string {
  if (choice.actionId === 'standard_end_phase') {
    return formatEndPhaseLabel(phase, t);
  }
  if (STANDARD_ACTION_IDS.has(choice.actionId)) {
    return translateGameAction(t, choice.actionId);
  }
  if (choice.label && choice.label.trim().length > 0) {
    const desc = translateActionDescription(t, choice.descriptionI18n, choice.description);
    return desc ? `${choice.label} — ${desc}` : choice.label;
  }
  const directCard = cardsById[choice.actionId];
  if (directCard) {
    return directCard.name;
  }
  const colonIdx = choice.actionId.indexOf(':');
  if (colonIdx > 0) {
    const prefixCard = cardsById[choice.actionId.slice(0, colonIdx)];
    if (prefixCard) {
      return `${prefixCard.name} (${choice.actionId.slice(colonIdx + 1)})`;
    }
  }
  const providerEntity = choice.providerId ? entitiesById[choice.providerId] : undefined;
  const providerCard = providerEntity?.cardId ? cardsById[providerEntity.cardId] : undefined;
  if (providerCard) {
    return `${providerCard.name} (${choice.actionId})`;
  }
  return choice.actionId;
}

/**
 * Builds structured display metadata (title, discipline icon inputs, optional subject prefix,
 * and concise exact-effect summary) for a game action item inside an entity context menu.
 */
export function buildActionMenuChoiceDisplay(
  choice: ClientChooseAction,
  options: ActionMenuChoiceDisplayOptions,
): ActionMenuChoiceDisplay {
  const t = options.t ?? i18n.t;
  const { entitiesById, cardsById } = options;

  const providerEntity = choice.providerId ? entitiesById[choice.providerId] : undefined;
  const colonIdx = choice.actionId.indexOf(':');
  const resolvedCard =
    options.card ??
    (providerEntity?.cardId ? cardsById[providerEntity.cardId] : undefined) ??
    cardsById[choice.actionId] ??
    (colonIdx > 0 ? cardsById[choice.actionId.slice(0, colonIdx)] : undefined) ??
    undefined;

  // Derive discipline codes from explicit choice fields or bracketed tokens in choice.label
  let effectiveDisciplines: string[] | null =
    choice.disciplines && choice.disciplines.length > 0 ? [...choice.disciplines] : null;
  let effectiveLevel: string | null = choice.effectLevel ?? null;

  if (!effectiveDisciplines && choice.label) {
    const labelIcons = extractDisciplineCodeIcons(choice.label);
    if (labelIcons.length > 0) {
      effectiveDisciplines = labelIcons.map((d) =>
        d.level === 'SUPERIOR' ? d.code.toUpperCase() : d.code,
      );
      if (!effectiveLevel) {
        effectiveLevel = labelIcons.some((d) => d.level === 'SUPERIOR') ? 'superior' : 'inferior';
      }
    }
  }

  // Also infer inferior/superior for paired cardId / cardId_2 choices when backend omitted them
  if (!effectiveDisciplines && !effectiveLevel && resolvedCard?.id) {
    const printedDiscs = resolvedCard.disciplines ?? [];
    if (choice.actionId === resolvedCard.id && printedDiscs.length === 1) {
      effectiveDisciplines = [printedDiscs[0].toLowerCase()];
      effectiveLevel = 'inferior';
    } else if (choice.actionId === `${resolvedCard.id}_2` && printedDiscs.length === 1) {
      effectiveDisciplines = [printedDiscs[0].toUpperCase()];
      effectiveLevel = 'superior';
    }
  }

  const resolvedIcons = resolvePlayModeDisciplineIcons(
    effectiveLevel,
    effectiveDisciplines,
    resolvedCard?.disciplines,
  );

  let rawTitle: string;
  if (STANDARD_ACTION_IDS.has(choice.actionId)) {
    rawTitle = translateGameAction(t, choice.actionId, choice.label);
  } else if (choice.label && choice.label.trim().length > 0) {
    rawTitle = choice.label.trim();
  } else if (resolvedCard) {
    rawTitle = resolvedCard.name;
  } else if (colonIdx > 0 && colonIdx < choice.actionId.length - 1) {
    rawTitle = choice.actionId.slice(colonIdx + 1);
  } else if (options.allChoices && options.choiceIndex !== undefined) {
    rawTitle = formatPairedActionOptionLabel(
      choice,
      options.choiceIndex,
      options.allChoices,
      resolvedCard,
      t,
    );
  } else {
    rawTitle = choice.actionId;
  }

  let title =
    resolvedIcons.length > 0
      ? rawTitle.replace(BRACKET_DISC_STRIP_RE, ' ').replace(/\s+/g, ' ').trim() || rawTitle
      : rawTitle;

  if (options.playFromHand && !STANDARD_ACTION_IDS.has(choice.actionId)) {
    const playVerb = t('table.contextMenu.play');
    const cardName = resolvedCard?.name?.trim();
    const normalizedTitle = title.trim();
    if (!normalizedTitle || (cardName && normalizedTitle.toLowerCase() === cardName.toLowerCase())) {
      title = playVerb;
    } else if (
      cardName &&
      normalizedTitle.toLowerCase().startsWith(cardName.toLowerCase()) &&
      /^[\s:—–-]+/.test(normalizedTitle.slice(cardName.length))
    ) {
      const remainder = normalizedTitle.slice(cardName.length).replace(/^[\s:—–-]+/, '').trim();
      title = remainder ? `${playVerb}: ${remainder}` : playVerb;
    } else if (!normalizedTitle.toLowerCase().startsWith(playVerb.toLowerCase())) {
      title = `${playVerb}: ${normalizedTitle}`;
    }
  }

  let subjectPrefix: string | null = null;
  if (
    choice.subjectId &&
    choice.subjectId !== options.hideSubjectId &&
    choice.subjectId !== options.viewerPlayerId
  ) {
    const subj = entitiesById[choice.subjectId];
    const subjCard = subj?.cardId ? cardsById[subj.cardId] : undefined;
    subjectPrefix = subjCard?.name ?? subj?.cardId ?? null;
  }

  const engineDesc =
    translateActionDescription(t, choice.descriptionI18n, choice.description)?.trim() || null;
  const engineIsGeneric = isGenericActionDescription(engineDesc, t);
  const cardSummary =
    resolvedCard?.cardText && !STANDARD_ACTION_IDS.has(choice.actionId)
      ? extractCardModeSummary(resolvedCard.cardText, effectiveDisciplines, effectiveLevel)
      : null;

  let summary: string | null = null;
  if (engineDesc && !engineIsGeneric) {
    summary = engineDesc;
  } else if (cardSummary) {
    summary = cardSummary;
  } else if (engineDesc) {
    summary = engineDesc;
  }

  if (summary && summary.trim().toLowerCase() === title.trim().toLowerCase()) {
    summary = null;
  }

  return {
    subjectPrefix,
    title,
    summary,
    disciplines: effectiveDisciplines,
    effectLevel: effectiveLevel,
    fallbackCardDisciplines: resolvedCard?.disciplines ?? null,
  };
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

export interface ActionablePhaseEntity {
  entity: ClientEntity;
  actionCount: number;
}

/**
 * Returns the CSS class list for the {@code standard_end_phase} button so each turn phase
 * renders with its own distinct semantic color.
 */
export function getEndPhaseButtonClass(phase: string | null | undefined): string {
  switch (phase?.toUpperCase()) {
    case 'UNLOCK':
      return 'end-phase-btn is-phase-unlock';
    case 'MASTER':
      return 'end-phase-btn is-phase-master';
    case 'MINION':
      return 'end-phase-btn is-phase-minion';
    case 'INFLUENCE':
      return 'end-phase-btn is-phase-influence';
    case 'DISCARD':
      return 'end-phase-btn is-phase-discard';
    default:
      return 'end-phase-btn';
  }
}

const MINION_PHASE_REGIONS: ReadonlySet<string> = new Set(['READY', 'TORPOR']);

/**
 * Collects viewer-controlled minions ({@code READY} or {@code TORPOR}) that have at least one
 * usable game action during {@code MINION} phase, ordered Ready first then Torpor.
 */
export function getActionableMinionPhaseEntities(
  entitiesById: Record<string, ClientEntity>,
  viewer: ClientPlayer | null | undefined,
  phase: string | null | undefined,
): ActionablePhaseEntity[] {
  if (!viewer || phase?.toUpperCase() !== 'MINION') {
    return [];
  }
  const results: ActionablePhaseEntity[] = [];
  for (const entity of Object.values(entitiesById)) {
    if (entity.controllerId !== viewer.id || !MINION_PHASE_REGIONS.has(entity.region)) {
      continue;
    }
    const { permanentActions, handActions } = getPermanentInPlayActions(entity, entitiesById, viewer);
    const total = permanentActions.length + handActions.length;
    if (total > 0) {
      results.push({ entity, actionCount: total });
    }
  }
  results.sort((a, b) => {
    const regionOrder = (r: string) => (r === 'READY' ? 0 : 1);
    const diff = regionOrder(a.entity.region) - regionOrder(b.entity.region);
    if (diff !== 0) {
      return diff;
    }
    return a.entity.id.localeCompare(b.entity.id);
  });
  return results;
}

/**
 * Collects viewer-controlled {@code UNCONTROLLED} crypt cards that have at least one usable
 * influence-phase game action during {@code INFLUENCE} phase.
 */
export function getActionableInfluencePhaseEntities(
  entitiesById: Record<string, ClientEntity>,
  viewer: ClientPlayer | null | undefined,
  phase: string | null | undefined,
): ActionablePhaseEntity[] {
  if (!viewer || phase?.toUpperCase() !== 'INFLUENCE') {
    return [];
  }
  const results: ActionablePhaseEntity[] = [];
  for (const entity of Object.values(entitiesById)) {
    if (entity.controllerId !== viewer.id || entity.region !== 'UNCONTROLLED') {
      continue;
    }
    const actions = getUncontrolledEntityActions(entity);
    if (actions.length > 0) {
      results.push({ entity, actionCount: actions.length });
    }
  }
  results.sort((a, b) => {
    const idxA = Number.parseInt(a.entity.attributes?.index ?? '', 10);
    const idxB = Number.parseInt(b.entity.attributes?.index ?? '', 10);
    if (Number.isFinite(idxA) && Number.isFinite(idxB) && idxA !== idxB) {
      return idxA - idxB;
    }
    return a.entity.id.localeCompare(b.entity.id);
  });
  return results;
}

const STANDARD_TARGET_VERB_KEYS: Record<string, string> = {
  standard_discard_card: 'targetAction.discard',
  standard_discard: 'targetAction.discard',
  standard_bleed: 'targetAction.bleed',
  standard_diablerie: 'targetAction.diablerize',
  standard_rescue: 'targetAction.rescue',
  standard_rescue_from_torpor: 'targetAction.rescue',
  standard_leave_torpor: 'targetAction.rescue',
};

const SPECIFIC_ACTION_DESC_TARGET_KEYS: Record<string, string> = {
  'actionDesc.action.enterCombat': 'targetAction.enterCombat',
  'actionDesc.action.bleed': 'targetAction.bleed',
  'actionDesc.action.rescue': 'targetAction.rescue',
  'actionDesc.action.equip': 'targetAction.equip',
  'actionDesc.action.employ': 'targetAction.employ',
  'actionDesc.action.recruit': 'targetAction.recruit',
};

const VAGUE_TARGET_DESC_KEYS = [
  'actionDesc.action.directed',
  'actionDesc.action.undirected',
  'actionDesc.action.political',
  'actionDesc.modifier.reaction',
  'actionDesc.modifier.actionModifier',
] as const;

const TRAILING_STEALTH_RE = /\s*\(\+\d+\s+[^)]+\)\s*$/;
const DISCIPLINE_ONLY_RE = /^(?:\[[a-z]{3}(?:\s+[a-z]{3})*\]\s*)+$/i;
const ARG_DESC_TO_VERB_RE = /^(?:choose|select)\b.+?\bto\s+([a-z][^.()]+?)(?:\s*\([^)]*\))?\.?$/i;

function capitalizeFirst(text: string): string {
  if (!text) {
    return text;
  }
  return text.charAt(0).toUpperCase() + text.slice(1);
}

function isVagueTargetDescription(text: string | null | undefined, t: TFunction): boolean {
  if (!text) {
    return true;
  }
  const normalized = text.trim().toLowerCase();
  if (!normalized || DISCIPLINE_ONLY_RE.test(normalized)) {
    return true;
  }
  for (const key of VAGUE_TARGET_DESC_KEYS) {
    const localized = t(key, { defaultValue: '' }).trim().toLowerCase();
    if (localized && normalized === localized) {
      return true;
    }
  }
  return false;
}

function resolveActionDescI18nTargetKey(prompt: ClientArgumentPrompt): string | null {
  const i18nDesc = prompt.actionDescriptionI18n;
  if (!i18nDesc) {
    return null;
  }
  if (i18nDesc.key && SPECIFIC_ACTION_DESC_TARGET_KEYS[i18nDesc.key]) {
    return SPECIFIC_ACTION_DESC_TARGET_KEYS[i18nDesc.key];
  }
  const nestedAction = i18nDesc.params?.action;
  if (
    nestedAction &&
    typeof nestedAction === 'object' &&
    'key' in nestedAction &&
    typeof nestedAction.key === 'string' &&
    SPECIFIC_ACTION_DESC_TARGET_KEYS[nestedAction.key]
  ) {
    return SPECIFIC_ACTION_DESC_TARGET_KEYS[nestedAction.key];
  }
  return null;
}

export interface TargetMenuVerbResult {
  /** Concise verb/action phrase (e.g., "Discard", "Enter combat", "Gain 1 blood", or "Target"). */
  label: string;
  /** True when a specific verb was resolved; false when falling back to generic "Target". */
  isSpecific: boolean;
}

/**
 * Resolves a descriptive action verb for the entity local target context menu, preferring explicit
 * engine overrides on {@link EntityChoiceSpec}, then standard action mappings, specific action
 * descriptions, argument prompt phrases, and finally falling back to {@code "Target"}.
 */
export function resolveTargetMenuVerb(
  prompt: ClientArgumentPrompt | null | undefined,
  cardsById: Record<string, KrcgCard>,
  t: TFunction = i18n.t,
): TargetMenuVerbResult {
  const fallback = t('table.contextMenu.target');
  if (!prompt) {
    return { label: fallback, isSpecific: false };
  }

  // 1. Authoritative override from engine ArgumentPromptSpec (EntityChoiceSpec)
  if (prompt.spec?.kind === 'ENTITY_CHOICE') {
    const override = translateActionDescription(
      t,
      prompt.spec.targetActionLabelI18n,
      prompt.spec.targetActionLabel,
    )?.trim();
    if (override) {
      return { label: override, isSpecific: true };
    }
  }

  // 2. Curated standard game action verbs
  const standardVerbKey = STANDARD_TARGET_VERB_KEYS[prompt.gameActionDefinitionId];
  if (standardVerbKey) {
    return { label: t(standardVerbKey), isSpecific: true };
  }

  // 3. Structured action description key (e.g. Enter combat, Bleed, Rescue, Equip)
  const descVerbKey = resolveActionDescI18nTargetKey(prompt);
  if (descVerbKey) {
    return { label: t(descVerbKey), isSpecific: true };
  }

  // 4. Concise non-vague action description (stripping trailing "(+N stealth)" suffix)
  const rawActionDesc = translateActionDescription(
    t,
    prompt.actionDescriptionI18n,
    prompt.actionDescription,
  )?.trim();
  const cleanedActionDesc = rawActionDesc
    ? rawActionDesc.replace(TRAILING_STEALTH_RE, '').trim()
    : '';
  if (
    cleanedActionDesc &&
    cleanedActionDesc.length <= 48 &&
    !isVagueTargetDescription(cleanedActionDesc, t)
  ) {
    return { label: cleanedActionDesc, isSpecific: true };
  }

  // 5. Explicit verb phrase in argumentDescription (e.g., "Choose a location to burn" -> "Burn")
  const argDesc = prompt.argumentDescription?.trim();
  if (argDesc) {
    const match = ARG_DESC_TO_VERB_RE.exec(argDesc);
    const extracted = match?.[1]?.trim();
    if (extracted && extracted.length <= 48) {
      return { label: capitalizeFirst(extracted), isSpecific: true };
    }
  }

  // 6. Descriptive actionName suffix (e.g. "Carfax Abbey: Gain 1 blood" -> "Gain 1 blood")
  const actionName = prompt.actionName?.trim();
  if (actionName) {
    const sourceCard = prompt.sourceCardId ? cardsById[prompt.sourceCardId] : undefined;
    const cardName = sourceCard?.name?.trim();
    if (
      cardName &&
      actionName.toLowerCase().startsWith(cardName.toLowerCase()) &&
      /^[\s:—–-]+/.test(actionName.slice(cardName.length))
    ) {
      const remainder = actionName.slice(cardName.length).replace(/^[\s:—–-]+/, '').trim();
      if (remainder && remainder.length <= 48) {
        return { label: capitalizeFirst(remainder), isSpecific: true };
      }
    }
  }

  return { label: fallback, isSpecific: false };
}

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
