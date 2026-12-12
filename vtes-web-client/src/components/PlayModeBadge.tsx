import { formatPlayModeBadge } from './cardInteractionUtils';
import { resolvePlayModeDisciplineIcons } from './vtesIcons';

export interface PlayModeBadgeProps {
  /** Chosen play-mode level (e.g. "inferior", "superior"), if any. */
  effectLevel?: string | null;
  /** Explicit discipline code(s) chosen for playing the card/action. */
  disciplines?: readonly string[] | null;
  /** Fallback printed card disciplines (used only for single-discipline cards when {@code disciplines} is absent). */
  fallbackCardDisciplines?: readonly string[] | null;
  /** Map of icon URLs that failed to load, used for graceful text fallback. */
  failedIconUrls: Record<string, boolean>;
  /** Callback invoked when a discipline SVG icon fails to load. */
  onIconError: (url: string) => void;
}

/**
 * Renders the chosen play mode for a card, action, or effect using official KRCG VTES
 * discipline SVG icon(s) inside a highlighted inferior/superior badge, gracefully falling back
 * to compact text when no discipline icons apply or when icon images fail to load.
 */
export function PlayModeBadge({
  effectLevel,
  disciplines,
  fallbackCardDisciplines,
  failedIconUrls,
  onIconError,
}: PlayModeBadgeProps) {
  const icons = resolvePlayModeDisciplineIcons(effectLevel, disciplines, fallbackCardDisciplines);
  const textBadge = formatPlayModeBadge(effectLevel, disciplines);

  const hasSuperior =
    textBadge?.level === 'superior' || icons.some((icon) => icon.level === 'SUPERIOR');
  const hasInferior =
    textBadge?.level === 'inferior' || icons.some((icon) => icon.level === 'INFERIOR');
  const levelClass = hasSuperior ? ' is-mode-sup' : hasInferior ? ' is-mode-inf' : '';

  if (icons.length > 0 && icons.some((icon) => !failedIconUrls[icon.url])) {
    const tooltip = icons
      .map((disc) => `${disc.name} (${disc.level === 'SUPERIOR' ? 'Superior' : 'Inferior'})`)
      .join(' + ');

    return (
      <span
        className={`overlay-play-mode-badge${levelClass}`}
        title={tooltip}
        aria-label={tooltip}
      >
        {icons.map((disc, idx) =>
          failedIconUrls[disc.url] ? (
            <span
              key={`${disc.code}-${disc.level}-${idx}`}
              className="overlay-play-mode-disc-fallback"
            >
              {disc.level === 'SUPERIOR' ? disc.code.toUpperCase() : disc.code}
            </span>
          ) : (
            <span
              key={`${disc.code}-${disc.level}-${idx}`}
              className={`overlay-play-mode-disc-chip${
                disc.level === 'SUPERIOR' ? ' is-superior' : ' is-inferior'
              }`}
              title={`${disc.name} (${disc.level === 'SUPERIOR' ? 'Superior' : 'Inferior'})`}
            >
              <img
                className="overlay-play-mode-disc-icon"
                src={disc.url}
                alt={disc.level === 'SUPERIOR' ? disc.code.toUpperCase() : disc.code}
                onError={() => onIconError(disc.url)}
              />
            </span>
          ),
        )}
      </span>
    );
  }

  if (!textBadge) {
    return null;
  }

  return <span className={`entity-stat-pill${levelClass}`}>{textBadge.label}</span>;
}
