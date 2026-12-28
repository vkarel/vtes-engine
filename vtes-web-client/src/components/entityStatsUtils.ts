import type { TFunction } from 'i18next';

import i18n from '../i18n';
import type { ClientEntity } from '../types/protocol';
import { isEntityLocked, readEntityAttr } from './tableLayout';
import {
  resolveCardTypeIconUrl,
  resolveDisciplineCodeIcon,
  resolvePlayModeDisciplineIcons,
  type EntityDisciplineIcon,
} from './vtesIcons';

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

export type CardTextToken =
  | { kind: 'text'; text: string }
  | { kind: 'discipline'; raw: string; icon: EntityDisciplineIcon }
  | { kind: 'symbol'; raw: string; label: string; url: string; countPrefix?: string };

export interface CardTextStyledRun {
  bold: boolean;
  tokens: CardTextToken[];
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
const CARD_TEXT_BRACKET_TOKEN_RE = /\[([^\]]+)\]/g;
const NUMBERED_CONVICTION_RE = /^(\d+)\s+conviction$/i;
const AS_ABOVE_RE = /^\s*as\s+(?:(?:\[[a-z]{3}\]\s*)?above\b|inferior\b)/i;

function formatSymbolLabel(rawInner: string): string {
  return rawInner
    .trim()
    .toLowerCase()
    .split(/\s+/)
    .map((word) => (word.length > 0 ? word[0].toUpperCase() + word.slice(1) : word))
    .join(' ');
}

const REQUIREMENT_SENTENCE_RE =
  /^(?:only usable\b|not usable\b|usable\b|requires\b|out-of-turn\b|do not replace\b|play (?:only )?when\b|a (?:vampire|minion|methuselah) can play only one\b|only one\b)/i;

const TRAIT_HEADER_SENTENCE_RE =
  /^(?:(?:unique\s+)?(?:location|master|equipment|weapon|melee weapon|mortal|ghoul|wraith|mage|mummy|demon|ally|retainer|vehicle|haven|title|discipline|archetype|hunting ground|investment|boon|bane|trophy|grail|covenant)\b|unique\b|master\b|gehenna\b|trifle\b|title\b|burn option\b|(?:[+-]\d+\s+stealth\s+)?(?:[a-z]+\s+)*action\b|political action\b)/i;

/**
 * Splits a card text line into ordered plain-text segments, KRCG discipline icon tokens
 * ({@code [dom]}, {@code [DOM]}, {@code [FLIGHT]}), and KRCG game-symbol / action-type icon
 * tokens ({@code [ACTION]}, {@code [ACTION MODIFIER]}, {@code [COMBAT]}, {@code [POLITICAL ACTION]},
 * {@code [REACTION]}, {@code [REFLEX]}, {@code [MERGED]}, {@code [1 CONVICTION]}, etc.).
 */
export function tokenizeCardTextLine(line: string): CardTextToken[] {
  if (!line) {
    return [];
  }
  const tokens: CardTextToken[] = [];
  let textStart = 0;
  let pendingText = '';

  for (const match of line.matchAll(CARD_TEXT_BRACKET_TOKEN_RE)) {
    const matchIndex = match.index ?? 0;
    const raw = match[0];
    const inner = match[1].trim();

    let resolvedToken: CardTextToken | null = null;
    if (inner === 'FLIGHT' || inner.length === 3) {
      const icon = resolveDisciplineCodeIcon(inner === 'FLIGHT' ? 'fli' : inner);
      if (icon) {
        resolvedToken = { kind: 'discipline', raw, icon };
      }
    }
    if (!resolvedToken) {
      const convictionMatch = NUMBERED_CONVICTION_RE.exec(inner);
      if (convictionMatch) {
        const url = resolveCardTypeIconUrl('conviction');
        if (url) {
          const count = convictionMatch[1];
          resolvedToken = {
            kind: 'symbol',
            raw,
            label: `${count} Conviction`,
            url,
            countPrefix: count,
          };
        }
      }
    }
    if (!resolvedToken) {
      const url = resolveCardTypeIconUrl(inner);
      if (url) {
        resolvedToken = {
          kind: 'symbol',
          raw,
          label: formatSymbolLabel(inner),
          url,
        };
      }
    }

    if (!resolvedToken) {
      continue;
    }
    pendingText += line.slice(textStart, matchIndex);
    if (pendingText.length > 0) {
      tokens.push({ kind: 'text', text: pendingText });
      pendingText = '';
    }
    tokens.push(resolvedToken);
    textStart = matchIndex + raw.length;
  }

  pendingText += line.slice(textStart);
  if (pendingText.length > 0) {
    tokens.push({ kind: 'text', text: pendingText });
  }
  return tokens;
}

function splitSentencesPreservingSpacing(line: string): string[] {
  const sentences: string[] = [];
  let start = 0;
  for (let i = 0; i < line.length; i += 1) {
    if (line[i] === '.') {
      const next = line[i + 1];
      if (next === undefined || /\s/.test(next)) {
        let end = i + 1;
        while (end < line.length && /\s/.test(line[end])) {
          end += 1;
        }
        sentences.push(line.slice(start, end));
        start = end;
        i = end - 1;
      }
    }
  }
  if (start < line.length) {
    sentences.push(line.slice(start));
  }
  return sentences;
}

/**
 * Splits the first line of card text into styled runs where leading requirement/usability clauses
 * (such as {@code "Only usable ..."}, {@code "Requires ..."}, {@code "Usable by ..."}, or
 * {@code "Out-of-turn."}) are marked {@code bold: true}, allowing short leading card-trait headers
 * (e.g. {@code "+1 stealth action."}, {@code "Unique melee weapon."}) to precede them while
 * leaving normal effect body text unbolded.
 */
export function splitFirstLineRequirementRuns(line: string): CardTextStyledRun[] {
  if (!line) {
    return [];
  }
  if (line.trimStart().startsWith('[')) {
    return [{ bold: false, tokens: tokenizeCardTextLine(line) }];
  }

  const sentences = splitSentencesPreservingSpacing(line);
  const grouped: Array<{ bold: boolean; text: string }> = [];
  let inHeader = true;

  for (const sentence of sentences) {
    const trimmed = sentence.trim();
    let bold = false;
    if (trimmed.length > 0 && inHeader) {
      if (REQUIREMENT_SENTENCE_RE.test(trimmed)) {
        bold = true;
      } else if (!TRAIT_HEADER_SENTENCE_RE.test(trimmed)) {
        inHeader = false;
      }
    }
    const prev = grouped[grouped.length - 1];
    if (prev && prev.bold === bold) {
      prev.text += sentence;
    } else {
      grouped.push({ bold, text: sentence });
    }
  }

  return grouped.map((run) => ({
    bold: run.bold,
    tokens: tokenizeCardTextLine(run.text),
  }));
}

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
