import { useEffect, useMemo, useRef, useState } from 'react';
import { Application, Assets, Container, Graphics, Sprite, Text, Texture } from 'pixi.js';

import { useAppDispatch, useAppSelector } from '../store';
import { selectEntity } from '../store/gameSlice';
import type { ClientEntity, KrcgCard } from '../types/protocol';
import { extractPromptCandidateIds } from './argumentPromptUtils';
import {
  groupTableByPlayer,
  isEntityLocked,
  readEntityAttr,
  readPlayerName,
} from './tableLayout';

const CARD_W = 92;
const CARD_H = 128;
const CARD_GAP = 10;
const SEAT_PAD = 12;

export function PixiTableCanvas() {
  const dispatch = useAppDispatch();
  const containerRef = useRef<HTMLDivElement | null>(null);
  const appRef = useRef<Application | null>(null);
  const textureCacheRef = useRef<Map<string, Texture>>(new Map());
  const pendingLoadsRef = useRef<Set<string>>(new Set());
  const [textureRevision, setTextureRevision] = useState(0);
  const [appReady, setAppReady] = useState(false);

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

    const requestTexture = (url: string): Texture | null => {
      const cached = textureCacheRef.current.get(url);
      if (cached) {
        return cached;
      }
      if (!pendingLoadsRef.current.has(url)) {
        pendingLoadsRef.current.add(url);
        void Assets.load<Texture>(url)
          .then((loaded) => {
            if (loaded instanceof Texture) {
              textureCacheRef.current.set(url, loaded);
              setTextureRevision((n) => n + 1);
            }
          })
          .catch(() => {
            // Keep placeholder card tile when image cannot be fetched (offline/CORS)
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

      const texture = krcgCard?.url ? requestTexture(krcgCard.url) : null;
      if (texture) {
        const sprite = new Sprite(texture);
        sprite.x = 3;
        sprite.y = 3;
        sprite.width = CARD_W - 6;
        sprite.height = CARD_H - 6;
        tile.addChild(sprite);
      } else {
        const label = faceDown
          ? 'UNCONTROLLED'
          : (krcgCard?.name ?? entity.cardId ?? entity.type);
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

      const blood = readEntityAttr(entity, 'blood');
      if (blood !== null && Number.parseInt(blood, 10) > 0) {
        const badge = new Graphics();
        badge.circle(CARD_W - 13, 13, 10).fill(0xb83244).stroke({ width: 1, color: 0xf4e8d1 });
        tile.addChild(badge);

        const bloodText = new Text({
          text: blood,
          style: { fill: '#ffffff', fontSize: 11, fontWeight: 'bold', fontFamily: 'sans-serif' },
        });
        bloodText.anchor.set(0.5);
        bloodText.x = CARD_W - 13;
        bloodText.y = 13;
        tile.addChild(bloodText);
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
      return;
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

      const cards = [...seat.inPlay, ...seat.uncontrolled];
      cards.forEach((entity, cardIdx) => {
        const cardX = SEAT_PAD + cardIdx * (CARD_W + CARD_GAP);
        if (cardX + CARD_W <= seatW - SEAT_PAD) {
          const krcg = entity.cardId ? cardsById[entity.cardId] : undefined;
          drawCardTile(seatContainer, entity, cardX, 34, krcg);
        }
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

    tableProjection.viewerHand.forEach((entity, cardIdx) => {
      const cardX = SEAT_PAD + cardIdx * (CARD_W + CARD_GAP);
      if (cardX + CARD_W <= width - 36) {
        const krcg = entity.cardId ? cardsById[entity.cardId] : undefined;
        drawCardTile(dockContainer, entity, cardX, 30, krcg);
      }
    });

    app.stage.addChild(dockContainer);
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

  return <div ref={containerRef} className="pixi-table-host" />;
}
