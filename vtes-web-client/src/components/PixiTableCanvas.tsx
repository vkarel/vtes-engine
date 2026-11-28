import { useEffect, useMemo, useRef, useState } from 'react';
import { Application, Container, Graphics, Sprite, Text, Texture } from 'pixi.js';

import { useAppDispatch, useAppSelector } from '../store';
import { selectEntity } from '../store/gameSlice';
import type { ClientEntity, KrcgCard } from '../types/protocol';
import { extractPromptCandidateIds } from './argumentPromptUtils';
import { getCachedCardTexture, loadCardTexture } from './cardTextureCache';
import {
  computeCardRowPositions,
  groupTableByPlayer,
  isEntityLocked,
  readEntityAttr,
  readPlayerName,
} from './tableLayout';

const CARD_W = 92;
const CARD_H = 128;
const CARD_GAP = 10;
const SEAT_PAD = 12;
const ZONE_DIVIDER_GAP = 14;

const STATE_BADGE_REGIONS = new Set<string>([
  'TORPOR',
  'UNCONTROLLED',
  'CONTESTED',
  'INCAPACITATED',
  'AS_IS_PLAYED',
]);

function drawBadgePill(
  parent: Container,
  label: string,
  x: number,
  y: number,
  bgColor: number,
  textColor: string,
  borderColor: number,
): number {
  const pillText = new Text({
    text: label,
    style: {
      fill: textColor,
      fontSize: 8.5,
      fontWeight: 'bold',
      fontFamily: 'monospace',
    },
  });
  const pillW = Math.min(CARD_W - 8, Math.ceil(pillText.width) + 8);
  const pillH = 14;

  const pillBg = new Graphics();
  pillBg
    .roundRect(x, y, pillW, pillH, 3)
    .fill({ color: bgColor, alpha: 0.9 })
    .stroke({ width: 1, color: borderColor });
  parent.addChild(pillBg);

  pillText.x = x + 4;
  pillText.y = y + 2;
  parent.addChild(pillText);
  return pillW;
}

export function PixiTableCanvas() {
  const dispatch = useAppDispatch();
  const containerRef = useRef<HTMLDivElement | null>(null);
  const appRef = useRef<Application | null>(null);
  const [textureRevision, setTextureRevision] = useState(0);
  const [appReady, setAppReady] = useState(false);
  const [hoveredEntityId, setHoveredEntityId] = useState<string | null>(null);

  const game = useAppSelector((state) => state.game.game);
  const playerOrder = useAppSelector((state) => state.game.playerOrder);
  const playersById = useAppSelector((state) => state.game.playersById);
  const entitiesById = useAppSelector((state) => state.game.entitiesById);
  const viewerPlayerId = useAppSelector((state) => state.game.viewerPlayerId);
  const selectedEntityId = useAppSelector((state) => state.game.selectedEntityId);
  const argumentPrompt = useAppSelector((state) => state.game.prompts?.argumentPrompt);
  const connectionStatus = useAppSelector((state) => state.game.connectionStatus);
  const cardsById = useAppSelector((state) => state.cards.cardsById);

  const candidateIds = useMemo(
    () => extractPromptCandidateIds(argumentPrompt),
    [argumentPrompt],
  );

  const tableProjection = useMemo(
    () => groupTableByPlayer(playerOrder, playersById, entitiesById, viewerPlayerId),
    [playerOrder, playersById, entitiesById, viewerPlayerId],
  );

  const hoveredEntity = hoveredEntityId ? (entitiesById[hoveredEntityId] ?? null) : null;
  const hoveredCard =
    hoveredEntity?.cardId ? (cardsById[hoveredEntity.cardId] ?? null) : null;
  const hoveredBlood = hoveredEntity ? readEntityAttr(hoveredEntity, 'blood') : null;

  // StrictMode-safe PixiJS v8 lifecycle initialization & cleanup
  useEffect(() => {
    const host = containerRef.current;
    if (!host) {
      return;
    }

    let cancelled = false;
    let initialized = false;
    const app = new Application();

    void app
      .init({
        resizeTo: host,
        background: '#110e16',
        antialias: true,
        autoDensity: true,
      })
      .then(() => {
        initialized = true;
        if (cancelled) {
          app.destroy(true, { children: true });
          return;
        }
        host.replaceChildren(app.canvas);
        appRef.current = app;
        setAppReady(true);
      });

    return () => {
      cancelled = true;
      setAppReady(false);
      if (initialized) {
        appRef.current = null;
        app.destroy(true, { children: true });
      }
    };
  }, []);

  // Re-render PixiJS scene whenever game state, selection, candidates, or KRCG textures update
  useEffect(() => {
    const app = appRef.current;
    if (!app || !appReady) {
      return;
    }

    let cancelled = false;
    const requestedUrls = new Set<string>();

    const requestTexture = (url: string): Texture | null => {
      const cached = getCachedCardTexture(url);
      if (cached) {
        return cached;
      }
      if (!requestedUrls.has(url)) {
        requestedUrls.add(url);
        void loadCardTexture(url).then((loaded) => {
          if (!cancelled && loaded) {
            setTextureRevision((n) => n + 1);
          }
        });
      }
      return null;
    };

    const drawCardTile = (
      parent: Container,
      entity: ClientEntity,
      x: number,
      y: number,
      krcgCard: KrcgCard | undefined,
    ): void => {
      const tile = new Container();
      tile.x = x;
      tile.y = y;
      tile.eventMode = 'static';
      tile.cursor = 'pointer';
      tile.on('pointertap', () => {
        dispatch(selectEntity(entity.id));
      });
      tile.on('pointerover', () => {
        setHoveredEntityId(entity.id);
      });
      tile.on('pointerout', () => {
        setHoveredEntityId((prev) => (prev === entity.id ? null : prev));
      });

      const locked = isEntityLocked(entity);
      const selected = selectedEntityId === entity.id;
      const isCandidate = candidateIds.has(entity.id);
      const inTorpor = entity.region === 'TORPOR';
      const faceDown = !entity.cardId;

      if (locked) {
        tile.alpha = 0.72;
        tile.rotation = 0.08;
      }

      const bg = new Graphics();
      bg.roundRect(0, 0, CARD_W, CARD_H, 6)
        .fill(faceDown ? 0x261d2e : inTorpor ? 0x351822 : 0x211a2c)
        .stroke({
          width: selected || isCandidate ? 2.5 : 1.5,
          color: selected
            ? 0xd4a84f
            : isCandidate
              ? 0x38d9a9
              : inTorpor
                ? 0xb83244
                : 0x514366,
        });
      tile.addChild(bg);

      const texture = !faceDown && krcgCard?.url ? requestTexture(krcgCard.url) : null;
      if (faceDown) {
        const cardBack = new Graphics();
        cardBack
          .roundRect(8, 8, CARD_W - 16, CARD_H - 16, 4)
          .fill(0x2d1726)
          .stroke({ width: 1.5, color: 0x7c3e58 });
        tile.addChild(cardBack);

        const backLabel = new Text({
          text: 'CRYPT',
          style: {
            fill: '#d9b8c8',
            fontSize: 11,
            fontWeight: 'bold',
            fontFamily: 'system-ui, sans-serif',
            letterSpacing: 1.5,
          },
        });
        backLabel.anchor.set(0.5);
        backLabel.x = CARD_W / 2;
        backLabel.y = CARD_H / 2;
        tile.addChild(backLabel);
      } else if (texture) {
        const mask = new Graphics();
        mask.roundRect(3, 3, CARD_W - 6, CARD_H - 6, 4).fill(0xffffff);
        tile.addChild(mask);

        const sprite = new Sprite(texture);
        sprite.x = 3;
        sprite.y = 3;
        sprite.width = CARD_W - 6;
        sprite.height = CARD_H - 6;
        sprite.mask = mask;
        tile.addChild(sprite);
      } else {
        const label = krcgCard?.name ?? entity.cardId ?? entity.type;
        const cardTitle = new Text({
          text: label,
          style: {
            fill: '#e6ddf0',
            fontSize: 11,
            fontFamily: 'system-ui, sans-serif',
            wordWrap: true,
            wordWrapWidth: CARD_W - 12,
          },
        });
        cardTitle.x = 6;
        cardTitle.y = 8;
        tile.addChild(cardTitle);

        const regionBadge = new Text({
          text: entity.region,
          style: {
            fill: inTorpor ? '#ff7c8c' : '#9c8db2',
            fontSize: 9,
            fontFamily: 'monospace',
          },
        });
        regionBadge.x = 6;
        regionBadge.y = CARD_H - 18;
        tile.addChild(regionBadge);
      }

      // Overlay state pills on top of card artwork
      let nextBadgeY = CARD_H - 18;
      if (locked) {
        drawBadgePill(tile, 'LOCKED', 4, nextBadgeY, 0x16101d, '#ffd982', 0xd4a84f);
        nextBadgeY -= 16;
      }
      if (STATE_BADGE_REGIONS.has(entity.region) && (texture || faceDown)) {
        const stateBg = inTorpor ? 0x5c1824 : 0x191322;
        const stateBorder = inTorpor ? 0xd9485f : 0x6f5a8c;
        const stateText = inTorpor ? '#ffd5dc' : '#dcd2ea';
        drawBadgePill(tile, entity.region, 4, nextBadgeY, stateBg, stateText, stateBorder);
      }

      // Top-right counter badge (blood/capacity or life)
      const blood = readEntityAttr(entity, 'blood');
      const bloodVal = blood !== null ? Number.parseInt(blood, 10) : Number.NaN;
      const capacity = readEntityAttr(entity, 'capacity');
      const capacityVal = capacity !== null ? Number.parseInt(capacity, 10) : Number.NaN;
      const life = readEntityAttr(entity, 'life');
      const lifeVal = life !== null ? Number.parseInt(life, 10) : Number.NaN;

      const isOwnUncontrolled =
        entity.region === 'UNCONTROLLED' &&
        Boolean(viewerPlayerId && entity.controllerId === viewerPlayerId);

      if (
        isOwnUncontrolled &&
        !Number.isNaN(bloodVal) &&
        bloodVal > 0 &&
        !Number.isNaN(capacityVal)
      ) {
        const label = `${bloodVal}/${capacityVal}`;
        const pillText = new Text({
          text: label,
          style: { fill: '#ffffff', fontSize: 10, fontWeight: 'bold', fontFamily: 'sans-serif' },
        });
        const pillW = Math.max(28, Math.ceil(pillText.width) + 10);
        const pillBg = new Graphics();
        pillBg
          .roundRect(CARD_W - pillW - 4, 4, pillW, 18, 9)
          .fill(0xb83244)
          .stroke({ width: 1, color: 0xf4e8d1 });
        tile.addChild(pillBg);
        pillText.anchor.set(0.5);
        pillText.x = CARD_W - pillW / 2 - 4;
        pillText.y = 13;
        tile.addChild(pillText);
      } else if (!Number.isNaN(bloodVal) && bloodVal > 0) {
        const badge = new Graphics();
        badge.circle(CARD_W - 13, 13, 10).fill(0xb83244).stroke({ width: 1, color: 0xf4e8d1 });
        tile.addChild(badge);

        const bloodText = new Text({
          text: String(bloodVal),
          style: { fill: '#ffffff', fontSize: 11, fontWeight: 'bold', fontFamily: 'sans-serif' },
        });
        bloodText.anchor.set(0.5);
        bloodText.x = CARD_W - 13;
        bloodText.y = 13;
        tile.addChild(bloodText);
      } else if (!Number.isNaN(lifeVal) && lifeVal > 0) {
        const badge = new Graphics();
        badge.circle(CARD_W - 13, 13, 10).fill(0x1c7c7d).stroke({ width: 1, color: 0xd9f7f7 });
        tile.addChild(badge);

        const lifeText = new Text({
          text: String(lifeVal),
          style: { fill: '#ffffff', fontSize: 11, fontWeight: 'bold', fontFamily: 'sans-serif' },
        });
        lifeText.anchor.set(0.5);
        lifeText.x = CARD_W - 13;
        lifeText.y = 13;
        tile.addChild(lifeText);
      }

      parent.addChild(tile);
    };

    app.stage.removeChildren();
    const width = Math.max(app.renderer.width, 640);
    const height = Math.max(app.renderer.height, 480);

    if (!game || tableProjection.seats.length === 0) {
      const promptText = new Text({
        text:
          connectionStatus === 'connected'
            ? 'Connected — awaiting GAME_STATE snapshot...'
            : 'Enter WebSocket URL, Player UUID, and Game UUID above to connect.',
        style: {
          fill: '#b5a8c9',
          fontSize: 15,
          fontFamily: 'system-ui, sans-serif',
        },
      });
      promptText.anchor.set(0.5);
      promptText.x = width / 2;
      promptText.y = height / 2;
      app.stage.addChild(promptText);
      return () => {
        cancelled = true;
      };
    }

    const handDockH = CARD_H + 42;
    const seatsAreaH = Math.max(220, height - handDockH - 16);
    const seatCount = tableProjection.seats.length;
    const rowHeight = Math.max(176, Math.floor((seatsAreaH - 12 * (seatCount + 1)) / seatCount));

    tableProjection.seats.forEach((seat, idx) => {
      const seatY = 12 + idx * (rowHeight + 10);
      const seatW = width - 24;
      const isActive = game.activePlayerId === seat.player.id;
      const hasImpulse = game.impulsePlayerId === seat.player.id;
      const isCandidatePlayer = candidateIds.has(seat.player.id);
      const isSelectedPlayer = selectedEntityId === seat.player.id;

      const seatContainer = new Container();
      seatContainer.x = 12;
      seatContainer.y = seatY;

      const seatBox = new Graphics();
      seatBox.roundRect(0, 0, seatW, rowHeight, 8).fill(0x191322).stroke({
        width: isSelectedPlayer || isCandidatePlayer || isActive || hasImpulse ? 2 : 1,
        color: isSelectedPlayer
          ? 0xd4a84f
          : isCandidatePlayer
            ? 0x38d9a9
            : hasImpulse
              ? 0xc73e52
              : isActive
                ? 0xd4a84f
                : 0x352a45,
      });
      if (isCandidatePlayer) {
        seatBox.eventMode = 'static';
        seatBox.cursor = 'pointer';
        seatBox.on('pointertap', () => {
          dispatch(selectEntity(seat.player.id));
        });
      }
      seatContainer.addChild(seatBox);

      const pool = seat.player.attributes.pool ?? '0';
      const statusBadges = [
        isActive ? '[ACTIVE]' : '',
        hasImpulse ? '[IMPULSE]' : '',
        isCandidatePlayer ? '[TARGET]' : '',
        seat.player.attributes.ousted === 'true' ? '[OUSTED]' : '',
      ]
        .filter(Boolean)
        .join(' ');

      const header = new Text({
        text: `${readPlayerName(seat.player)}  |  Pool: ${pool}  |  Hand: ${seat.player.handCount}  Lib: ${seat.player.libraryCount}  Crypt: ${seat.player.cryptCount}  Ash: ${seat.ashHeapCount}  ${statusBadges}`,
        style: {
          fill: isCandidatePlayer
            ? '#6ee7c2'
            : hasImpulse
              ? '#ff9aa8'
              : isActive
                ? '#f0c878'
                : '#dfd6ea',
          fontSize: 13,
          fontWeight: isCandidatePlayer || isActive || hasImpulse ? 'bold' : 'normal',
          fontFamily: 'system-ui, sans-serif',
        },
      });
      header.x = SEAT_PAD;
      header.y = 8;
      seatContainer.addChild(header);

      const hasDivider = seat.inPlay.length > 0 && seat.uncontrolled.length > 0;
      const cards = [...seat.inPlay, ...seat.uncontrolled];
      const availableRowW = Math.max(CARD_W, seatW - SEAT_PAD * 2 - (hasDivider ? ZONE_DIVIDER_GAP : 0));
      const cardPositions = computeCardRowPositions(cards.length, CARD_W, CARD_GAP, availableRowW);

      if (hasDivider) {
        const lastInPlayRight = SEAT_PAD + cardPositions[seat.inPlay.length - 1] + CARD_W;
        const firstUncontrolledLeft = SEAT_PAD + cardPositions[seat.inPlay.length] + ZONE_DIVIDER_GAP;
        if (firstUncontrolledLeft > lastInPlayRight) {
          const dividerX = Math.floor((lastInPlayRight + firstUncontrolledLeft) / 2);
          const divider = new Graphics();
          divider
            .moveTo(dividerX, 34)
            .lineTo(dividerX, 34 + CARD_H)
            .stroke({ width: 1, color: 0x4b3d61 });
          seatContainer.addChild(divider);
        }
      }

      cards.forEach((entity, cardIdx) => {
        const extraOffset = hasDivider && cardIdx >= seat.inPlay.length ? ZONE_DIVIDER_GAP : 0;
        const cardX = SEAT_PAD + (cardPositions[cardIdx] ?? 0) + extraOffset;
        const krcg = entity.cardId ? cardsById[entity.cardId] : undefined;
        drawCardTile(seatContainer, entity, cardX, 34, krcg);
      });

      app.stage.addChild(seatContainer);
    });

    // Bottom Viewer Hand Dock
    const dockY = height - handDockH - 8;
    const dockContainer = new Container();
    dockContainer.x = 12;
    dockContainer.y = dockY;

    const dockBox = new Graphics();
    dockBox.roundRect(0, 0, width - 24, handDockH, 8).fill(0x16101e).stroke({
      width: 1,
      color: 0x3f3254,
    });
    dockContainer.addChild(dockBox);

    const handLabel = new Text({
      text: viewerPlayerId
        ? `Your Hand (${tableProjection.viewerHand.length} visible cards)`
        : 'Spectator View (private hands hidden)',
      style: {
        fill: '#b5a8c9',
        fontSize: 12,
        fontFamily: 'system-ui, sans-serif',
      },
    });
    handLabel.x = SEAT_PAD;
    handLabel.y = 8;
    dockContainer.addChild(handLabel);

    const availableHandW = Math.max(CARD_W, width - 24 - SEAT_PAD * 2);
    const handPositions = computeCardRowPositions(
      tableProjection.viewerHand.length,
      CARD_W,
      CARD_GAP,
      availableHandW,
    );
    tableProjection.viewerHand.forEach((entity, cardIdx) => {
      const cardX = SEAT_PAD + (handPositions[cardIdx] ?? 0);
      const krcg = entity.cardId ? cardsById[entity.cardId] : undefined;
      drawCardTile(dockContainer, entity, cardX, 30, krcg);
    });

    app.stage.addChild(dockContainer);

    return () => {
      cancelled = true;
    };
  }, [
    appReady,
    candidateIds,
    cardsById,
    connectionStatus,
    dispatch,
    game,
    selectedEntityId,
    tableProjection,
    textureRevision,
    viewerPlayerId,
  ]);

  return (
    <div
      className="pixi-table-wrapper"
      onMouseLeave={() => setHoveredEntityId(null)}
    >
      <div ref={containerRef} className="pixi-table-host" />

      {tableProjection.asIsPlayed.length > 0 && (
        <div className="as-is-played-strip" aria-label="Cards currently being played">
          <span className="as-is-played-label">Playing</span>
          {tableProjection.asIsPlayed.map((entity) => {
            const card = entity.cardId ? cardsById[entity.cardId] : undefined;
            const selected = selectedEntityId === entity.id;
            return (
              <button
                key={entity.id}
                type="button"
                className={`as-is-played-card${selected ? ' is-selected' : ''}`}
                onClick={() => dispatch(selectEntity(entity.id))}
                onMouseEnter={() => setHoveredEntityId(entity.id)}
                onMouseLeave={() =>
                  setHoveredEntityId((prev) => (prev === entity.id ? null : prev))
                }
              >
                {card?.url ? (
                  <img src={card.url} alt={card.name} />
                ) : (
                  <span>{card?.name ?? entity.cardId ?? entity.type}</span>
                )}
              </button>
            );
          })}
        </div>
      )}

      {hoveredEntity && hoveredCard?.url && (
        <div className="card-hover-preview" role="tooltip">
          <img src={hoveredCard.url} alt={hoveredCard.name} />
          <div className="card-hover-title">{hoveredCard.name}</div>
          <div className="card-hover-caption">
            {hoveredEntity.region}
            {hoveredBlood !== null ? ` · Blood ${hoveredBlood}` : ''}
          </div>
        </div>
      )}
    </div>
  );
}
