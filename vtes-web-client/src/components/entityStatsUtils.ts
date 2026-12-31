import type { TFunction } from 'i18next';

import i18n from '../i18n';
import type { ClientEntity, ClientPlayer } from '../types/protocol';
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
  tooltip?: string;
}

export interface CorruptionCounterEntry {
  playerId: string;
  count: number;
}

export interface CorruptionCountersSummary {
  total: number;
  entries: CorruptionCounterEntry[];
}

/**
 * Parses the engine's serialized {@code corruptionCounters} attribute
 * ({@code "playerUuid:count,playerUuid2:count2"}) into a total count and per-player breakdown.
 */
export function parseCorruptionCounters(raw: string | null | undefined): CorruptionCountersSummary {
  if (!raw || raw.trim().length === 0) {
    return { total: 0, entries: [] };
  }
  const countsByPlayer = new Map<string, number>();
  for (const part of raw.split(',')) {
    const trimmed = part.trim();
    const sep = trimmed.indexOf(':');
    if (sep <= 0 || sep >= trimmed.length - 1) {
      continue;
    }
    const playerId = trimmed.slice(0, sep).trim();
    const count = Number.parseInt(trimmed.slice(sep + 1).trim(), 10);
    if (!playerId || !Number.isFinite(count) || count <= 0) {
      continue;
    }
    countsByPlayer.set(playerId, (countsByPlayer.get(playerId) ?? 0) + count);
  }
  const entries: CorruptionCounterEntry[] = [];
  let total = 0;
  for (const [playerId, count] of countsByPlayer.entries()) {
    entries.push({ playerId, count });
    total += count;
  }
  return { total, entries };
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

const SECT_DISPLAY_NAMES: Record<string, string> = {
  CAMARILLA: 'Camarilla',
  ANARCH: 'Anarch',
  SABBAT: 'Sabbat',
  INDEPENDENT: 'Independent',
  LAIBON: 'Laibon',
};

const TITLE_BASE_VOTING_POWER: Record<string, { votes: number; ballots: number }> = {
  PRIMOGEN: { votes: 1, ballots: 0 },
  BISHOP: { votes: 1, ballots: 0 },
  BARON: { votes: 2, ballots: 0 },
  PRINCE: { votes: 2, ballots: 0 },
  ARCHBISHOP: { votes: 2, ballots: 0 },
  CARDINAL: { votes: 3, ballots: 0 },
  JUSTICAR: { votes: 3, ballots: 0 },
  IMPERATOR: { votes: 3, ballots: 0 },
  INNER_CIRCLE: { votes: 4, ballots: 0 },
  REGENT: { votes: 4, ballots: 0 },
  LIAISON: { votes: 5, ballots: 0 },
  PRISCUS: { votes: 0, ballots: 1 },
  MAGAJI: { votes: 2, ballots: 0 },
  KHOLO: { votes: 2, ballots: 0 },
  VOTES_1: { votes: 1, ballots: 0 },
  VOTES_2: { votes: 2, ballots: 0 },
};

function normalizeEnumKey(raw: string): string {
  return raw
    .trim()
    .toUpperCase()
    .replace(/[\s-]+/g, '_');
}

function capitalizeFirstOnly(raw: string): string {
  const cleaned = raw.trim().replace(/_/g, ' ').replace(/\s+/g, ' ');
  if (!cleaned) {
    return '';
  }
  return cleaned[0].toUpperCase() + cleaned.slice(1).toLowerCase();
}

/**
 * Formats a VTES sect identifier (e.g. {@code CAMARILLA}) for display ({@code Camarilla}).
 */
export function formatSectLabel(raw: string): string {
  const key = normalizeEnumKey(raw);
  return SECT_DISPLAY_NAMES[key] ?? capitalizeFirstOnly(raw);
}

/**
 * Formats a VTES political title (e.g. {@code INNER_CIRCLE}, {@code ARCHBISHOP}, {@code VOTES_1})
 * with only the first letter capitalized ({@code Inner circle}, {@code Archbishop}, {@code 1 vote}).
 */
export function formatTitleLabel(raw: string, t: TFunction = i18n.t): string {
  const key = normalizeEnumKey(raw);
  if (key === 'VOTES_1') {
    return `1 ${t('actionPanel.stats.voteUnitSingular')}`;
  }
  if (key === 'VOTES_2') {
    return `2 ${t('actionPanel.stats.voteUnitPlural')}`;
  }
  return capitalizeFirstOnly(raw);
}

function formatCountWithUnit(
  amount: number,
  singularKey: string,
  pluralKey: string,
  t: TFunction,
  signed = false,
): string {
  const abs = Math.abs(amount);
  const unit = abs === 1 ? t(singularKey) : t(pluralKey);
  const prefix = signed && amount > 0 ? '+' : '';
  return `${prefix}${amount} ${unit}`;
}

function readExplanations(entity: ClientEntity, attr: string): string[] {
  const raw = entity.evaluatedAttributes?.[attr]?.explanations;
  if (!raw || raw.length === 0) {
    return [];
  }
  return raw.filter((line) => line.trim().length > 0);
}

function buildStatTooltip(lines: Array<string | null | undefined>): string | undefined {
  const cleaned = lines.filter((line): line is string => Boolean(line && line.trim().length > 0));
  return cleaned.length > 0 ? cleaned.join('\n') : undefined;
}

/**
 * Builds structured inspector stat pills for an entity, attaching descriptive tooltips and any
 * evaluated attribute explanations from {@code entity.evaluatedAttributes[attr].explanations}.
 */
export function buildEntityStats(
  entity: ClientEntity,
  t: TFunction = i18n.t,
  playersById?: Record<string, ClientPlayer>,
): EntityStatItem[] {
  const stats: EntityStatItem[] = [];

  const rawSect = readEntityAttr(entity, 'sect');
  const sect = rawSect ? formatSectLabel(rawSect) : null;
  const sectExp = rawSect ? readExplanations(entity, 'sect') : [];
  const rawTitle = readEntityAttr(entity, 'title');
  const title = rawTitle ? formatTitleLabel(rawTitle, t) : null;
  const titleExp = rawTitle ? readExplanations(entity, 'title') : [];
  const votes = readEntityAttr(entity, 'votes');
  const votesExp = readExplanations(entity, 'votes');
  const parsedVotes = votes !== null ? Number(votes) : Number.NaN;
  const extraVotes = Number.isFinite(parsedVotes) ? parsedVotes : 0;
  const ballots = readEntityAttr(entity, 'ballots');
  const ballotsExp = readExplanations(entity, 'ballots');
  const parsedBallots = ballots !== null ? Number(ballots) : Number.NaN;
  const extraBallots = Number.isFinite(parsedBallots) ? parsedBallots : 0;

  if (sect || title) {
    const city = title ? readEntityAttr(entity, 'city') : null;
    const titleText = title ? (city ? `${title} (${city})` : title) : null;
    const contestedTitle = title ? readEntityAttr(entity, 'contestedTitle') === 'true' : false;
    const titleDisplay = titleText
      ? contestedTitle
        ? t('actionPanel.stats.contestedTitle', { title: titleText })
        : titleText
      : null;
    const label = sect && titleDisplay ? `${sect} / ${titleDisplay}` : (sect ?? titleDisplay ?? '');

    const titlePower = rawTitle ? TITLE_BASE_VOTING_POWER[normalizeEnumKey(rawTitle)] ?? null : null;
    const titleTooltipLines: Array<string | null> = [];
    if (titleText) {
      let titleLine = t('actionPanel.stats.title', { value: titleText });
      if (titlePower) {
        const baseVotes = contestedTitle ? 0 : titlePower.votes;
        const baseBallots = contestedTitle ? 0 : titlePower.ballots;
        const powerParts: string[] = [];
        if (titlePower.ballots > 0) {
          powerParts.push(
            formatCountWithUnit(
              baseBallots,
              'actionPanel.stats.ballotUnitSingular',
              'actionPanel.stats.ballotUnitPlural',
              t,
            ),
          );
        } else {
          powerParts.push(
            formatCountWithUnit(
              baseVotes,
              'actionPanel.stats.voteUnitSingular',
              'actionPanel.stats.voteUnitPlural',
              t,
            ),
          );
        }
        titleLine = `${titleLine} (${powerParts.join(', ')})`;
      }
      titleTooltipLines.push(titleLine, ...titleExp);
      if (extraVotes !== 0 || votesExp.length > 0) {
        titleTooltipLines.push(
          t('actionPanel.stats.additionalVotes', {
            value: formatCountWithUnit(
              extraVotes,
              'actionPanel.stats.voteUnitSingular',
              'actionPanel.stats.voteUnitPlural',
              t,
              true,
            ),
          }),
          ...votesExp,
        );
      }
      if (extraBallots !== 0 || ballotsExp.length > 0) {
        titleTooltipLines.push(
          t('actionPanel.stats.additionalBallots', {
            value: formatCountWithUnit(
              extraBallots,
              'actionPanel.stats.ballotUnitSingular',
              'actionPanel.stats.ballotUnitPlural',
              t,
              true,
            ),
          }),
          ...ballotsExp,
        );
      }
    }

    stats.push({
      key: 'sectTitle',
      label,
      explanations: [
        ...sectExp,
        ...titleExp,
        ...(titleText ? [...votesExp, ...ballotsExp] : []),
      ],
      tooltip: buildStatTooltip([
        sect ? t('actionPanel.stats.sect', { value: sect }) : null,
        ...sectExp,
        ...titleTooltipLines,
      ]),
    });
  }

  const path = readEntityAttr(entity, 'path');
  if (path) {
    const pathExp = readExplanations(entity, 'path');
    const pathLabel = t('actionPanel.stats.path', { value: path });
    stats.push({
      key: 'path',
      label: pathLabel,
      explanations: pathExp,
      tooltip: buildStatTooltip([pathLabel, ...pathExp]),
    });
  }

  const blood = readEntityAttr(entity, 'blood');
  const bloodExp = blood !== null ? readExplanations(entity, 'blood') : [];
  const capacity = readEntityAttr(entity, 'capacity');
  const capacityExp = capacity !== null ? readExplanations(entity, 'capacity') : [];
  if (blood !== null && capacity !== null) {
    stats.push({
      key: 'bloodCapacity',
      label: t('actionPanel.stats.bloodCapacity', { blood, capacity }),
      explanations: [...bloodExp, ...capacityExp],
      tooltip: buildStatTooltip([
        t('actionPanel.stats.blood', { value: blood }),
        ...bloodExp,
        t('actionPanel.stats.cap', { value: capacity }),
        ...capacityExp,
      ]),
    });
  } else {
    if (blood !== null) {
      const bloodLabel = t('actionPanel.stats.blood', { value: blood });
      stats.push({
        key: 'blood',
        label: bloodLabel,
        explanations: bloodExp,
        tooltip: buildStatTooltip([bloodLabel, ...bloodExp]),
      });
    }
    if (capacity !== null) {
      const capLabel = t('actionPanel.stats.cap', { value: capacity });
      stats.push({
        key: 'capacity',
        label: capLabel,
        explanations: capacityExp,
        tooltip: buildStatTooltip([capLabel, ...capacityExp]),
      });
    }
  }

  const life = readEntityAttr(entity, 'life');
  if (life !== null) {
    const lifeExp = readExplanations(entity, 'life');
    const lifeLabel = t('actionPanel.stats.life', { value: life });
    stats.push({
      key: 'life',
      label: lifeLabel,
      explanations: lifeExp,
      tooltip: buildStatTooltip([lifeLabel, ...lifeExp]),
    });
  }

  const bleed = readEntityAttr(entity, 'bleedAmount');
  if (bleed !== null) {
    const bleedExp = readExplanations(entity, 'bleedAmount');
    const bleedLabel = t('actionPanel.stats.bleed', { value: bleed });
    stats.push({
      key: 'bleedAmount',
      label: bleedLabel,
      explanations: bleedExp,
      tooltip: buildStatTooltip([bleedLabel, ...bleedExp]),
    });
  }

  const strength = readEntityAttr(entity, 'strength');
  if (strength !== null) {
    const strengthExp = readExplanations(entity, 'strength');
    const strengthLabel = t('actionPanel.stats.strength', { value: strength });
    stats.push({
      key: 'strength',
      label: strengthLabel,
      explanations: strengthExp,
      tooltip: buildStatTooltip([strengthLabel, ...strengthExp]),
    });
  }

  const isNonVampireMinion = life !== null && capacity === null;
  const hunt = isNonVampireMinion ? null : readEntityAttr(entity, 'huntAmount');
  if (hunt !== null) {
    const huntExp = readExplanations(entity, 'huntAmount');
    const huntLabel = t('actionPanel.stats.hunt', { value: hunt });
    stats.push({
      key: 'huntAmount',
      label: huntLabel,
      explanations: huntExp,
      tooltip: buildStatTooltip([huntLabel, ...huntExp]),
    });
  }

  const stealth = readEntityAttr(entity, 'stealth');
  const stealthNum = stealth !== null ? Number(stealth) : Number.NaN;
  if (Number.isFinite(stealthNum) && stealthNum > 0) {
    const stealthExp = readExplanations(entity, 'stealth');
    const stealthLabel = t('actionPanel.stats.stealth', { value: stealth });
    stats.push({
      key: 'stealth',
      label: stealthLabel,
      explanations: stealthExp,
      tooltip: buildStatTooltip([stealthLabel, ...stealthExp]),
    });
  }

  const intercept = readEntityAttr(entity, 'intercept');
  const interceptNum = intercept !== null ? Number(intercept) : Number.NaN;
  if (Number.isFinite(interceptNum) && interceptNum > 0) {
    const interceptExp = readExplanations(entity, 'intercept');
    const interceptLabel = t('actionPanel.stats.intercept', { value: intercept });
    stats.push({
      key: 'intercept',
      label: interceptLabel,
      explanations: interceptExp,
      tooltip: buildStatTooltip([interceptLabel, ...interceptExp]),
    });
  }

  if (votes !== null && (votes !== '0' || votesExp.length > 0)) {
    const votesLabel = t('actionPanel.stats.votes', { value: votes });
    stats.push({
      key: 'votes',
      label: votesLabel,
      explanations: votesExp,
      tooltip: buildStatTooltip([votesLabel, ...votesExp]),
    });
  }

  if (ballots !== null && (ballots !== '0' || ballotsExp.length > 0)) {
    const ballotsLabel = t('actionPanel.stats.ballots', { value: ballots });
    stats.push({
      key: 'ballots',
      label: ballotsLabel,
      explanations: ballotsExp,
      tooltip: buildStatTooltip([ballotsLabel, ...ballotsExp]),
    });
  }

  const corruption = parseCorruptionCounters(readEntityAttr(entity, 'corruptionCounters'));
  if (corruption.total > 0) {
    const corruptionExp = readExplanations(entity, 'corruptionCounters');
    const corruptionLabel = t('actionPanel.stats.corruption', { value: corruption.total });
    const perPlayerLines = corruption.entries.map(({ playerId, count }) => {
      const playerName = playersById?.[playerId]?.attributes?.name ?? playerId.slice(0, 8);
      return `${playerName}: ${count}`;
    });
    stats.push({
      key: 'corruptionCounters',
      label: corruptionLabel,
      explanations: corruptionExp,
      tooltip: buildStatTooltip([corruptionLabel, ...perPlayerLines, ...corruptionExp]),
    });
  }

  if (readEntityAttr(entity, 'merged') === 'true') {
    const mergedExp = readExplanations(entity, 'merged');
    const mergedLabel = t('actionPanel.stats.merged');
    stats.push({
      key: 'merged',
      label: mergedLabel,
      explanations: mergedExp,
      tooltip: buildStatTooltip([t('actionPanel.stats.mergedTooltip'), ...mergedExp]),
    });
  }

  if (isEntityLocked(entity)) {
    const lockedExp = readExplanations(entity, 'locked');
    const lockedLabel = t('actionPanel.stats.locked');
    stats.push({
      key: 'locked',
      label: lockedLabel,
      explanations: lockedExp,
      tooltip: buildStatTooltip([lockedLabel, ...lockedExp]),
    });
  }

  return stats;
}
