import type { ClientEntity } from '../types/protocol';
import { readEntityAttr } from './tableLayout';

export const KRCG_CLAN_SVG_BASE = 'https://static.krcg.org/svg/clan';
export const KRCG_DISC_SVG_BASE = 'https://static.krcg.org/svg/disc';
export const KRCG_ICON_SVG_BASE = 'https://static.krcg.org/svg/icon';

export const DISCIPLINE_CODE_BY_NAME: Record<string, string> = {
  Animalism: 'ani',
  Auspex: 'aus',
  Celerity: 'cel',
  Dominate: 'dom',
  Fortitude: 'for',
  Obfuscate: 'obf',
  Potence: 'pot',
  Presence: 'pre',
  Protean: 'pro',
  'Blood Sorcery': 'tha',
  Thaumaturgy: 'tha',
  Oblivion: 'obl',
  Abombwe: 'abo',
  Chimerstry: 'chi',
  Daimoinon: 'dai',
  Dementation: 'dem',
  Melpominee: 'mel',
  Mytherceria: 'myt',
  Necromancy: 'nec',
  Obeah: 'obe',
  Obtenebration: 'obt',
  Quietus: 'qui',
  Sanguinus: 'san',
  Serpentis: 'ser',
  Spiritus: 'spi',
  Temporis: 'tem',
  Thanatosis: 'thn',
  Valeren: 'val',
  Vicissitude: 'vic',
  Visceratika: 'vis',
  Flight: 'fli',
  Maleficia: 'mal',
  Striga: 'str',
  Defense: 'def',
  Innocence: 'inn',
  Judgment: 'jud',
  Martyrdom: 'mar',
  Redemption: 'red',
  Vengeance: 'ven',
  Vision: 'viz',
};

const SINGLE_LEVEL_CODES = new Set(['fli', 'mal', 'str', 'def', 'inn', 'jud', 'mar', 'red', 'ven', 'viz']);

const DISCIPLINE_CODE_LOWER: Record<string, string> = Object.fromEntries(
  Object.entries(DISCIPLINE_CODE_BY_NAME).map(([name, code]) => [name.toLowerCase(), code]),
);

const DISCIPLINE_NAME_BY_CODE: Record<string, string> = {};
for (const [name, code] of Object.entries(DISCIPLINE_CODE_BY_NAME)) {
  if (!DISCIPLINE_NAME_BY_CODE[code]) {
    DISCIPLINE_NAME_BY_CODE[code] = name;
  }
}

const CARD_TYPE_ICON_SLUGS: Record<string, string> = {
  action: 'action',
  'action modifier': 'modifier',
  modifier: 'modifier',
  reaction: 'reaction',
  combat: 'combat',
  'political action': 'political',
  referendum: 'political',
  master: 'master',
  equipment: 'equipment',
  ally: 'ally',
  retainer: 'retainer',
  event: 'event',
  power: 'power',
  reflex: 'reflex',
  conviction: 'conviction',
  merged: 'merged',
};

export interface CardTypeIcon {
  label: string;
  url: string;
}

export interface EntityDisciplineIcon {
  name: string;
  code: string;
  level: 'INFERIOR' | 'SUPERIOR';
  url: string;
}

const CLAN_ICON_SLUG_ALIASES: Record<string, string> = {
  abomination: 'abominations',
  ahrimane: 'ahrimanes',
  bloodbrother: 'bloodbrothers',
  daughterofcacophony: 'daughtersofcacophony',
  followerofset: 'followersofset',
  gargoyle: 'gargoyles',
  harbingerofskulls: 'harbingersofskulls',
};

/**
 * Resolves the KRCG SVG icon URL for a VTES clan name (e.g. `Ventrue antitribu` -> `ventrueantitribu.svg`).
 */
export function resolveClanIconUrl(clan: string | null | undefined): string | null {
  if (!clan) {
    return null;
  }
  const rawSlug = clan
    .normalize('NFD')
    .replace(/[\u0300-\u036f]/g, '')
    .toLowerCase()
    .replace(/[^a-z0-9]/g, '');
  if (!rawSlug) {
    return null;
  }
  const slug = CLAN_ICON_SLUG_ALIASES[rawSlug] ?? rawSlug;
  return `${KRCG_CLAN_SVG_BASE}/${slug}.svg`;
}

/**
 * Resolves the KRCG SVG icon URL for a discipline/virtue name and evaluated level (`INFERIOR` / `SUPERIOR`).
 */
export function resolveDisciplineIconUrl(
  disciplineName: string,
  level: string | null | undefined,
): string | null {
  if (!disciplineName || !level) {
    return null;
  }
  const normalizedLevel = level.trim().toUpperCase();
  if (!normalizedLevel || normalizedLevel === 'NONE') {
    return null;
  }
  const code =
    DISCIPLINE_CODE_BY_NAME[disciplineName] ??
    DISCIPLINE_CODE_LOWER[disciplineName.trim().toLowerCase()];
  if (!code) {
    return null;
  }
  const folder =
    normalizedLevel === 'SUPERIOR' && !SINGLE_LEVEL_CODES.has(code) ? 'sup' : 'inf';
  return `${KRCG_DISC_SVG_BASE}/${folder}/${code}.svg`;
}

/**
 * Extracts all active evaluated disciplines on a {@link ClientEntity}, sorted inferior-before-superior
 * and alphabetically by trigram code.
 */
export function extractEntityDisciplines(entity: ClientEntity): EntityDisciplineIcon[] {
  const byCode = new Map<string, EntityDisciplineIcon>();
  for (const [name, code] of Object.entries(DISCIPLINE_CODE_BY_NAME)) {
    const rawLevel = readEntityAttr(entity, name);
    if (!rawLevel) {
      continue;
    }
    const normalized = rawLevel.trim().toUpperCase();
    if (normalized !== 'INFERIOR' && normalized !== 'SUPERIOR') {
      continue;
    }
    const url = resolveDisciplineIconUrl(name, normalized);
    if (!url) {
      continue;
    }
    const existing = byCode.get(code);
    if (!existing || (existing.level === 'INFERIOR' && normalized === 'SUPERIOR')) {
      byCode.set(code, {
        name,
        code,
        level: normalized,
        url,
      });
    }
  }
  return Array.from(byCode.values()).sort((a, b) => {
    if (a.level !== b.level) {
      return a.level === 'INFERIOR' ? -1 : 1;
    }
    return a.code.localeCompare(b.code);
  });
}

/**
 * Resolves a 3-letter VTES discipline/virtue code (e.g. {@code "ani"}, {@code "DOM"},
 * {@code "tha"}, {@code "fli"}) to its full human-readable name (e.g. {@code "Animalism"},
 * {@code "Dominate"}, {@code "Blood Sorcery"}, {@code "Flight"}). Returns the trimmed input
 * unchanged when already a full name or unrecognized.
 */
export function resolveDisciplineDisplayName(token: string): string {
  const trimmed = token.trim();
  if (!trimmed) {
    return '';
  }
  const lower = trimmed.toLowerCase();
  return DISCIPLINE_NAME_BY_CODE[lower] ?? trimmed;
}

/**
 * Resolves a 3-letter VTES discipline code token (lowercase for inferior, uppercase for superior,
 * e.g. {@code "dom"} or {@code "DOM"}) to its official KRCG discipline icon descriptor.
 */
export function resolveDisciplineCodeIcon(rawCode: string | null | undefined): EntityDisciplineIcon | null {
  if (!rawCode) {
    return null;
  }
  const trimmed = rawCode.trim();
  if (trimmed.length !== 3) {
    return null;
  }
  const lower = trimmed.toLowerCase();
  const name = DISCIPLINE_NAME_BY_CODE[lower];
  if (!name) {
    return null;
  }
  const isUpper = trimmed === trimmed.toUpperCase() && trimmed !== lower;
  const level: 'INFERIOR' | 'SUPERIOR' =
    isUpper && !SINGLE_LEVEL_CODES.has(lower) ? 'SUPERIOR' : 'INFERIOR';
  const folder = level === 'SUPERIOR' ? 'sup' : 'inf';
  return {
    name,
    code: lower,
    level,
    url: `${KRCG_DISC_SVG_BASE}/${folder}/${lower}.svg`,
  };
}

const DISCIPLINE_BRACKET_RE = /\[([a-zA-Z]{3})\]/g;

/**
 * Extracts all valid bracketed discipline tokens (e.g. {@code "[dom]"}, {@code "[DOM][FOR]"})
 * from a text segment as ordered KRCG discipline icons.
 */
export function extractDisciplineCodeIcons(text: string | null | undefined): EntityDisciplineIcon[] {
  if (!text) {
    return [];
  }
  const icons: EntityDisciplineIcon[] = [];
  for (const match of text.matchAll(DISCIPLINE_BRACKET_RE)) {
    const resolved = resolveDisciplineCodeIcon(match[1]);
    if (resolved) {
      icons.push(resolved);
    }
  }
  return icons;
}

/**
 * Resolves a VTES card type or {@code GameActionType} name to its KRCG SVG icon URL
 * (e.g. {@code "Action Modifier"} / {@code "MODIFIER"} -> {@code .../svg/icon/modifier.svg}).
 */
export function resolveCardTypeIconUrl(typeOrAction: string | null | undefined): string | null {
  if (!typeOrAction) {
    return null;
  }
  const slug = CARD_TYPE_ICON_SLUGS[typeOrAction.trim().toLowerCase()];
  return slug ? `${KRCG_ICON_SVG_BASE}/${slug}.svg` : null;
}

/**
 * Resolves the card-type icon(s) to display for a game log entry, preferring the logged card's
 * printed VTES type(s) (e.g. Political Action, Equipment, dual-type cards) and falling back to
 * the entry's {@code actionType} when no card types resolve.
 */
export function resolveActionLogCardTypeIcons(
  cardTypes?: readonly string[] | null,
  actionType?: string | null,
): CardTypeIcon[] {
  const icons: CardTypeIcon[] = [];
  const seenUrls = new Set<string>();

  for (const rawType of cardTypes ?? []) {
    const url = resolveCardTypeIconUrl(rawType);
    if (url && !seenUrls.has(url)) {
      seenUrls.add(url);
      icons.push({ label: rawType, url });
    }
  }

  if (icons.length === 0 && actionType) {
    const fallbackUrl = resolveCardTypeIconUrl(actionType);
    if (fallbackUrl) {
      icons.push({ label: actionType, url: fallbackUrl });
    }
  }

  return icons;
}

/**
 * Resolves the KRCG discipline SVG icon(s) highlighting the chosen play mode of a card,
 * action, or effect.
 *
 * Uses explicit chosen {@code disciplines} when present: mixed-case 3-letter codes preserve
 * each discipline's individual inferior/superior level (e.g. {@code ["dom", "FOR"]}), while
 * all-lowercase codes or full discipline names apply {@code effectLevel} when it indicates
 * superior play. When {@code disciplines} is absent/empty and an explicit {@code effectLevel}
 * is set, falls back to {@code fallbackCardDisciplines} only for single-discipline cards so
 * multi-discipline cards are never misattributed.
 */
export function resolvePlayModeDisciplineIcons(
  effectLevel?: string | null,
  disciplines?: readonly string[] | null,
  fallbackCardDisciplines?: readonly string[] | null,
): EntityDisciplineIcon[] {
  const normalizedRaw = effectLevel?.trim().toLowerCase();
  const normalizedLevel: 'INFERIOR' | 'SUPERIOR' | null =
    normalizedRaw === 'superior' || normalizedRaw === 'sup'
      ? 'SUPERIOR'
      : normalizedRaw === 'inferior' || normalizedRaw === 'inf'
        ? 'INFERIOR'
        : null;

  const cleanedDisciplines = (disciplines ?? []).map((d) => d.trim()).filter(Boolean);
  const cleanedFallback = (fallbackCardDisciplines ?? []).map((d) => d.trim()).filter(Boolean);

  const isFallback = cleanedDisciplines.length === 0;
  const rawTokens = !isFallback
    ? cleanedDisciplines
    : normalizedLevel !== null && cleanedFallback.length === 1
      ? cleanedFallback
      : [];

  if (rawTokens.length === 0) {
    return [];
  }

  const hasExplicitUppercaseCode =
    !isFallback &&
    rawTokens.some(
      (tok) =>
        tok.length === 3 &&
        DISCIPLINE_NAME_BY_CODE[tok.toLowerCase()] !== undefined &&
        tok === tok.toUpperCase() &&
        tok !== tok.toLowerCase(),
    );

  const icons: EntityDisciplineIcon[] = [];
  const seen = new Set<string>();

  for (const token of rawTokens) {
    let code: string | undefined;
    let level: 'INFERIOR' | 'SUPERIOR';

    const lower = token.toLowerCase();
    if (token.length === 3 && DISCIPLINE_NAME_BY_CODE[lower]) {
      code = lower;
      if (isFallback) {
        level = normalizedLevel === 'SUPERIOR' ? 'SUPERIOR' : 'INFERIOR';
      } else if (hasExplicitUppercaseCode) {
        const isUpper = token === token.toUpperCase() && token !== lower;
        level = isUpper ? 'SUPERIOR' : 'INFERIOR';
      } else {
        level = normalizedLevel === 'SUPERIOR' ? 'SUPERIOR' : 'INFERIOR';
      }
    } else {
      code = DISCIPLINE_CODE_BY_NAME[token] ?? DISCIPLINE_CODE_LOWER[lower];
      level = normalizedLevel === 'SUPERIOR' ? 'SUPERIOR' : 'INFERIOR';
    }

    if (!code) {
      continue;
    }
    const name = DISCIPLINE_NAME_BY_CODE[code];
    if (!name) {
      continue;
    }

    const effectiveLevel: 'INFERIOR' | 'SUPERIOR' =
      level === 'SUPERIOR' && !SINGLE_LEVEL_CODES.has(code) ? 'SUPERIOR' : 'INFERIOR';
    const dedupeKey = `${code}:${effectiveLevel}`;
    if (seen.has(dedupeKey)) {
      continue;
    }
    seen.add(dedupeKey);

    const folder = effectiveLevel === 'SUPERIOR' ? 'sup' : 'inf';
    icons.push({
      name,
      code,
      level: effectiveLevel,
      url: `${KRCG_DISC_SVG_BASE}/${folder}/${code}.svg`,
    });
  }

  return icons;
}
