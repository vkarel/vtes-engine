import { useMemo } from 'react';
import { useTranslation } from 'react-i18next';

import { useAppSelector } from '../store';
import {
  buildPlayersCircleLayout,
  PLAYERS_CIRCLE_CX,
  PLAYERS_CIRCLE_CY,
  PLAYERS_CIRCLE_RADIUS,
  PLAYERS_CIRCLE_VIEWBOX_H,
  PLAYERS_CIRCLE_VIEWBOX_W,
} from './playersSummaryUtils';

/**
 * Circular seating diagram displayed in the sidebar showing active players evenly spaced
 * along the predator-to-prey ring with directional prey arrows, pool totals, VP stars,
 * and Edge / active-turn indicators.
 */
export function PlayersSummaryPanel() {
  const { t } = useTranslation();
  const game = useAppSelector((state) => state.game.game);
  const playerOrder = useAppSelector((state) => state.game.playerOrder);
  const playersById = useAppSelector((state) => state.game.playersById);
  const viewerPlayerId = useAppSelector((state) => state.game.viewerPlayerId);

  const layout = useMemo(
    () => buildPlayersCircleLayout(playerOrder, playersById, viewerPlayerId),
    [playerOrder, playersById, viewerPlayerId],
  );

  if (playerOrder.length === 0) {
    return null;
  }

  const activePlayerId = game?.activePlayerId ?? null;
  const edgeHolderId = game?.attributes?.edgeHolder ?? null;
  const winnerId = game?.attributes?.winner ?? null;

  return (
    <section className="panel-section">
      <h3>{t('playersSummary.title')}</h3>
      {layout.activeNodes.length > 0 && (
        <div className="players-circle-stage">
          <svg
            className="players-circle-svg"
            viewBox={`0 0 ${PLAYERS_CIRCLE_VIEWBOX_W} ${PLAYERS_CIRCLE_VIEWBOX_H}`}
            aria-hidden="true"
          >
            <circle
              className="players-circle-ring"
              cx={PLAYERS_CIRCLE_CX}
              cy={PLAYERS_CIRCLE_CY}
              r={PLAYERS_CIRCLE_RADIUS}
            />
            {layout.arrows.map((arrow) => (
              <polygon
                key={arrow.key}
                className="players-circle-arrow"
                points="-9,-7 10,0 -9,7 -4,0"
                transform={`translate(${arrow.x.toFixed(2)}, ${arrow.y.toFixed(2)}) rotate(${arrow.rotationDeg.toFixed(2)})`}
              />
            ))}
          </svg>

          {layout.activeNodes.map((node) => {
            const isActive = activePlayerId === node.id;
            const hasEdge = edgeHolderId === node.id;
            const isWinner = winnerId === node.id;
            const isSelf = viewerPlayerId === node.id;
            const preyName = node.preyId ? playersById[node.preyId]?.attributes?.name : null;

            const tooltipLines = [
              `${node.name}${isSelf ? ` (${t('playersSummary.you')})` : ''}`,
              t('playersSummary.pool', { pool: node.pool }),
              t('playersSummary.vp', { vp: node.vp }),
              isActive ? t('playersSummary.active') : null,
              hasEdge ? t('playersSummary.edge') : null,
              isWinner ? t('playersSummary.winner') : null,
              preyName ? `→ ${preyName}` : null,
            ].filter(Boolean);

            return (
              <div
                key={node.id}
                className={`players-circle-node${isActive ? ' is-active' : ''}${isSelf ? ' is-self' : ''}${isWinner ? ' is-winner' : ''}`}
                style={{
                  left: `${node.leftPct.toFixed(2)}%`,
                  top: `${node.topPct.toFixed(2)}%`,
                }}
                title={tooltipLines.join('\n')}
              >
                <div className="players-circle-node-line">
                  <span className="players-circle-node-label">
                    {node.name} ({node.pool})
                  </span>
                  {hasEdge && (
                    <img
                      src={`${import.meta.env.BASE_URL}edge-token.svg`}
                      alt={t('playersSummary.edge')}
                      className="players-edge-icon"
                    />
                  )}
                </div>
                {node.vpStars && (
                  <div
                    className="players-circle-stars"
                    aria-label={t('playersSummary.vp', { vp: node.vp })}
                  >
                    {node.vpStars}
                  </div>
                )}
              </div>
            );
          })}
        </div>
      )}

      {layout.oustedPlayers.length > 0 && (
        <div className="players-ousted-footer">
          <span className="entity-stat-pill players-ousted-pill">
            {t('playersSummary.ousted')}
          </span>
          {layout.oustedPlayers.map((ousted) => (
            <span
              key={ousted.id}
              className="players-ousted-item"
              title={`${ousted.name} — ${t('playersSummary.vp', { vp: ousted.vp })}`}
            >
              {ousted.name}
              {ousted.vpStars ? ` ${ousted.vpStars}` : ''}
            </span>
          ))}
        </div>
      )}
    </section>
  );
}
