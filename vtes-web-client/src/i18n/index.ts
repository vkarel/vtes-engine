import i18next, { type TFunction } from 'i18next';
import { initReactI18next } from 'react-i18next';

import { loadPersistedSettings } from '../store/settingsSlice';
import type { ClientLocalizedText } from '../types/protocol';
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
 * Translates an {@link ActionState} enum code (e.g., {@code SELECT_BLOCKERS}) with raw-code fallback.
 */
export function translateActionState(t: TFunction, state: string | null | undefined): string {
  if (!state) {
    return '-';
  }
  const normalized = state.toUpperCase();
  return t(`actionStates.${normalized}`, { defaultValue: state });
}

/**
 * Translates a {@link GameActionState} enum code (e.g., {@code CANCEL_WINDOW}, {@code GATHERING_ARGUMENTS})
 * with raw-code fallback.
 */
export function translateGameActionState(t: TFunction, state: string | null | undefined): string {
  if (!state) {
    return '-';
  }
  const normalized = state.toUpperCase();
  return t(`gameActionStates.${normalized}`, { defaultValue: state });
}

/**
 * Translates a {@link ReferendumState} enum code (e.g., {@code PRE_POLLING}, {@code POLLING},
 * {@code POST_POLLING} / {@code POST_REFERENDUM}) with raw-code fallback.
 */
export function translateReferendumState(t: TFunction, state: string | null | undefined): string {
  if (!state) {
    return '-';
  }
  const normalized = state.toUpperCase();
  return t(`referendumStates.${normalized}`, { defaultValue: state });
}

/**
 * Translates a {@link CombatStep} enum code (e.g., {@code DETERMINE_RANGE}, {@code CHOOSE_STRIKES})
 * with raw-code fallback.
 */
export function translateCombatStep(t: TFunction, step: string | null | undefined): string {
  if (!step) {
    return '-';
  }
  const normalized = step.toUpperCase();
  return t(`combatSteps.${normalized}`, { defaultValue: step });
}

/**
 * Translates a {@link CombatRange} enum code ({@code CLOSE} / {@code LONG}) with raw-code fallback.
 */
export function translateCombatRange(t: TFunction, range: string | null | undefined): string {
  if (!range) {
    return '-';
  }
  const normalized = range.toUpperCase();
  return t(`combatRanges.${normalized}`, { defaultValue: range });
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

/**
 * Recursively resolves a structured {@link ClientLocalizedText} descriptor using {@code t},
 * falling back to {@code fallback} when a key has no translation.
 */
export function translateLocalizedText(
  t: TFunction,
  text: ClientLocalizedText | null | undefined,
): string | null {
  if (!text) {
    return null;
  }
  if (text.parts && text.parts.length > 0) {
    const translatedParts = text.parts
      .map((part) => translateLocalizedText(t, part))
      .filter((part): part is string => part !== null && part.length > 0);
    if (translatedParts.length > 0) {
      return translatedParts.join(text.separator ?? ', ');
    }
  }
  if (text.key) {
    const resolvedParams: Record<string, string | number | boolean> = {};
    if (text.params) {
      for (const [paramKey, paramValue] of Object.entries(text.params)) {
        if (paramValue !== null && typeof paramValue === 'object') {
          const nested = translateLocalizedText(t, paramValue);
          if (nested !== null) {
            resolvedParams[paramKey] = nested;
          }
        } else {
          resolvedParams[paramKey] = paramValue;
        }
      }
    }
    return t(text.key, {
      ...resolvedParams,
      defaultValue: text.fallback ?? text.key,
    });
  }
  return text.fallback ?? null;
}

/**
 * Translates an action description using its structured {@link ClientLocalizedText} when present,
 * falling back to the plain {@code fallbackDescription} string.
 */
export function translateActionDescription(
  t: TFunction,
  i18nText: ClientLocalizedText | null | undefined,
  fallbackDescription: string | null | undefined,
): string | null {
  const translated = translateLocalizedText(t, i18nText);
  if (translated && translated.trim().length > 0) {
    return translated;
  }
  if (fallbackDescription && fallbackDescription.trim().length > 0) {
    return fallbackDescription;
  }
  return null;
}

export default i18next;
