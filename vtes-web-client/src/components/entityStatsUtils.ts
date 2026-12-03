import type { TFunction } from 'i18next';

import i18n from '../i18n';
import type { ClientEntity } from '../types/protocol';
import { isEntityLocked, readEntityAttr } from './tableLayout';

export interface EntityStatItem {
  key: string;
  label: string;
  explanations: string[];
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

  const hunt = readEntityAttr(entity, 'huntAmount');
  const huntExp = readExplanations(entity, 'huntAmount');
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
