import type {
  ClientActionEffect,
  ClientChooseAction,
  ClientCombatEffect,
  ClientEntity,
  ClientPlayer,
  KrcgCard,
  OutboundGameplayCommand,
} from '../types/protocol';

/**
 * Resolves a human-readable player name from {@code playersById} (checking {@code name} and
 * {@code playerName} attributes), falling back to the first 8 characters of the UUID.
 */
export function resolvePlayerName(
  playerId: string | null | undefined,
  playersById: Record<string, ClientPlayer>,
): string | null {
  if (!playerId) {
    return null;
  }
  const attrs = playersById[playerId]?.attributes;
  const candidate = attrs?.name?.trim() || attrs?.playerName?.trim();
  return candidate && candidate.length > 0 ? candidate : playerId.slice(0, 8);
}

/**
 * Resolves an entity ID into its {@link ClientEntity}, {@link KrcgCard} metadata (if any),
 * and human-readable label.
 */
export function resolveEntityCard(
  entityId: string | null | undefined,
  entitiesById: Record<string, ClientEntity>,
  cardsById: Record<string, KrcgCard>,
): { entity: ClientEntity | null; card: KrcgCard | null; label: string | null } {
  if (!entityId) {
    return { entity: null, card: null, label: null };
  }
  const entity = entitiesById[entityId] ?? null;
  const card = entity?.cardId ? (cardsById[entity.cardId] ?? null) : null;
  const label = card?.name ?? entity?.cardId ?? entity?.type ?? null;
  return { entity, card, label };
}

/**
 * Resolves an entity ID into its display label (KRCG card name, card ID, or entity type).
 */
export function resolveEntityName(
  entityId: string | null | undefined,
  entitiesById: Record<string, ClientEntity>,
  cardsById: Record<string, KrcgCard>,
): string | null {
  return resolveEntityCard(entityId, entitiesById, cardsById).label;
}

/**
 * Resolves an action or combat effect into its backing card/entity and display label.
 */
export function resolveEffectLabel(
  effect: ClientActionEffect | ClientCombatEffect,
  entitiesById: Record<string, ClientEntity>,
  cardsById: Record<string, KrcgCard>,
): { card: KrcgCard | null; entity: ClientEntity | null; label: string } {
  const sourceEntity = effect.sourceCardId ? (entitiesById[effect.sourceCardId] ?? null) : null;
  const cardId = effect.cardId ?? sourceEntity?.cardId ?? null;
  const card = cardId ? (cardsById[cardId] ?? null) : null;
  const fallbackId =
    'actionEffectDefinitionId' in effect ? effect.actionEffectDefinitionId : effect.definitionId;
  const label = card?.name ?? cardId ?? fallbackId;
  return { card, entity: sourceEntity, label };
}

/**
 * Builds a {@code CHOOSE_GAME_ACTION} outbound WebSocket command from a {@link ClientChooseAction}.
 */
export function buildChooseGameActionCommand(
  gameId: string,
  playerId: string,
  choice: ClientChooseAction,
): OutboundGameplayCommand {
  return {
    type: 'CHOOSE_GAME_ACTION',
    gameId,
    playerId,
    actionId: choice.actionId,
    ...(choice.subjectId ? { subjectId: choice.subjectId } : {}),
    ...(choice.providerId ? { providerId: choice.providerId } : {}),
  };
}
