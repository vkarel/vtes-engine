import { useTranslation } from 'react-i18next';

import { useAppSelector } from '../store';

/**
 * Compact summary table displayed above the Game Action Log showing active players,
 * their current pool, Victory Points, and who controls The Edge.
 */
export function PlayersSummaryPanel() {
  const { t } = useTranslation();
  const game = useAppSelector((state) => state.game.game);
  const playerOrder = useAppSelector((state) => state.game.playerOrder);
  const playersById = useAppSelector((state) => state.game.playersById);
  const viewerPlayerId = useAppSelector((state) => state.game.viewerPlayerId);

  if (playerOrder.length === 0) {
    return null;
  }

  const activePlayerId = game?.activePlayerId ?? null;
  const edgeHolderId = game?.attributes?.edgeHolder ?? null;
  const winnerId = game?.attributes?.winner ?? null;

  return (
    <section className="panel-section">
      <h3>{t('playersSummary.title')}</h3>
      <div className="players-summary-list">
        {playerOrder.map((playerId) => {
          const player = playersById[playerId];
          if (!player) {
            return null;
          }
          const name = player.attributes?.name ?? playerId.slice(0, 8);
          const pool = player.attributes?.pool ?? '0';
          const vp = player.attributes?.victoryPoints ?? '0';
          const isOusted = player.attributes?.ousted === 'true';
          const isActive = activePlayerId === playerId;
          const hasEdge = edgeHolderId === playerId;
          const isWinner = winnerId === playerId;
          const isSelf = viewerPlayerId === playerId;

          return (
            <div
              key={playerId}
              className={`players-summary-row${isOusted ? ' is-ousted' : ''}${isActive ? ' is-active' : ''}`}
            >
              <div className="players-summary-name">
                <span>
                  {name}
                  {isSelf ? ` (${t('playersSummary.you')})` : ''}
                </span>
                {isActive && !isOusted && (
                  <span className="entity-stat-pill">{t('playersSummary.active')}</span>
                )}
                {hasEdge && (
                  <span className="entity-stat-pill players-edge-pill">
                    {t('playersSummary.edge')}
                  </span>
                )}
                {isWinner && (
                  <span className="entity-stat-pill players-winner-pill">
                    {t('playersSummary.winner')}
                  </span>
                )}
                {isOusted && (
                  <span className="entity-stat-pill players-ousted-pill">
                    {t('playersSummary.ousted')}
                  </span>
                )}
              </div>
              <div className="players-summary-stats">
                <span className="players-stat-chip">
                  {t('playersSummary.pool', { pool })}
                </span>
                <span className="players-stat-chip">
                  {t('playersSummary.vp', { vp })}
                </span>
              </div>
            </div>
          );
        })}
      </div>
    </section>
  );
}
