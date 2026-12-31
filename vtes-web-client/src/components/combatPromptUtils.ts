import type { TFunction } from 'i18next';

import i18n from '../i18n';
import type {
  ChooseStrikeCommand,
  ClientCombat,
  ClientCombatPrompt,
  ClientEntity,
  ClientPreventionOption,
  ClientStrikeOption,
  KrcgCard,
  OutboundGameplayCommand,
} from '../types/protocol';

/**
 * Resolves a human-readable card/entity name for a combat source ID (weapon card entity,
 * attached permanent, or attached {@code ClientCombatEffect} ID).
 */
export function resolveCombatSourceName(
  id: string | null | undefined,
  combat: ClientCombat | null | undefined,
  entitiesById: Record<string, ClientEntity>,
  cardsById: Record<string, KrcgCard>,
): string | null {
  if (!id) {
    return null;
  }
  const entity = entitiesById[id];
  if (entity) {
    return (entity.cardId ? cardsById[entity.cardId]?.name : null) ?? entity.cardId ?? entity.type;
  }
  const effect = combat?.effects?.find((e) => e.id === id);
  if (effect) {
    return (
      (effect.cardId ? cardsById[effect.cardId]?.name : null) ??
      effect.cardId ??
      effect.definitionId
    );
  }
  return null;
}

/**
 * Returns the evaluated effective strength of {@code minionId} in {@code combat},
 * or {@code null} when combat is unavailable or the minion is not a participant.
 */
export function getCombatantStrength(
  combat: ClientCombat | null | undefined,
  minionId: string,
): number | null {
  if (!combat) {
    return null;
  }
  if (minionId === combat.actingMinionId) {
    return combat.actingStrength;
  }
  if (minionId === combat.defendingMinionId) {
    return combat.defendingStrength;
  }
  return null;
}

function humanizeIdentifier(raw: string): string {
  return raw
    .replace(/[_-]+/g, ' ')
    .trim()
    .toLowerCase()
    .replace(/\b\w/g, (char) => char.toUpperCase());
}

/**
 * Formats a human-readable button label for a {@link ClientStrikeOption}.
 */
export function formatStrikeOptionLabel(
  option: ClientStrikeOption,
  strength: number | null,
  resolveEntityName: (id: string | null | undefined) => string | null,
  t: TFunction = i18n.t,
): string {
  let baseLabel: string;
  switch (option.kind) {
    case 'HAND_STRIKE': {
      const effectiveDamage = option.damage ?? strength;
      const handBase =
        effectiveDamage !== null
          ? t('combatStrikes.handStrikeWithStrength', { strength: effectiveDamage })
          : t('combatStrikes.handStrike');
      const sourceName =
        resolveEntityName(option.sourceCardId) ??
        (option.strikeDefinitionId ? humanizeIdentifier(option.strikeDefinitionId) : null);
      baseLabel = sourceName ? `${sourceName} — ${handBase}` : handBase;
      break;
    }
    case 'WEAPON_STRIKE': {
      const weaponName = resolveEntityName(option.weaponCardId);
      baseLabel = t('combatStrikes.weaponStrike', {
        weapon: weaponName ?? t('combatStrikes.weaponFallback'),
      });
      break;
    }
    case 'NONE': {
      baseLabel = t('combatStrikes.noStrike');
      break;
    }
    case 'DODGE': {
      const dodgeBase = t('combatStrikes.dodge');
      const sourceName = resolveEntityName(option.sourceCardId);
      baseLabel = sourceName ? `${sourceName} — ${dodgeBase}` : dodgeBase;
      break;
    }
    case 'COMBAT_ENDS': {
      const combatEndsBase = t('combatStrikes.combatEnds');
      const sourceName = resolveEntityName(option.sourceCardId);
      baseLabel = sourceName ? `${sourceName} — ${combatEndsBase}` : combatEndsBase;
      break;
    }
    default: {
      const sourceName = resolveEntityName(option.sourceCardId);
      if (sourceName) {
        baseLabel = sourceName;
      } else if (option.strikeDefinitionId) {
        baseLabel = humanizeIdentifier(option.strikeDefinitionId);
      } else {
        baseLabel = humanizeIdentifier(option.kind);
      }
      break;
    }
  }

  return option.firstStrike ? `${baseLabel}${t('combatStrikes.firstStrikeSuffix')}` : baseLabel;
}

/**
 * Builds the outbound {@code CHOOSE_STRIKE} command for a selected {@link ClientStrikeOption}.
 */
export function buildChooseStrikeCommand(
  gameId: string,
  playerId: string,
  option: ClientStrikeOption,
): ChooseStrikeCommand {
  const command: ChooseStrikeCommand = {
    type: 'CHOOSE_STRIKE',
    gameId,
    playerId,
    kind: option.kind,
    firstStrike: option.firstStrike,
  };
  if (option.weaponCardId) {
    command.weaponCardId = option.weaponCardId;
  }
  if (option.sourceCardId) {
    command.sourceCardId = option.sourceCardId;
  }
  if (option.strikeDefinitionId) {
    command.strikeDefinitionId = option.strikeDefinitionId;
  }
  return command;
}

/**
 * Computes the damage prevention amount to request for {@code packetId},
 * clamped to both {@code option.maxAmount} and the packet's remaining damage.
 */
export function computePreventionAmount(
  option: ClientPreventionOption,
  packetId: number,
  combat: ClientCombat | null | undefined,
): number {
  const packet = combat?.pendingDamagePackets?.find((item) => item.packetId === packetId);
  if (!packet) {
    return option.maxAmount;
  }
  const remaining =
    typeof packet.remaining === 'number'
      ? packet.remaining
      : Math.max(1, packet.initialAmount - packet.preventedAmount);
  return Math.max(1, Math.min(option.maxAmount, remaining));
}

export type CombatPromptActionGroup = 'maneuver' | 'strike' | 'prevent' | 'press';

export interface CombatPromptActionItem {
  group: CombatPromptActionGroup;
  key: string;
  label: string;
  detail?: string;
  command: OutboundGameplayCommand;
}

export interface BuildCombatPromptActionItemsParams {
  gameId: string;
  playerId: string;
  combat: ClientCombat | null | undefined;
  combatPrompt: ClientCombatPrompt;
  strength: number | null;
  entitiesById: Record<string, ClientEntity>;
  cardsById: Record<string, KrcgCard>;
  t?: TFunction;
}

/**
 * Builds the canonical list of executable combat-prompt actions (maneuvers, strikes, damage
 * preventions, and presses including {@code EITHER} splits) shared by both {@code ActionPanel}
 * and {@code CombatOverlay}.
 */
export function buildCombatPromptActionItems(
  params: BuildCombatPromptActionItemsParams,
): CombatPromptActionItem[] {
  const {
    gameId,
    playerId,
    combat,
    combatPrompt,
    strength,
    entitiesById,
    cardsById,
    t = i18n.t,
  } = params;
  const items: CombatPromptActionItem[] = [];
  const resolveSource = (id: string | null | undefined) =>
    resolveCombatSourceName(id, combat, entitiesById, cardsById);

  combatPrompt.maneuverOptions.forEach((opt, idx) => {
    const sourceName = resolveSource(opt.sourceId) ?? 'Maneuver';
    items.push({
      group: 'maneuver',
      key: `maneuver-${opt.sourceId}-${opt.grantId}-${opt.targetRange}-${idx}`,
      label: `${sourceName} → ${opt.targetRange}${opt.mandatory ? t('actionPanel.combat.mandatory') : ''}`,
      detail: opt.usage,
      command: {
        type: 'DECLARE_MANEUVER',
        gameId,
        playerId,
        sourceId: opt.sourceId,
        grantId: opt.grantId,
        targetRange: opt.targetRange,
      },
    });
  });

  combatPrompt.strikeOptions.forEach((opt, idx) => {
    items.push({
      group: 'strike',
      key: `strike-${opt.kind}-${opt.weaponCardId ?? ''}-${opt.sourceCardId ?? ''}-${opt.strikeDefinitionId ?? ''}-${idx}`,
      label: formatStrikeOptionLabel(opt, strength, resolveSource, t),
      detail: opt.allowedRanges.join(', '),
      command: buildChooseStrikeCommand(gameId, playerId, opt),
    });
  });

  combatPrompt.preventionOptions.forEach((opt, idx) => {
    const sourceName = resolveSource(opt.sourceId) ?? 'Prevent';
    opt.targetPacketIds.forEach((packetId) => {
      const amount = computePreventionAmount(opt, packetId, combat);
      items.push({
        group: 'prevent',
        key: `prevent-${opt.sourceId}-${opt.grantId}-${packetId}-${idx}`,
        label: t('actionPanel.combat.prevent', { source: sourceName, amount, packetId }),
        detail: opt.usage,
        command: {
          type: 'PREVENT_DAMAGE',
          gameId,
          playerId,
          sourceId: opt.sourceId,
          grantId: opt.grantId,
          packetId,
          amount,
        },
      });
    });
  });

  combatPrompt.pressOptions.forEach((opt, idx) => {
    const sourceName = resolveSource(opt.sourceId) ?? 'Press';
    const directions: Array<'CONTINUE' | 'END'> =
      opt.direction === 'EITHER'
        ? ['CONTINUE', 'END']
        : [opt.direction === 'END' ? 'END' : 'CONTINUE'];
    directions.forEach((direction) => {
      items.push({
        group: 'press',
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
        command: {
          type: 'DECLARE_PRESS',
          gameId,
          playerId,
          sourceId: opt.sourceId,
          grantId: opt.grantId,
          direction,
        },
      });
    });
  });

  return items;
}
