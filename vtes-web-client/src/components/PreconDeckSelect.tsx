import type { PreconstructedDeckSummary } from '../types/protocol';

/**
 * Groups preconstructed deck summaries by {@code setName} preserving encounter order.
 */
export function groupPreconsBySet(
  precons: PreconstructedDeckSummary[] | undefined,
): Array<[string, PreconstructedDeckSummary[]]> {
  if (!precons || precons.length === 0) {
    return [];
  }
  const grouped = new Map<string, PreconstructedDeckSummary[]>();
  for (const precon of precons) {
    const list = grouped.get(precon.setName);
    if (list) {
      list.push(precon);
    } else {
      grouped.set(precon.setName, [precon]);
    }
  }
  return Array.from(grouped.entries());
}

export interface PreconDeckSelectProps {
  id: string;
  value: string;
  groups: Array<[string, PreconstructedDeckSummary[]]>;
  loading: boolean;
  loadingLabel: string;
  placeholderLabel: string;
  valueField: 'vdbUrl' | 'id';
  disabledWhenLoading?: boolean;
  formatOption?: (precon: PreconstructedDeckSummary) => string;
  onChange: (value: string) => void;
}

const defaultFormatOption = (precon: PreconstructedDeckSummary): string =>
  `${precon.name} (${precon.cryptCount}C / ${precon.libraryCount}L)`;

/**
 * Shared {@code <select>} with {@code <optgroup>} sections grouped by set for preconstructed decks.
 */
export function PreconDeckSelect({
  id,
  value,
  groups,
  loading,
  loadingLabel,
  placeholderLabel,
  valueField,
  disabledWhenLoading = false,
  formatOption = defaultFormatOption,
  onChange,
}: PreconDeckSelectProps) {
  const isEmptyLoading = loading && groups.length === 0;
  return (
    <select
      id={id}
      value={value}
      disabled={disabledWhenLoading && isEmptyLoading}
      onChange={(e) => onChange(e.target.value)}
    >
      <option value="">{isEmptyLoading ? loadingLabel : placeholderLabel}</option>
      {groups.map(([setName, precons]) => (
        <optgroup key={setName} label={setName}>
          {precons.map((precon) => (
            <option key={precon.id} value={precon[valueField]}>
              {formatOption(precon)}
            </option>
          ))}
        </optgroup>
      ))}
    </select>
  );
}
