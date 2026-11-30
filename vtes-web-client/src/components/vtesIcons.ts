import type { ClientEntity } from '../types/protocol';
import { readEntityAttr } from './tableLayout';

export const KRCG_CLAN_SVG_BASE = 'https://static.krcg.org/svg/clan';
export const KRCG_DISC_SVG_BASE = 'https://static.krcg.org/svg/disc';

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

export interface EntityDisciplineIcon {
  name: string;
  code: string;
  level: 'INFERIOR' | 'SUPERIOR';
  url: string;
}

/**
 * Resolves the KRCG SVG icon URL for a VTES clan name (e.g. `Ventrue antitribu` -> `ventrueantitribu.svg`).
 */
export function resolveClanIconUrl(clan: string | null | undefined): string | null {
  if (!clan) {
    return null;
  }
  const slug = clan
    .normalize('NFD')
    .replace(/[\u0300-\u036f]/g, '')
    .toLowerCase()
    .replace(/[^a-z0-9]/g, '');
  if (!slug) {
    return null;
  }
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
