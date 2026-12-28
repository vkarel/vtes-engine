import type { TFunction } from 'i18next';

import i18n from '../i18n';
import type {
  ClientCombat,
  ClientCombatEffect,
  ClientCombatLogEntry,
  ClientCombatPrompt,
  ClientDamagePacket,
  ClientEntity,
  ClientPreventionOption,
  KrcgCard,
  OutboundGameplayCommand,
} from '../types/protocol';
import {
  buildActionMenuChoiceDisplay,
  packDuplicateHandCardActions,
} from './cardInteractionUtils';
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
  disciplines?: string[] | null;
  effectLevel?: string | null;
  fallbackCardDisciplines?: readonly string[] | null;
  copyCount?: number;
  hoverEntityId?: string | null;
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
    const packedChoices = packDuplicateHandCardActions(minionEntity.usableGameActions, entitiesById);
    packedChoices.forEach(({ choice, count }, idx) => {
      const display = buildActionMenuChoiceDisplay(choice, {
        entitiesById,
        cardsById,
        hideSubjectId: minionId,
        viewerPlayerId,
        t,
      });
      const label = display.subjectPrefix
        ? `${display.subjectPrefix}: ${display.title}`
        : display.title;
      items.push({
        key: `usable-${choice.actionId}-${choice.providerId ?? ''}-${idx}`,
        label,
        detail: display.summary,
        usable: true,
        disciplines: display.disciplines,
        effectLevel: display.effectLevel,
        fallbackCardDisciplines: display.fallbackCardDisciplines,
        copyCount: count,
        hoverEntityId: choice.providerId ?? choice.subjectId ?? null,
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
  disciplines: string[] | null;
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
        disciplines: eff.disciplines ?? null,
        duration: eff.duration,
        usesRemaining: eff.usesRemaining,
        status,
      };
    });
}

const PREVENT_ALL_THRESHOLD = 999_999;

export interface PreventionSummaryItem {
  key: string;
  option: ClientPreventionOption;
  sourceName: string;
  remainingLabel: string;
  isPreventAll: boolean;
  detail: string;
}

export type DamageSquareKind = 'normal' | 'aggravated' | 'prevented';

export interface DamageSquareItem {
  key: string;
  packetId: number;
  squareIndex: number;
  kind: DamageSquareKind;
  originalType: 'NORMAL' | 'AGGRAVATED';
  tooltip: string;
  preventable: boolean;
  preventCommand?: OutboundGameplayCommand;
}

export interface DamagePacketGroup {
  packetId: number;
  targetMinionId: string;
  targetLabel: string | null;
  sourceLabel: string;
  sourceKindLabel: string;
  damageType: 'NORMAL' | 'AGGRAVATED';
  initialAmount: number;
  preventedAmount: number;
  remaining: number;
  squares: DamageSquareItem[];
}

export function preventionOptionKey(opt: ClientPreventionOption): string {
  return `${opt.sourceId}:${opt.grantId}`;
}

function translateDamageSourceKind(sourceKind: string, t: TFunction): string {
  switch (sourceKind.toUpperCase()) {
    case 'MINION':
    case 'MINION_STRIKE':
      return t('contextOverlay.combat.damageSourceMinion');
    case 'RETAINER':
      return t('contextOverlay.combat.damageSourceRetainer');
    case 'CARD':
    case 'ENVIRONMENTAL':
      return t('contextOverlay.combat.damageSourceCard');
    default:
      return sourceKind;
  }
}

function translateDamageTypeLabel(
  damageType: 'NORMAL' | 'AGGRAVATED',
  prevented: boolean,
  t: TFunction,
): string {
  if (prevented) {
    return damageType === 'AGGRAVATED'
      ? t('contextOverlay.combat.damagePreventedAggravated')
      : t('contextOverlay.combat.damagePreventedNormal');
  }
  return damageType === 'AGGRAVATED'
    ? t('contextOverlay.combat.damageAggravated')
    : t('contextOverlay.combat.damageNormal');
}

function formatPreventionScopeDetail(opt: ClientPreventionOption, t: TFunction): string {
  const parts: string[] = [];
  const types = (opt.allowedTypes ?? []).map((dt) => dt.toUpperCase());
  const allowsNormal = types.includes('NORMAL');
  const allowsAgg = types.includes('AGGRAVATED');
  if (allowsNormal && allowsAgg) {
    parts.push(t('contextOverlay.combat.preventScopeAllTypes'));
  } else if (allowsAgg) {
    parts.push(t('contextOverlay.combat.preventScopeAggravatedOnly'));
  } else if (allowsNormal) {
    parts.push(t('contextOverlay.combat.preventScopeNormalOnly'));
  }
  const sources = (opt.allowedSources ?? []).map((s) => s.toUpperCase());
  if (sources.length > 0 && sources.length < 3) {
    parts.push(sources.map((s) => translateDamageSourceKind(s, t)).join(' / '));
  }
  return parts.join(' · ');
}

/**
 * Resolves a human-readable source name for a {@link ClientDamagePacket} from its
 * {@code sourceCardId} or {@code sourceEntityId}.
 */
export function resolveDamagePacketSourceName(
  packet: ClientDamagePacket,
  combat: ClientCombat,
  entitiesById: Record<string, ClientEntity>,
  cardsById: Record<string, KrcgCard>,
  t: TFunction = i18n.t,
): string {
  if (packet.sourceCardId && cardsById[packet.sourceCardId]?.name) {
    return cardsById[packet.sourceCardId].name;
  }
  const resolved = resolveCombatSourceName(packet.sourceEntityId, combat, entitiesById, cardsById);
  if (resolved) {
    return resolved;
  }
  return packet.sourceCardId ?? t('contextOverlay.unknown');
}

/**
 * Collects all pending damage packets belonging to a combatant's side (the combatant itself
 * plus any attached permanents/retainers receiving damage).
 */
export function collectSideDamagePackets(
  minionId: string,
  combat: ClientCombat,
  entitiesById: Record<string, ClientEntity>,
): ClientDamagePacket[] {
  const packets = combat.pendingDamagePackets ?? [];
  return packets.filter((pkt) => {
    if (pkt.targetMinionId === minionId) {
      return true;
    }
    const targetEntity = entitiesById[pkt.targetMinionId];
    return readEntityAttr(targetEntity, 'attachedTo') === minionId;
  });
}

/**
 * Builds viewer-facing summaries for every damage prevention option currently usable by
 * {@code minionId} during {@code DAMAGE_RESOLUTION}.
 */
export function buildPreventionSummaries(params: {
  minionId: string;
  combat: ClientCombat;
  combatPrompt: ClientCombatPrompt | null | undefined;
  entitiesById: Record<string, ClientEntity>;
  cardsById: Record<string, KrcgCard>;
  t?: TFunction;
}): PreventionSummaryItem[] {
  const { minionId, combat, combatPrompt, entitiesById, cardsById, t = i18n.t } = params;
  if (!combatPrompt || combatPrompt.minionId !== minionId || combatPrompt.preventionOptions.length === 0) {
    return [];
  }
  return combatPrompt.preventionOptions.map((option) => {
    const sourceName =
      resolveCombatSourceName(option.sourceId, combat, entitiesById, cardsById) ??
      t('contextOverlay.combat.preventDefaultSource');
    const isPreventAll = option.maxAmount >= PREVENT_ALL_THRESHOLD;
    const remainingLabel = isPreventAll
      ? t('contextOverlay.combat.preventAllRemaining')
      : t('contextOverlay.combat.preventAmountRemaining', { count: option.maxAmount });
    return {
      key: preventionOptionKey(option),
      option,
      sourceName,
      remainingLabel,
      isPreventAll,
      detail: formatPreventionScopeDetail(option, t),
    };
  });
}

/**
 * Builds visual damage-packet groups where each 1 point of damage is represented by a square
 * (red for normal, black for aggravated, blue for prevented), with explanatory tooltips and
 * interactive click-to-prevent commands when an active prevention option covers that packet.
 */
export function buildDamagePacketGroups(params: {
  minionId: string;
  packets: ClientDamagePacket[];
  gameId: string | null;
  viewerPlayerId: string | null;
  combat: ClientCombat;
  activePrevention: PreventionSummaryItem | null;
  entitiesById: Record<string, ClientEntity>;
  cardsById: Record<string, KrcgCard>;
  t?: TFunction;
}): DamagePacketGroup[] {
  const {
    minionId,
    packets,
    gameId,
    viewerPlayerId,
    combat,
    activePrevention,
    entitiesById,
    cardsById,
    t = i18n.t,
  } = params;

  const eligiblePacketIds = new Set(activePrevention?.option.targetPacketIds ?? []);
  const canSendPrevent = Boolean(gameId && viewerPlayerId && activePrevention);

  return packets.map((pkt) => {
    const damageType: 'NORMAL' | 'AGGRAVATED' =
      pkt.damageType.toUpperCase() === 'AGGRAVATED' ? 'AGGRAVATED' : 'NORMAL';
    const sourceLabel = resolveDamagePacketSourceName(pkt, combat, entitiesById, cardsById, t);
    const sourceKindLabel = translateDamageSourceKind(pkt.sourceKind, t);

    let targetLabel: string | null = null;
    if (pkt.targetMinionId !== minionId) {
      const targetEntity = entitiesById[pkt.targetMinionId];
      const targetCard = targetEntity?.cardId ? cardsById[targetEntity.cardId] : undefined;
      targetLabel = targetCard?.name ?? targetEntity?.cardId ?? pkt.targetMinionId.slice(0, 8);
    }

    const packetPreventable =
      canSendPrevent && pkt.remaining > 0 && eligiblePacketIds.has(pkt.packetId);
    const squares: DamageSquareItem[] = [];

    for (let i = 0; i < pkt.initialAmount; i += 1) {
      const isPrevented = i >= pkt.remaining;
      const kind: DamageSquareKind = isPrevented
        ? 'prevented'
        : damageType === 'AGGRAVATED'
          ? 'aggravated'
          : 'normal';
      const damageLabel = translateDamageTypeLabel(damageType, isPrevented, t);
      const baseTooltip = targetLabel
        ? t('contextOverlay.combat.damageSquareTooltipTarget', {
            damageLabel,
            source: sourceLabel,
            sourceKind: sourceKindLabel,
            target: targetLabel,
          })
        : t('contextOverlay.combat.damageSquareTooltip', {
            damageLabel,
            source: sourceLabel,
            sourceKind: sourceKindLabel,
          });
      const preventable = !isPrevented && packetPreventable;
      const tooltip =
        preventable && activePrevention
          ? `${baseTooltip} · ${t('contextOverlay.combat.damageSquareClickHint', {
              source: activePrevention.sourceName,
            })}`
          : baseTooltip;

      squares.push({
        key: `pkt-${pkt.packetId}-sq-${i}`,
        packetId: pkt.packetId,
        squareIndex: i,
        kind,
        originalType: damageType,
        tooltip,
        preventable,
        preventCommand:
          preventable && gameId && viewerPlayerId && activePrevention
            ? {
                type: 'PREVENT_DAMAGE',
                gameId,
                playerId: viewerPlayerId,
                sourceId: activePrevention.option.sourceId,
                grantId: activePrevention.option.grantId,
                packetId: pkt.packetId,
                amount: 1,
              }
            : undefined,
      });
    }

    return {
      packetId: pkt.packetId,
      targetMinionId: pkt.targetMinionId,
      targetLabel,
      sourceLabel,
      sourceKindLabel,
      damageType,
      initialAmount: pkt.initialAmount,
      preventedAmount: pkt.preventedAmount,
      remaining: pkt.remaining,
      squares,
    };
  });
}
