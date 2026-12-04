import type { TFunction } from 'i18next';

import i18n, { translateActionDescription } from '../i18n';
import type {
  ClientChooseAction,
  ClientEntity,
  ClientPlayer,
  KrcgCard,
} from '../types/protocol';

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
