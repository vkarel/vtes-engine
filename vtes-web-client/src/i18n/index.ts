import i18next, { type TFunction } from 'i18next';
import { initReactI18next } from 'react-i18next';

import { loadPersistedSettings } from '../store/settingsSlice';
import cs from './locales/cs.json';
import en from './locales/en.json';

const initialLanguage = loadPersistedSettings().language;

void i18next.use(initReactI18next).init({
  resources: {
    en: { translation: en },
    cs: { translation: cs },
  },
  lng: initialLanguage,
  fallbackLng: 'en',
  interpolation: {
    escapeValue: false,
  },
});

/**
 * Translates a turn phase enum code (e.g., {@code MINION}) with raw-code fallback.
 */
export function translatePhase(t: TFunction, phase: string | null | undefined): string {
  if (!phase) {
    return '-';
  }
  const normalized = phase.toUpperCase();
  return t(`phases.${normalized}`, { defaultValue: phase });
}

/**
 * Translates a table region enum code (e.g., {@code TORPOR}) with raw-code fallback.
 */
export function translateRegion(t: TFunction, region: string): string {
  return t(`regions.${region}`, { defaultValue: region });
}

/**
 * Translates a standard game action identifier with optional fallback label.
 */
export function translateGameAction(
  t: TFunction,
  actionId: string,
  fallbackName?: string | null,
): string {
  return t(`standardActions.${actionId}`, {
    defaultValue: fallbackName || actionId,
  });
}

/**
 * Translates a prompt unit key (e.g., {@code pool}, {@code transfers}) with raw-unit fallback.
 */
export function translateUnit(t: TFunction, unit: string | null | undefined): string {
  if (!unit) {
    return '';
  }
  return t(`units.${unit}`, { defaultValue: unit });
}

/**
 * Resolves an argument prompt label by checking {@code arguments.byAction.<actionDefId>.<argName>}
 * first, then {@code arguments.generic.<argName>}, falling back to {@code argumentName}.
 */
export function translateArgumentLabel(
  t: TFunction,
  gameActionDefinitionId: string | null | undefined,
  argumentName: string,
): string {
  const generic = t(`arguments.generic.${argumentName}`, { defaultValue: argumentName });
  if (!gameActionDefinitionId) {
    return generic;
  }
  return t(`arguments.byAction.${gameActionDefinitionId}.${argumentName}`, {
    defaultValue: generic,
  });
}

/**
 * Translates an {@link EntityType} enum code with raw-code fallback.
 */
export function translateEntityType(t: TFunction, entityType: string): string {
  return t(`entityTypes.${entityType}`, { defaultValue: entityType });
}

/**
 * Translates an {@link OptionDomain} enum code with raw-code fallback.
 */
export function translateOptionDomain(t: TFunction, domain: string): string {
  return t(`optionDomains.${domain}`, { defaultValue: domain });
}

/**
 * Translates an option choice label under {@code options.<domain>.<value>} with
 * {@code fallbackLabel} fallback.
 */
export function translateOptionLabel(
  t: TFunction,
  domain: string,
  value: string,
  fallbackLabel: string,
): string {
  return t(`options.${domain}.${value}`, { defaultValue: fallbackLabel });
}

export default i18next;
