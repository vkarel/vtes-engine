import type { TFunction } from 'i18next';

import i18n from '../i18n';
import type { ClientEntity } from '../types/protocol';
import { isEntityLocked, readEntityAttr } from './tableLayout';
import { resolvePlayModeDisciplineIcons } from './vtesIcons';

export interface EntityStatItem {
  key: string;
  label: string;
  explanations: string[];
}

export interface PixiEffectLevelBadge {
  label: string;
  isSuperior: boolean;
}

export type CardTextLineTier = 'active' | 'inactive' | 'neutral';

export interface CardTextLineSegment {
  text: string;
  tier: CardTextLineTier;
}

/**
 * Parses comma-separated {@code effectDisciplines} stored on an entity (e.g. multi-discipline
 * allies, retainers, or permanents).
 */
export function parseEntityEffectDisciplines(entity: ClientEntity): string[] {
  const raw = readEntityAttr(entity, 'effectDisciplines');
  if (!raw) {
    return [];
  }
  return raw
    .split(',')
    .map((token) => token.trim())
    .filter(Boolean);
}

/**
 * Formats a compact discipline/level badge for PixiJS table tiles (e.g. {@code NEC} / {@code nec},
 * or {@code SUP} / {@code INF} fallback) when an entity has an explicit {@code effectLevel}.
 */
export function formatPixiEffectLevelBadge(
  entity: ClientEntity,
  fallbackCardDisciplines?: readonly string[] | null,
): PixiEffectLevelBadge | null {
  const rawLevel = readEntityAttr(entity, 'effectLevel')?.trim().toLowerCase();
  if (rawLevel !== 'superior' && rawLevel !== 'sup' && rawLevel !== 'inferior' && rawLevel !== 'inf') {
    return null;
  }
  const isSuperior = rawLevel === 'superior' || rawLevel === 'sup';
  const explicitDiscs = parseEntityEffectDisciplines(entity);
  const icons = resolvePlayModeDisciplineIcons(rawLevel, explicitDiscs, fallbackCardDisciplines);
  if (icons.length > 0) {
    const label = icons
      .map((icon) => (icon.level === 'SUPERIOR' ? icon.code.toUpperCase() : icon.code.toLowerCase()))
      .join('/');
    return { label, isSuperior };
  }
  return { label: isSuperior ? 'SUP' : 'INF', isSuperior };
}

const LEADING_DISC_TAG_RE = /^(?:\[[a-zA-Z]{3}\]\s*)+/;
const SINGLE_DISC_TAG_RE = /\[([a-zA-Z]{3})\]/g;
const AS_ABOVE_RE = /^\s*as\s+(?:(?:\[[a-z]{3}\]\s*)?above\b|inferior\b)/i;

/**
 * Splits KRCG card text into lines annotated with whether each discipline-leveled tier is
 * {@code active}, {@code inactive}, or {@code neutral} for an entity recruited/played at
 * {@code effectLevel}. Shared base lines remain {@code neutral}, and when a superior line
 * builds on the inferior tier ("As above..."), the inferior line stays {@code active}.
 */
export function splitCardTextByEffectLevel(
  cardText: string,
  effectLevel: string | null | undefined,
): CardTextLineSegment[] {
  const lines = cardText.split('\n');
  const normalized = effectLevel?.trim().toLowerCase();
  const isSuperior = normalized === 'superior' || normalized === 'sup';
  const isInferior = normalized === 'inferior' || normalized === 'inf';
  if (!isSuperior && !isInferior) {
    return lines.map((text) => ({ text, tier: 'neutral' }));
  }

  const lineKinds = lines.map((line) => {
    const match = LEADING_DISC_TAG_RE.exec(line.trimStart());
    if (!match) {
      return { kind: 'neutral' as const, body: line };
    }
    const tags = Array.from(match[0].matchAll(SINGLE_DISC_TAG_RE), (m) => m[1]);
    const hasUpper = tags.some((tag) => tag === tag.toUpperCase() && tag !== tag.toLowerCase());
    const hasLower = tags.some((tag) => tag === tag.toLowerCase() && tag !== tag.toUpperCase());
    const body = line.trimStart().slice(match[0].length);
    if (hasUpper && !hasLower) {
      return { kind: 'superior' as const, body };
    }
    if (hasLower && !hasUpper) {
      return { kind: 'inferior' as const, body };
    }
    return { kind: 'neutral' as const, body };
  });

  const superiorInheritsInferior =
    isSuperior &&
    lineKinds.some((entry) => entry.kind === 'superior' && AS_ABOVE_RE.test(entry.body));

  return lines.map((text, idx) => {
    const { kind } = lineKinds[idx];
    if (kind === 'neutral') {
      return { text, tier: 'neutral' };
    }
    if (isSuperior) {
      if (kind === 'superior' || superiorInheritsInferior) {
        return { text, tier: 'active' };
      }
      return { text, tier: 'inactive' };
    }
    return { text, tier: kind === 'inferior' ? 'active' : 'inactive' };
  });
}

function readExplanations(entity: ClientEntity, attr: string): string[] {
  const raw = entity.evaluatedAttributes?.[attr]?.explanations;
  if (!raw || raw.length === 0) {
    return [];
  }
  return raw.filter((line) => line.trim().length > 0);
}

/**
 * Builds structured inspector stat pills for an entity, attaching any evaluated attribute
 * explanations from {@code entity.evaluatedAttributes[attr].explanations} for hover tooltips.
 */
export function buildEntityStats(entity: ClientEntity, t: TFunction = i18n.t): EntityStatItem[] {
  const stats: EntityStatItem[] = [];

  const sect = readEntityAttr(entity, 'sect');
  if (sect) {
    stats.push({
      key: 'sect',
      label: t('actionPanel.stats.sect', { value: sect }),
      explanations: readExplanations(entity, 'sect'),
    });
  }

  const path = readEntityAttr(entity, 'path');
  if (path) {
    stats.push({
      key: 'path',
      label: t('actionPanel.stats.path', { value: path }),
      explanations: readExplanations(entity, 'path'),
    });
  }

  const blood = readEntityAttr(entity, 'blood');
  if (blood !== null) {
    stats.push({
      key: 'blood',
      label: t('actionPanel.stats.blood', { value: blood }),
      explanations: readExplanations(entity, 'blood'),
    });
  }

  const capacity = readEntityAttr(entity, 'capacity');
  if (capacity !== null) {
    stats.push({
      key: 'capacity',
      label: t('actionPanel.stats.cap', { value: capacity }),
      explanations: readExplanations(entity, 'capacity'),
    });
  }

  const life = readEntityAttr(entity, 'life');
  if (life !== null) {
    stats.push({
      key: 'life',
      label: t('actionPanel.stats.life', { value: life }),
      explanations: readExplanations(entity, 'life'),
    });
  }

  const bleed = readEntityAttr(entity, 'bleedAmount');
  const bleedExp = readExplanations(entity, 'bleedAmount');
  if (bleed !== null && (bleed !== '1' || bleedExp.length > 0 || entity.region === 'READY')) {
    stats.push({
      key: 'bleedAmount',
      label: t('actionPanel.stats.bleed', { value: bleed }),
      explanations: bleedExp,
    });
  }

  const stealth = readEntityAttr(entity, 'stealth');
  const stealthExp = readExplanations(entity, 'stealth');
  if (stealth !== null && (stealth !== '0' || stealthExp.length > 0)) {
    stats.push({
      key: 'stealth',
      label: t('actionPanel.stats.stealth', { value: stealth }),
      explanations: stealthExp,
    });
  }

  const intercept = readEntityAttr(entity, 'intercept');
  const interceptExp = readExplanations(entity, 'intercept');
  if (intercept !== null && (intercept !== '0' || interceptExp.length > 0)) {
    stats.push({
      key: 'intercept',
      label: t('actionPanel.stats.intercept', { value: intercept }),
      explanations: interceptExp,
    });
  }

  const strength = readEntityAttr(entity, 'strength');
  const strengthExp = readExplanations(entity, 'strength');
  if (strength !== null && (strength !== '1' || strengthExp.length > 0)) {
    stats.push({
      key: 'strength',
      label: t('actionPanel.stats.strength', { value: strength }),
      explanations: strengthExp,
    });
  }

  const isNonVampireMinion = life !== null && capacity === null;
  const hunt = isNonVampireMinion ? null : readEntityAttr(entity, 'huntAmount');
  const huntExp = isNonVampireMinion ? [] : readExplanations(entity, 'huntAmount');
  if (hunt !== null && (hunt !== '1' || huntExp.length > 0)) {
    stats.push({
      key: 'huntAmount',
      label: t('actionPanel.stats.hunt', { value: hunt }),
      explanations: huntExp,
    });
  }

  const votes = readEntityAttr(entity, 'votes');
  const votesExp = readExplanations(entity, 'votes');
  if (votes !== null && (votes !== '0' || votesExp.length > 0)) {
    stats.push({
      key: 'votes',
      label: t('actionPanel.stats.votes', { value: votes }),
      explanations: votesExp,
    });
  }

  const title = readEntityAttr(entity, 'title');
  if (title) {
    const city = readEntityAttr(entity, 'city');
    const titleText = city ? `${title} (${city})` : title;
    const contestedTitle = readEntityAttr(entity, 'contestedTitle') === 'true';
    stats.push({
      key: 'title',
      label: contestedTitle ? t('actionPanel.stats.contestedTitle', { title: titleText }) : titleText,
      explanations: readExplanations(entity, 'title'),
    });
  }

  if (isEntityLocked(entity)) {
    stats.push({
      key: 'locked',
      label: t('actionPanel.stats.locked'),
      explanations: readExplanations(entity, 'locked'),
    });
  }

  return stats;
}
