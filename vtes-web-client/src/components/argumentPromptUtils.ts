import type {
  AllocationSpec,
  ArgumentValue,
  ClientArgumentPrompt,
  ClientEntity,
  ClientPlayer,
  KrcgCard,
  NumberRangeSpec,
  ProvideGameActionArgumentCommand,
} from '../types/protocol';

export interface NumberRangeSplit {
  total: number;
  value: number;
  leftCount: number;
  rightCount: number;
  leftLabel: string;
  rightLabel: string;
  capped: boolean;
}

export interface AllocationValidation {
  valid: boolean;
  total: number;
  targetCount: number;
  remainingMin: number;
  remainingMax: number;
  reason?: string;
}

/**
 * Extracts all candidate entity UUIDs highlighted on the table canvas for an active
 * {@code ENTITY_CHOICE} or {@code ALLOCATION} prompt.
 */
export function extractPromptCandidateIds(
  prompt: ClientArgumentPrompt | null | undefined,
): Set<string> {
  const spec = prompt?.spec;
  if (!spec) {
    return new Set();
  }
  if (spec.kind === 'ENTITY_CHOICE' || spec.kind === 'ALLOCATION') {
    return new Set(spec.candidateIds);
  }
  return new Set();
}

/**
 * Computes effective per-target allocation ceiling honoring both global {@code maxPerTarget} and
 * target-specific {@code perTargetMax}.
 */
export function effectiveTargetCap(spec: AllocationSpec, targetId: string): number | null {
  const globalCap = spec.maxPerTarget ?? null;
  const specificCap = spec.perTargetMax?.[targetId] ?? null;
  if (globalCap !== null && specificCap !== null) {
    return Math.min(globalCap, specificCap);
  }
  return specificCap ?? globalCap;
}

/**
 * Filters zero-value draft entries and validates allocation totals, target counts, and per-target
 * bounds against an {@link AllocationSpec}.
 */
export function validateAllocationDraft(
  spec: AllocationSpec,
  draft: Record<string, number>,
): AllocationValidation {
  const allowed = new Set(spec.candidateIds);
  let total = 0;
  let targetCount = 0;
  let reason: string | undefined;

  for (const [targetId, rawAmount] of Object.entries(draft)) {
    const amount = Number.isFinite(rawAmount) ? Math.trunc(rawAmount) : 0;
    if (amount === 0) {
      continue;
    }
    if (!allowed.has(targetId)) {
      reason = `Invalid allocation target ${targetId}`;
      continue;
    }
    if (amount < spec.minPerTarget) {
      reason = `Minimum allocation per chosen target is ${spec.minPerTarget}`;
    }
    const cap = effectiveTargetCap(spec, targetId);
    if (cap !== null && amount > cap) {
      reason = `Maximum allocation for target is ${cap}`;
    }
    total += amount;
    targetCount += 1;
  }

  if (!reason && targetCount < spec.minTargets) {
    reason = `Select at least ${spec.minTargets} target(s)`;
  }
  if (!reason && spec.maxTargets != null && targetCount > spec.maxTargets) {
    reason = `Select at most ${spec.maxTargets} target(s)`;
  }
  if (!reason && total < spec.minTotal) {
    reason = `Allocate at least ${spec.minTotal}${spec.unit ? ` ${spec.unit}` : ''}`;
  }
  if (!reason && total > spec.maxTotal) {
    reason = `Total cannot exceed ${spec.maxTotal}${spec.unit ? ` ${spec.unit}` : ''}`;
  }

  return {
    valid: !reason,
    total,
    targetCount,
    remainingMin: Math.max(0, spec.minTotal - total),
    remainingMax: Math.max(0, spec.maxTotal - total),
    reason,
  };
}

/**
 * Resolves a human-readable display label for a candidate player, minion, or card UUID.
 */
export function resolveEntityLabel(
  entityId: string,
  playersById: Record<string, ClientPlayer>,
  entitiesById: Record<string, ClientEntity>,
  cardsById: Record<string, KrcgCard>,
): string {
  const player = playersById[entityId];
  if (player) {
    const name = player.attributes.playerName ?? player.attributes.name ?? entityId.slice(0, 8);
    const pool = player.attributes.pool ?? '0';
    return `${name} (Pool ${pool})`;
  }
  const entity = entitiesById[entityId];
  if (entity) {
    const cardName = entity.cardId ? cardsById[entity.cardId]?.name : undefined;
    const owner = entity.controllerId ? playersById[entity.controllerId] : undefined;
    const ownerName = owner?.attributes.playerName ?? owner?.attributes.name;
    const base = cardName ?? (entity.region === 'UNCONTROLLED' ? 'Uncontrolled' : entity.type);
    return ownerName ? `${base} [${entity.region}] — ${ownerName}` : `${base} [${entity.region}]`;
  }
  return entityId.slice(0, 8);
}

/**
 * Converts a structured {@link ArgumentValue} to the canonical string stored in {@code Entity.attributes}.
 */
export function toCanonicalArgumentString(argumentValue: ArgumentValue): string {
  switch (argumentValue.kind) {
    case 'NUMBER':
      return String(argumentValue.value);
    case 'ENTITIES':
      return argumentValue.entityIds.join(',');
    case 'ALLOCATION':
      return Object.entries(argumentValue.allocations)
        .filter(([, amount]) => amount > 0)
        .map(([targetId, amount]) => `${targetId}=${amount}`)
        .join(',');
    case 'OPTIONS':
      return argumentValue.values.join(',');
  }
}

/**
 * Builds a typed {@code PROVIDE_GAME_ACTION_ARGUMENT} outbound command carrying both structured
 * {@code argumentValue} and canonical string {@code value}.
 */
export function buildProvideArgumentCommand(
  gameId: string,
  playerId: string,
  prompt: ClientArgumentPrompt,
  argumentValue: ArgumentValue,
): ProvideGameActionArgumentCommand {
  return {
    type: 'PROVIDE_GAME_ACTION_ARGUMENT',
    gameId,
    playerId,
    gameActionId: prompt.gameActionId,
    argumentName: prompt.argumentName,
    value: toCanonicalArgumentString(argumentValue),
    argumentValue,
  };
}

/**
 * Returns whether an active argument prompt accepts a single entity target confirmation
 * for the given {@code entityId}.
 */
export function canConfirmSingleEntityTarget(
  prompt: ClientArgumentPrompt | null | undefined,
  entityId: string,
): boolean {
  if (!prompt?.spec || prompt.spec.kind !== 'ENTITY_CHOICE') {
    return false;
  }
  return (
    prompt.spec.minSelections === 1 &&
    prompt.spec.maxSelections === 1 &&
    prompt.spec.candidateIds.includes(entityId)
  );
}

/**
 * Computes left/right split quantities for a {@link NumberRangeSpec} configured with
 * {@code splitTotal} (e.g. Constant Revolution / The Gate of Acheron), where {@code 0} assigns
 * all {@code splitTotal} to the left side ({@code pool}) and {@code value} assigns {@code value}
 * to the right side ({@code cards}).
 */
export function computeNumberRangeSplit(
  spec: NumberRangeSpec,
  rawValue: number,
): NumberRangeSplit | null {
  if (spec.splitTotal == null) {
    return null;
  }
  const total = Math.max(spec.max, spec.splitTotal);
  const finite = Number.isFinite(rawValue) ? Math.trunc(rawValue) : spec.min;
  const clamped = Math.max(spec.min, Math.min(spec.max, finite));
  return {
    total,
    value: clamped,
    leftCount: total - clamped,
    rightCount: clamped,
    leftLabel: spec.leftLabel ?? 'pool',
    rightLabel: spec.rightLabel ?? 'cards',
    capped: spec.max < total,
  };
}
