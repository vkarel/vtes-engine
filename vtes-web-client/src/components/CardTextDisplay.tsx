import {
  splitCardTextByEffectLevel,
  splitFirstLineRequirementRuns,
  tokenizeCardTextLine,
  type CardTextToken,
} from './entityStatsUtils';

export interface CardTextDisplayProps {
  /** Printed or localized KRCG card text to render. */
  cardText: string;
  /** Optional active play-mode level ({@code "inferior"} or {@code "superior"}) for tier highlighting. */
  effectLevel?: string | null;
  /** Optional container CSS class name (defaults to {@code "card-text"}). */
  className?: string;
  /** Map of icon URLs that failed to load, used for graceful raw-token text fallback. */
  failedIconUrls: Record<string, boolean>;
  /** Callback invoked when a discipline SVG icon fails to load. */
  onIconError: (url: string) => void;
}

/**
 * Renders KRCG card text line-by-line with inline VTES discipline SVG icons replacing bracketed
 * discipline mentions (e.g. {@code [dom]}, {@code [DOM]}, {@code [FLIGHT]}), bold formatting for
 * leading requirement/usability clauses on the first line, and optional active/inactive tier
 * emphasis when {@code effectLevel} is specified.
 */
export function CardTextDisplay({
  cardText,
  effectLevel,
  className = 'card-text',
  failedIconUrls,
  onIconError,
}: CardTextDisplayProps) {
  const lines = splitCardTextByEffectLevel(cardText, effectLevel);

  const renderTokens = (tokens: CardTextToken[], keyPrefix: string) =>
    tokens.map((token, tIdx) => {
      if (token.kind === 'text') {
        return <span key={`${keyPrefix}-t-${tIdx}`}>{token.text}</span>;
      }
      if (token.kind === 'symbol') {
        if (failedIconUrls[token.url]) {
          return <span key={`${keyPrefix}-sf-${tIdx}`}>{token.raw}</span>;
        }
        return (
          <span
            key={`${keyPrefix}-s-${tIdx}`}
            className="card-text-symbol-chip"
            title={token.label}
          >
            {token.countPrefix && (
              <span className="card-text-symbol-count">{token.countPrefix}</span>
            )}
            <img
              className="card-text-disc-icon"
              src={token.url}
              alt={token.raw}
              onError={() => onIconError(token.url)}
            />
          </span>
        );
      }
      if (failedIconUrls[token.icon.url]) {
        return <span key={`${keyPrefix}-f-${tIdx}`}>{token.raw}</span>;
      }
      const levelLabel = token.icon.level === 'SUPERIOR' ? 'Superior' : 'Inferior';
      const tooltip = `${token.icon.name} (${levelLabel})`;
      return (
        <span
          key={`${keyPrefix}-d-${token.icon.code}-${tIdx}`}
          className={`card-text-disc-chip${
            token.icon.level === 'SUPERIOR' ? ' is-superior' : ' is-inferior'
          }`}
          title={tooltip}
        >
          <img
            className="card-text-disc-icon"
            src={token.icon.url}
            alt={token.raw}
            onError={() => onIconError(token.icon.url)}
          />
        </span>
      );
    });

  return (
    <div className={className}>
      {lines.map((line, lineIdx) => {
        const tierClass =
          line.tier === 'active'
            ? ' is-tier-active'
            : line.tier === 'inactive'
              ? ' is-tier-inactive'
              : '';
        if (!line.text) {
          return (
            <div key={lineIdx} className={`card-text-line${tierClass}`}>
              {'\u00A0'}
            </div>
          );
        }
        const runs =
          lineIdx === 0
            ? splitFirstLineRequirementRuns(line.text)
            : [{ bold: false, tokens: tokenizeCardTextLine(line.text) }];

        return (
          <div key={lineIdx} className={`card-text-line${tierClass}`}>
            {runs.map((run, runIdx) =>
              run.bold ? (
                <strong key={`r-${runIdx}`} className="card-text-requirement-lead">
                  {renderTokens(run.tokens, `l${lineIdx}-r${runIdx}`)}
                </strong>
              ) : (
                <span key={`r-${runIdx}`}>
                  {renderTokens(run.tokens, `l${lineIdx}-r${runIdx}`)}
                </span>
              ),
            )}
          </div>
        );
      })}
    </div>
  );
}
