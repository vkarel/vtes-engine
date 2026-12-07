import type { TFunction } from 'i18next';

import i18n, { translateActionDescription } from '../i18n';
import type {
  ClientChooseAction,
  ClientCombat,
  ClientCombatEffect,
  ClientCombatLogEntry,
  ClientCombatPrompt,
  ClientEntity,
  KrcgCard,
  OutboundGameplayCommand,
} from '../types/protocol';
import {
  buildChooseStrikeCommand,
  computePreventionAmount,
  formatStrikeOptionLabel,
  getCombatantStrength,
  resolveCombatSourceName,
} from './combatPromptUtils';
import { readEntityAttr } from './tableLayout';

export interface CombatantVitals {
  kind: 'blood' | 'life';
  current: string;
  capacity?: string;
}

/**
 * Resolves the combatant's blood (and optional capacity) or ally/Imbued life counter from its
 * evaluated/plain attributes.
 */
export function resolveCombatantVitals(
  entity: ClientEntity | null | undefined,
): CombatantVitals | null {
  if (!entity) {
    return null;
  }
  const blood = readEntityAttr(entity, 'blood');
  if (blood !== null) {
    const capacity = readEntityAttr(entity, 'capacity');
    return capacity !== null
      ? { kind: 'blood', current: blood, capacity }
      : { kind: 'blood', current: blood };
  }
  const life = readEntityAttr(entity, 'life');
  if (life !== null) {
    return { kind: 'life', current: life };
  }
  return null;
}

export interface CombatantActionItem {
  key: string;
  label: string;
  detail?: string | null;
  usable: boolean;
  command?: OutboundGameplayCommand;
}

function resolveEffectName(
  effect: ClientCombatEffect,
  entitiesById: Record<string, ClientEntity>,
  cardsById: Record<string, KrcgCard>,
): string {
  const sourceEntity = effect.sourceCardId ? entitiesById[effect.sourceCardId] : undefined;
  const cardId = effect.cardId ?? sourceEntity?.cardId ?? null;
  const card = cardId ? cardsById[cardId] : undefined;
  return card?.name ?? cardId ?? effect.definitionId;
}

function formatUsableGameActionLabel(
  choice: ClientChooseAction,
  entitiesById: Record<string, ClientEntity>,
  cardsById: Record<string, KrcgCard>,
  t: TFunction = i18n.t,
): string {
  if (choice.label && choice.label.trim().length > 0) {
    const desc = translateActionDescription(t, choice.descriptionI18n, choice.description);
    return desc ? `${choice.label} — ${desc}` : choice.label;
  }
  const { actionId, providerId } = choice;
  const directCard = cardsById[actionId];
  if (directCard) {
    return directCard.name;
  }
  const colonIdx = actionId.indexOf(':');
  if (colonIdx > 0 && cardsById[actionId.slice(0, colonIdx)]) {
    return `${cardsById[actionId.slice(0, colonIdx)].name} (${actionId.slice(colonIdx + 1)})`;
  }
  const providerEntity = providerId ? entitiesById[providerId] : undefined;
  const providerCard = providerEntity?.cardId ? cardsById[providerEntity.cardId] : undefined;
  if (providerCard) {
    return `${providerCard.name} (${actionId})`;
  }
  return actionId;
}

/**
 * Builds the list of combat effects and actions for a combatant, marking currently executable
 * actions as {@code usable: true} with their outbound command so the UI can highlight and
 * trigger them on click, while keeping unused attached effects visible underneath the card.
 */
export function buildCombatantActions(params: {
  minionId: string;
  gameId: string | null;
  viewerPlayerId: string | null;
  combat: ClientCombat;
  combatPrompt: ClientCombatPrompt | null | undefined;
  entitiesById: Record<string, ClientEntity>;
  cardsById: Record<string, KrcgCard>;
  t?: TFunction;
}): CombatantActionItem[] {
  const {
    minionId,
    gameId,
    viewerPlayerId,
    combat,
    combatPrompt,
    entitiesById,
    cardsById,
    t = i18n.t,
  } = params;

  const items: CombatantActionItem[] = [];
  const isPromptForMinion = Boolean(
    gameId && viewerPlayerId && combatPrompt && combatPrompt.minionId === minionId,
  );
  const strength = getCombatantStrength(combat, minionId);

  if (isPromptForMinion && combatPrompt && gameId && viewerPlayerId) {
    combatPrompt.maneuverOptions.forEach((opt, idx) => {
      const sourceName =
        resolveCombatSourceName(opt.sourceId, combat, entitiesById, cardsById) ?? 'Maneuver';
      items.push({
        key: `maneuver-${opt.sourceId}-${opt.grantId}-${opt.targetRange}-${idx}`,
        label: `${sourceName} → ${opt.targetRange}${opt.mandatory ? t('actionPanel.combat.mandatory') : ''}`,
        detail: opt.usage,
        usable: true,
        command: {
          type: 'DECLARE_MANEUVER',
          gameId,
          playerId: viewerPlayerId,
          sourceId: opt.sourceId,
          grantId: opt.grantId,
          targetRange: opt.targetRange,
        },
      });
    });

    combatPrompt.strikeOptions.forEach((opt, idx) => {
      items.push({
        key: `strike-${opt.kind}-${opt.weaponCardId ?? ''}-${opt.sourceCardId ?? ''}-${opt.strikeDefinitionId ?? ''}-${idx}`,
        label: formatStrikeOptionLabel(
          opt,
          strength,
          (id) => resolveCombatSourceName(id, combat, entitiesById, cardsById),
          t,
        ),
        detail: opt.allowedRanges.join(', '),
        usable: true,
        command: buildChooseStrikeCommand(gameId, viewerPlayerId, opt),
      });
    });

    combatPrompt.preventionOptions.forEach((opt, idx) => {
      const sourceName =
        resolveCombatSourceName(opt.sourceId, combat, entitiesById, cardsById) ?? 'Prevent';
      opt.targetPacketIds.forEach((packetId) => {
        const amount = computePreventionAmount(opt, packetId, combat);
        items.push({
          key: `prevent-${opt.sourceId}-${opt.grantId}-${packetId}-${idx}`,
          label: t('actionPanel.combat.prevent', { source: sourceName, amount, packetId }),
          detail: opt.usage,
          usable: true,
          command: {
            type: 'PREVENT_DAMAGE',
            gameId,
            playerId: viewerPlayerId,
            sourceId: opt.sourceId,
            grantId: opt.grantId,
            packetId,
            amount,
          },
        });
      });
    });

    combatPrompt.pressOptions.forEach((opt, idx) => {
      const sourceName =
        resolveCombatSourceName(opt.sourceId, combat, entitiesById, cardsById) ?? 'Press';
      const directions: Array<'CONTINUE' | 'END'> =
        opt.direction === 'EITHER'
          ? ['CONTINUE', 'END']
          : [opt.direction === 'END' ? 'END' : 'CONTINUE'];
      directions.forEach((direction) => {
        items.push({
          key: `press-${opt.sourceId}-${opt.grantId}-${direction}-${idx}`,
          label: t(
            direction === 'CONTINUE'
              ? 'actionPanel.combat.pressContinue'
              : 'actionPanel.combat.pressEnd',
            {
              source: sourceName,
              mandatory: opt.mandatory ? t('actionPanel.combat.mandatory') : '',
            },
          ),
          detail: opt.usage,
          usable: true,
          command: {
            type: 'DECLARE_PRESS',
            gameId,
            playerId: viewerPlayerId,
            sourceId: opt.sourceId,
            grantId: opt.grantId,
            direction,
          },
        });
      });
    });
  }

  const minionEntity = entitiesById[minionId];
  if (gameId && viewerPlayerId && minionEntity?.usableGameActions) {
    minionEntity.usableGameActions.forEach((choice, idx) => {
      items.push({
        key: `usable-${choice.actionId}-${choice.providerId ?? ''}-${idx}`,
        label: formatUsableGameActionLabel(choice, entitiesById, cardsById, t),
        usable: true,
        command: {
          type: 'CHOOSE_GAME_ACTION',
          gameId,
          playerId: viewerPlayerId,
          actionId: choice.actionId,
          ...(choice.subjectId ? { subjectId: choice.subjectId } : {}),
          ...(choice.providerId ? { providerId: choice.providerId } : {}),
        },
      });
    });
  }

  const unusedEffects = (combat.effects ?? []).filter(
    (eff) => eff.usesRemaining > 0 && (!eff.subjectId || eff.subjectId === minionId),
  );
  unusedEffects.forEach((eff) => {
    const label = resolveEffectName(eff, entitiesById, cardsById);
    const detailParts = [eff.effectLevel, eff.duration].filter(Boolean);
    items.push({
      key: `effect-${eff.id}`,
      label,
      detail: detailParts.length > 0 ? detailParts.join(' · ') : null,
      usable: false,
    });
  });

  return items;
}

export type CombatLogSide = 'acting' | 'defending' | 'neutral';

/**
 * Classifies a {@link ClientCombatLogEntry} as belonging to the acting combatant (left column),
 * defending combatant (right column), or neutral/shared combat transition (centered).
 */
export function resolveCombatLogSide(
  entry: ClientCombatLogEntry,
  combat: Pick<ClientCombat, 'actingMinionId' | 'defendingMinionId'>,
): CombatLogSide {
  if (!entry.actorMinionId) {
    return 'neutral';
  }
  if (entry.actorMinionId === combat.actingMinionId) {
    return 'acting';
  }
  if (entry.actorMinionId === combat.defendingMinionId) {
    return 'defending';
  }
  return 'neutral';
}

export interface CombatantEffectEntry {
  id: string;
  label: string;
  card: KrcgCard | null;
  sourceEntityId: string | null;
  effectLevel: string | null;
  duration: string;
  usesRemaining: number;
  status: 'ongoing' | 'available' | 'used';
}

/**
 * Collects every combat effect attached for {@code minionId} (ongoing unlimited effects,
 * unused limited effects, and already-consumed effects) so each combatant's side column displays
 * the complete record of cards and effects active or used by that minion.
 */
export function buildCombatantEffects(
  minionId: string,
  combat: ClientCombat,
  entitiesById: Record<string, ClientEntity>,
  cardsById: Record<string, KrcgCard>,
): CombatantEffectEntry[] {
  return (combat.effects ?? [])
    .filter((eff) => eff.subjectId === minionId)
    .sort((a, b) => a.index - b.index)
    .map((eff) => {
      const sourceEntity = eff.sourceCardId ? (entitiesById[eff.sourceCardId] ?? null) : null;
      const cardId = eff.cardId ?? sourceEntity?.cardId ?? null;
      const card = cardId ? (cardsById[cardId] ?? null) : null;
      const label = resolveEffectName(eff, entitiesById, cardsById);
      const status: CombatantEffectEntry['status'] =
        eff.usesRemaining < 0 ? 'ongoing' : eff.usesRemaining > 0 ? 'available' : 'used';
      return {
        id: eff.id,
        label,
        card,
        sourceEntityId: sourceEntity?.id ?? null,
        effectLevel: eff.effectLevel ?? null,
        duration: eff.duration,
        usesRemaining: eff.usesRemaining,
        status,
      };
    });
}
