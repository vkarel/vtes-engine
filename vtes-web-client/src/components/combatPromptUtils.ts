import type { TFunction } from 'i18next';

import i18n from '../i18n';
import type {
  ChooseStrikeCommand,
  ClientCombat,
  ClientEntity,
  ClientPreventionOption,
  ClientStrikeOption,
  KrcgCard,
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
