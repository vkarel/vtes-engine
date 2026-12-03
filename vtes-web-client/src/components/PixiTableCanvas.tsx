import type { TFunction } from 'i18next';
import { useEffect, useMemo, useRef, useState } from 'react';
import { Application, Container, Graphics, Sprite, Text, Texture } from 'pixi.js';
import { useTranslation } from 'react-i18next';

import { translateRegion } from '../i18n';
import { useAppDispatch, useAppSelector } from '../store';
import {
  CRYPT_CARD_BACK_URL,
  LIBRARY_CARD_BACK_URL,
  resolveEntityCardImageUrl,
} from '../store/cardsSlice';
import { selectEntity } from '../store/gameSlice';
import { sendGameMessage } from '../store/wsMiddleware';
import type {
  ClientArgumentPrompt,
  ClientChooseAction,
  ClientEntity,
  KrcgCard,
} from '../types/protocol';
import { formatActionChoiceLabel } from './ActionPanel';
import {
  buildProvideArgumentCommand,
  canConfirmSingleEntityTarget,
  extractPromptCandidateIds,
} from './argumentPromptUtils';
import { AshHeapModal } from './AshHeapModal';
import { getTopAshHeapCard } from './ashHeapUtils';
import {
  computeActionableHighlights,
  findPairedActions,
  formatPairedActionOptionLabel,
  getUncontrolledEntityActions,
  shouldReopenUncontrolledMenu,
  type PendingUncontrolledMenu,
} from './cardInteractionUtils';
import { getCachedCardTexture, loadCardTexture } from './cardTextureCache';
import { ContextOverlay } from './ContextOverlay';
import {
  computeCardRowPositions,
  computeSplitRowPositions,
  groupTableByPlayer,
  isEntityLocked,
  readEntityAttr,
  readPlayerName,
  type PlayerSeatGroup,
  type SeatRole,
} from './tableLayout';

interface SeatScale {
  cardW: number;
  cardH: number;
  gap: number;
  emptyRowH: number;
  attachPeek: number;
  pad: number;
}

const MINE_SCALE: SeatScale = {
  cardW: 112,
  cardH: 156,
  gap: 10,
  emptyRowH: 26,
  attachPeek: 22,
  pad: 12,
};

const OPP_SCALE: SeatScale = {
  cardW: 96,
  cardH: 134,
  gap: 8,
  emptyRowH: 24,
  attachPeek: 18,
  pad: 10,
};

const HAND_CARD_W = 112;
const HAND_CARD_H = 156;
const HAND_GAP = 10;
const OUTER_PAD = 12;
const TIER_GAP = 12;
const COL_GAP = 12;
const HEADER_H = 30;
const ZONE_LABEL_H = 16;
const ZONE_ROW_PAD = 8;
const EDGE_TOKEN_URL = `${import.meta.env.BASE_URL}edge-token.svg`;

const STATE_BADGE_REGIONS = new Set<string>([
  'TORPOR',
  'UNCONTROLLED',
  'CONTESTED',
  'INCAPACITATED',
  'AS_IS_PLAYED',
]);

interface RoleBadgeStyle {
  label: string;
  bgColor: number;
  borderColor: number;
  textColor: string;
}

function roleBadgeStyle(role: SeatRole, t: TFunction): RoleBadgeStyle {
  switch (role) {
    case 'MINE':
      return {
        label: t('table.roles.MINE'),
        bgColor: 0x453414,
        borderColor: 0xd4a84f,
        textColor: '#ffd982',
      };
    case 'PREY':
      return {
        label: t('table.roles.PREY'),
        bgColor: 0x4b1d28,
        borderColor: 0xc73e52,
        textColor: '#ff9aa8',
      };
    case 'PREDATOR':
      return {
        label: t('table.roles.PREDATOR'),
        bgColor: 0x2e2140,
        borderColor: 0x8964c4,
        textColor: '#d7c2f8',
      };
    case 'GRAND_PREY':
      return {
        label: t('table.roles.GRAND_PREY'),
        bgColor: 0x2d1b26,
        borderColor: 0x9b485b,
        textColor: '#efb2bf',
      };
    case 'GRAND_PREDATOR':
      return {
        label: t('table.roles.GRAND_PREDATOR'),
        bgColor: 0x231d33,
        borderColor: 0x6c5499,
        textColor: '#c7b8e6',
      };
    case 'CROSS_TABLE':
      return {
        label: t('table.roles.CROSS_TABLE'),
        bgColor: 0x1e2b36,
        borderColor: 0x527a99,
        textColor: '#b8d7f0',
      };
    case 'OPPONENT':
      return {
        label: t('table.roles.OPPONENT'),
        bgColor: 0x3b1f2b,
        borderColor: 0xa6495c,
        textColor: '#f2b6c2',
      };
    case 'SPECTATED':
      return {
        label: t('table.roles.SPECTATED'),
        bgColor: 0x272036,
        borderColor: 0x7c689e,
        textColor: '#dcd2ea',
      };
    case 'OUSTED':
      return {
        label: t('table.roles.OUSTED'),
        bgColor: 0x291a1e,
        borderColor: 0x6e444d,
        textColor: '#b58d95',
      };
  }
}

interface SeatRowMetrics {
  locationsH: number;
  readyMaxAttach: number;
  readyH: number;
  torporMaxAttach: number;
  splitH: number;
  totalH: number;
}

function maxAttachmentsOn(minions: ClientEntity[], attachmentsByHostId: Record<string, ClientEntity[]>): number {
  let max = 0;
  for (const m of minions) {
    const count = attachmentsByHostId[m.id]?.length ?? 0;
    if (count > max) {
      max = count;
    }
  }
  return max;
}

interface PileColumnMetrics {
  pileW: number;
  pileH: number;
  pileGap: number;
  pilePad: number;
  colW: number;
  minBodyH: number;
}

function computePileColumnMetrics(scale: SeatScale): PileColumnMetrics {
  const pileW = Math.max(52, Math.round(scale.cardW * 0.68));
  const pileH = Math.max(72, Math.round(scale.cardH * 0.68));
  const pileGap = 6;
  const pilePad = Math.max(6, Math.round(scale.pad * 0.75));
  const colW = pileW + pilePad * 2;
  const minBodyH = pilePad + 3 * pileH + 2 * pileGap + pilePad;
  return { pileW, pileH, pileGap, pilePad, colW, minBodyH };
}

function measureSeat(seat: PlayerSeatGroup, scale: SeatScale): SeatRowMetrics {
  const locationsH =
    seat.locations.length > 0 ? ZONE_LABEL_H + scale.cardH + ZONE_ROW_PAD : scale.emptyRowH;
  const readyMaxAttach = maxAttachmentsOn(seat.readyMinions, seat.attachmentsByHostId);
  const readyH =
    seat.readyMinions.length > 0
      ? ZONE_LABEL_H + readyMaxAttach * scale.attachPeek + scale.cardH + ZONE_ROW_PAD
      : scale.emptyRowH;
  const torporMaxAttach = Math.max(
    maxAttachmentsOn(seat.torporMinions, seat.attachmentsByHostId),
    maxAttachmentsOn(seat.uncontrolled, seat.attachmentsByHostId),
  );
  const hasSplitCards = seat.torporMinions.length > 0 || seat.uncontrolled.length > 0;
  const splitH = hasSplitCards
    ? ZONE_LABEL_H + torporMaxAttach * scale.attachPeek + scale.cardH + ZONE_ROW_PAD
    : scale.emptyRowH;
  const pileMetrics = computePileColumnMetrics(scale);
  const totalH = Math.max(
    HEADER_H + locationsH + readyH + splitH + 6,
    HEADER_H + pileMetrics.minBodyH,
  );
  return { locationsH, readyMaxAttach, readyH, torporMaxAttach, splitH, totalH };
}

function drawBadgePill(
  parent: Container,
  label: string,
  x: number,
  y: number,
  bgColor: number,
  textColor: string,
  borderColor: number,
  maxWidth: number,
  fontSize = 8,
): number {
  const pillText = new Text({
    text: label,
    style: {
      fill: textColor,
      fontSize,
      fontWeight: 'bold',
      fontFamily: 'monospace',
    },
  });
  const pillW = Math.min(maxWidth, Math.ceil(pillText.width) + 8);
  const pillH = Math.ceil(fontSize) + 5;

  const pillBg = new Graphics();
  pillBg
    .roundRect(x, y, pillW, pillH, 3)
    .fill({ color: bgColor, alpha: 0.92 })
    .stroke({ width: 1, color: borderColor });
  parent.addChild(pillBg);

  pillText.x = x + 4;
  pillText.y = y + 2;
  parent.addChild(pillText);
  return pillW;
}

type TableContextMenu =
  | {
      kind: 'ACTION';
      x: number;
      y: number;
      title: string;
      card?: KrcgCard;
      choices: ClientChooseAction[];
    }
  | {
      kind: 'TARGET';
      x: number;
      y: number;
      title: string;
      entityId: string;
      prompt: ClientArgumentPrompt;
    }
  | {
      kind: 'UNCONTROLLED';
      x: number;
      y: number;
      title: string;
      entityId: string;
    };

export function PixiTableCanvas() {
  const { t, i18n } = useTranslation();
  const dispatch = useAppDispatch();
  const wrapperRef = useRef<HTMLDivElement | null>(null);
  const containerRef = useRef<HTMLDivElement | null>(null);
  const appRef = useRef<Application | null>(null);
  const [textureRevision, setTextureRevision] = useState(0);
  const [appReady, setAppReady] = useState(false);
  const [viewportSize, setViewportSize] = useState<{ width: number; height: number }>({
    width: 960,
    height: 640,
  });
  const [hoveredEntityId, setHoveredEntityId] = useState<string | null>(null);
  const [ashHeapModalPlayerId, setAshHeapModalPlayerId] = useState<string | null>(null);
  const [actionMenu, setActionMenu] = useState<TableContextMenu | null>(null);
  const [pendingUncontrolledMenu, setPendingUncontrolledMenu] =
    useState<PendingUncontrolledMenu | null>(null);
  const hoveredRegionRef = useRef<{ id: string; region: string } | null>(null);

  const game = useAppSelector((state) => state.game.game);
  const lastSequence = useAppSelector((state) => state.game.lastSequence);
  const playerOrder = useAppSelector((state) => state.game.playerOrder);
  const playersById = useAppSelector((state) => state.game.playersById);
  const entitiesById = useAppSelector((state) => state.game.entitiesById);
  const viewerPlayerId = useAppSelector((state) => state.game.viewerPlayerId);
  const selectedEntityId = useAppSelector((state) => state.game.selectedEntityId);
  const argumentPrompt = useAppSelector((state) => state.game.prompts?.argumentPrompt);
  const connectionStatus = useAppSelector((state) => state.game.connectionStatus);
  const cardsById = useAppSelector((state) => state.cards.cardsById);
  const lockedAngleDeg = useAppSelector((state) => state.settings.lockedAngleDeg);
  const cardScale = useAppSelector((state) => state.settings.cardScale);

  const candidateIds = useMemo(
    () => extractPromptCandidateIds(argumentPrompt),
    [argumentPrompt],
  );

  const tableProjection = useMemo(
    () => groupTableByPlayer(playerOrder, playersById, entitiesById, viewerPlayerId),
    [playerOrder, playersById, entitiesById, viewerPlayerId],
  );

  const viewerPlayer = viewerPlayerId ? (playersById[viewerPlayerId] ?? null) : null;
  const highlights = useMemo(
    () => computeActionableHighlights(selectedEntityId, entitiesById, viewerPlayer),
    [selectedEntityId, entitiesById, viewerPlayer],
  );

  useEffect(() => {
    if (argumentPrompt) {
      setActionMenu(null);
      return;
    }
    setActionMenu((prev) =>
      prev?.kind === 'UNCONTROLLED' && prev.entityId === selectedEntityId ? prev : null,
    );
  }, [selectedEntityId, argumentPrompt]);

  useEffect(() => {
    setActionMenu(null);
    setPendingUncontrolledMenu(null);
  }, [game?.id]);

  useEffect(() => {
    setPendingUncontrolledMenu((prev) =>
      prev && prev.entityId !== selectedEntityId ? null : prev,
    );
  }, [selectedEntityId]);

  useEffect(() => {
    if (!pendingUncontrolledMenu) {
      return;
    }
    const decision = shouldReopenUncontrolledMenu(
      pendingUncontrolledMenu,
      lastSequence,
      Boolean(argumentPrompt),
      entitiesById,
    );
    if (decision === 'WAIT') {
      return;
    }
    if (decision === 'REOPEN') {
      setActionMenu({
        kind: 'UNCONTROLLED',
        x: pendingUncontrolledMenu.x,
        y: pendingUncontrolledMenu.y,
        title: pendingUncontrolledMenu.title,
        entityId: pendingUncontrolledMenu.entityId,
      });
      setPendingUncontrolledMenu(null);
      return;
    }
    setPendingUncontrolledMenu(null);
    dispatch(selectEntity(null));
  }, [pendingUncontrolledMenu, lastSequence, argumentPrompt, entitiesById, dispatch]);

  useEffect(() => {
    if (!actionMenu) {
      return;
    }
    const onKeyDown = (event: KeyboardEvent) => {
      if (event.key === 'Escape') {
        setActionMenu(null);
        setPendingUncontrolledMenu(null);
      }
    };
    window.addEventListener('keydown', onKeyDown);
    return () => {
      window.removeEventListener('keydown', onKeyDown);
    };
  }, [actionMenu]);

  const hoveredEntity = hoveredEntityId ? (entitiesById[hoveredEntityId] ?? null) : null;
  const hoveredCard =
    hoveredEntity?.cardId ? (cardsById[hoveredEntity.cardId] ?? null) : null;
  const hoveredBlood = hoveredEntity ? readEntityAttr(hoveredEntity, 'blood') : null;
  const hoveredCounters = hoveredEntity ? readEntityAttr(hoveredEntity, 'counters') : null;

  useEffect(() => {
    if (!hoveredEntityId) {
      hoveredRegionRef.current = null;
      return;
    }
    const entity = entitiesById[hoveredEntityId];
    if (!entity) {
      hoveredRegionRef.current = null;
      setHoveredEntityId(null);
      return;
    }
    if (
      hoveredRegionRef.current &&
      hoveredRegionRef.current.id === hoveredEntityId &&
      hoveredRegionRef.current.region !== entity.region
    ) {
      hoveredRegionRef.current = null;
      setHoveredEntityId(null);
      return;
    }
    hoveredRegionRef.current = { id: hoveredEntityId, region: entity.region };
  }, [hoveredEntityId, entitiesById]);

  // Track wrapper viewport dimensions so tall 5-player tables can resize canvas cleanly
  useEffect(() => {
    const wrapper = wrapperRef.current;
    if (!wrapper) {
      return;
    }
    const updateSize = () => {
      setViewportSize({
        width: Math.max(wrapper.clientWidth, 640),
        height: Math.max(wrapper.clientHeight, 480),
      });
    };
    updateSize();
    if (typeof ResizeObserver === 'undefined') {
      return;
    }
    const observer = new ResizeObserver(() => {
      updateSize();
    });
    observer.observe(wrapper);
    return () => {
      observer.disconnect();
    };
  }, []);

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
        width: Math.max(host.clientWidth, 640),
        height: Math.max(host.clientHeight, 480),
        background: '#110e16',
        antialias: true,
        autoDensity: true,
        resolution: globalThis.devicePixelRatio || 1,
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

  // Re-render PixiJS scene whenever game state, selection, candidates, viewport, or textures update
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
      cardW: number,
      cardH: number,
      krcgCard: KrcgCard | undefined,
    ): void => {
      const tile = new Container();
      tile.x = x;
      tile.y = y;
      tile.eventMode = 'static';
      tile.cursor = 'pointer';
      tile.on('pointertap', (event) => {
        event.stopPropagation();
        setActionMenu(null);
        setPendingUncontrolledMenu(null);

        if (candidateIds.has(entity.id)) {
          if (
            selectedEntityId === entity.id &&
            argumentPrompt &&
            canConfirmSingleEntityTarget(argumentPrompt, entity.id)
          ) {
            const menuX = Math.max(8, Math.min(event.clientX, window.innerWidth - 230));
            const menuY = Math.max(8, Math.min(event.clientY, window.innerHeight - 160));
            setActionMenu({
              kind: 'TARGET',
              x: menuX,
              y: menuY,
              title: krcgCard?.name ?? entity.cardId ?? entity.type,
              entityId: entity.id,
              prompt: argumentPrompt,
            });
            return;
          }
        } else {
          if (selectedEntityId === entity.id) {
            dispatch(selectEntity(null));
            return;
          }
          const selectedEntity = selectedEntityId ? (entitiesById[selectedEntityId] ?? null) : null;
          if (selectedEntity && game && viewerPlayerId) {
            const paired = findPairedActions(selectedEntity, entity);
            if (paired.length === 1) {
              const choice = paired[0];
              dispatch(
                sendGameMessage({
                  type: 'CHOOSE_GAME_ACTION',
                  gameId: game.id,
                  playerId: viewerPlayerId,
                  actionId: choice.actionId,
                  ...(choice.subjectId ? { subjectId: choice.subjectId } : {}),
                  ...(choice.providerId ? { providerId: choice.providerId } : {}),
                }),
              );
              dispatch(selectEntity(null));
              return;
            }
            if (paired.length > 1) {
              const cardEntity = selectedEntity.region === 'HAND' ? selectedEntity : entity;
              const menuCard = cardEntity.cardId ? cardsById[cardEntity.cardId] : undefined;
              const menuX = Math.max(8, Math.min(event.clientX, window.innerWidth - 230));
              const menuY = Math.max(8, Math.min(event.clientY, window.innerHeight - 160));
              setActionMenu({
                kind: 'ACTION',
                x: menuX,
                y: menuY,
                title: menuCard?.name ?? cardEntity.cardId ?? t('table.contextMenu.chooseAction'),
                card: menuCard,
                choices: paired,
              });
              return;
            }
          }
          if (game && viewerPlayerId && getUncontrolledEntityActions(entity).length > 0) {
            const menuX = Math.max(8, Math.min(event.clientX, window.innerWidth - 230));
            const menuY = Math.max(8, Math.min(event.clientY, window.innerHeight - 160));
            dispatch(selectEntity(entity.id));
            setActionMenu({
              kind: 'UNCONTROLLED',
              x: menuX,
              y: menuY,
              title: krcgCard?.name ?? entity.cardId ?? entity.type,
              entityId: entity.id,
            });
            return;
          }
        }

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
      const isPaired = highlights.pairedIds.has(entity.id);
      const isActionable = highlights.actionableIds.has(entity.id);
      const inTorpor = entity.region === 'TORPOR';
      const faceDown = !entity.cardId;
      const isOppScale = cardW < 104;

      if (locked) {
        tile.alpha = 0.72;
        if (lockedAngleDeg !== 0) {
          tile.pivot.set(cardW / 2, cardH / 2);
          tile.x = x + cardW / 2;
          tile.y = y + cardH / 2;
          tile.rotation = (lockedAngleDeg * Math.PI) / 180;
        }
      }

      if (!selected && !isCandidate && (isPaired || isActionable)) {
        const glow = new Graphics();
        glow
          .roundRect(-2, -2, cardW + 4, cardH + 4, 8)
          .stroke({
            width: 3,
            color: isPaired ? 0x38bdf8 : 0xf59e0b,
            alpha: isPaired ? 0.5 : 0.35,
          });
        tile.addChild(glow);
      }

      const bg = new Graphics();
      bg.roundRect(0, 0, cardW, cardH, 6)
        .fill(faceDown ? 0x261d2e : inTorpor ? 0x351822 : 0x211a2c)
        .stroke({
          width: selected || isCandidate || isPaired || isActionable ? 2.5 : 1.5,
          color: selected
            ? 0xd4a84f
            : isCandidate
              ? 0x38d9a9
              : isPaired
                ? 0x38bdf8
                : isActionable
                  ? 0xf59e0b
                  : inTorpor
                    ? 0xb83244
                    : 0x514366,
        });
      tile.addChild(bg);

      const imageUrl = resolveEntityCardImageUrl(entity, krcgCard);
      const texture = imageUrl ? requestTexture(imageUrl) : null;
      if (texture) {
        const inset = 3;
        const mask = new Graphics();
        mask.roundRect(inset, inset, cardW - inset * 2, cardH - inset * 2, 4).fill(0xffffff);
        tile.addChild(mask);

        const sprite = new Sprite(texture);
        sprite.x = inset;
        sprite.y = inset;
        sprite.width = cardW - inset * 2;
        sprite.height = cardH - inset * 2;
        sprite.mask = mask;
        tile.addChild(sprite);
      } else if (faceDown) {
        const cardBack = new Graphics();
        cardBack
          .roundRect(7, 7, cardW - 14, cardH - 14, 4)
          .fill(0x2d1726)
          .stroke({ width: 1.5, color: 0x7c3e58 });
        tile.addChild(cardBack);

        const backLabel = new Text({
          text: 'CRYPT',
          style: {
            fill: '#d9b8c8',
            fontSize: isOppScale ? 10 : 12,
            fontWeight: 'bold',
            fontFamily: 'system-ui, sans-serif',
            letterSpacing: 1.2,
          },
        });
        backLabel.anchor.set(0.5);
        backLabel.x = cardW / 2;
        backLabel.y = cardH / 2;
        tile.addChild(backLabel);
      } else {
        const label = krcgCard?.name ?? entity.cardId ?? entity.type;
        const cardTitle = new Text({
          text: label,
          style: {
            fill: '#e6ddf0',
            fontSize: isOppScale ? 11 : 12,
            fontFamily: 'system-ui, sans-serif',
            wordWrap: true,
            wordWrapWidth: cardW - 12,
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
        regionBadge.y = cardH - 16;
        tile.addChild(regionBadge);
      }

      const pillFont = isOppScale ? 9 : 10;
      let nextBadgeY = cardH - 19;
      if (locked) {
        drawBadgePill(tile, 'LOCKED', 4, nextBadgeY, 0x16101d, '#ffd982', 0xd4a84f, cardW - 8, pillFont);
        nextBadgeY -= 17;
      }
      if (STATE_BADGE_REGIONS.has(entity.region) && (texture || faceDown)) {
        const stateBg = inTorpor ? 0x5c1824 : 0x191322;
        const stateBorder = inTorpor ? 0xd9485f : 0x6f5a8c;
        const stateText = inTorpor ? '#ffd5dc' : '#dcd2ea';
        drawBadgePill(tile, entity.region, 4, nextBadgeY, stateBg, stateText, stateBorder, cardW - 8, pillFont);
        nextBadgeY -= 17;
      }
      const contestedInPlay = readEntityAttr(entity, 'contestedInPlay') === 'true';
      if (contestedInPlay && !STATE_BADGE_REGIONS.has(entity.region) && (texture || faceDown)) {
        drawBadgePill(tile, 'CONTESTED', 4, nextBadgeY, 0x191322, '#dcd2ea', 0x6f5a8c, cardW - 8, pillFont);
        nextBadgeY -= 17;
      }
      const contestedTitle = readEntityAttr(entity, 'contestedTitle') === 'true';
      if (contestedTitle && (texture || faceDown)) {
        drawBadgePill(tile, 'TITLE CONTEST', 4, nextBadgeY, 0x4a1d0d, '#ffd59e', 0xe68a2e, cardW - 8, pillFont);
        nextBadgeY -= 17;
      }

      if (entity.region === 'READY' || entity.region === 'TORPOR' || entity.region === 'INCAPACITATED') {
        const pathAttr = readEntityAttr(entity, 'path');
        const clanAttr = readEntityAttr(entity, 'clan');
        const sectAttr = readEntityAttr(entity, 'sect');
        const miniFont = isOppScale ? 7.5 : 8.5;
        if (pathAttr) {
          drawBadgePill(tile, pathAttr, 4, nextBadgeY, 0x351c4d, '#e9d5ff', 0x9333ea, cardW - 8, miniFont);
          nextBadgeY -= 15;
        }
        if (sectAttr) {
          const sectColors: Record<string, [number, string, number]> = {
            CAMARILLA: [0x1c2b4a, '#bfdbfe', 0x3b82f6],
            SABBAT: [0x4a151b, '#fecaca', 0xdc2626],
            ANARCH: [0x451a03, '#fed7aa', 0xea580c],
            LAIBON: [0x14332a, '#a7f3d0', 0x10b981],
            INDEPENDENT: [0x2e2a1f, '#fde68a', 0xd97706],
          };
          const [bg, fg, border] = sectColors[sectAttr.toUpperCase()] ?? [0x262033, '#e2e8f0', 0x64748b];
          drawBadgePill(tile, sectAttr, 4, nextBadgeY, bg, fg, border, cardW - 8, miniFont);
          nextBadgeY -= 15;
        }
        if (clanAttr) {
          drawBadgePill(tile, clanAttr, 4, nextBadgeY, 0x1f2430, '#e5e7eb', 0x6b7280, cardW - 8, miniFont);
        }
      }

      // Top-right counter badge (blood/capacity or life)
      const blood = readEntityAttr(entity, 'blood');
      const bloodVal = blood !== null ? Number.parseInt(blood, 10) : Number.NaN;
      const capacity = readEntityAttr(entity, 'capacity');
      const capacityVal = capacity !== null ? Number.parseInt(capacity, 10) : Number.NaN;
      const life = readEntityAttr(entity, 'life');
      const lifeVal = life !== null ? Number.parseInt(life, 10) : Number.NaN;
      const counters = readEntityAttr(entity, 'counters');
      const countersVal = counters !== null ? Number.parseInt(counters, 10) : Number.NaN;

      const isOwnUncontrolled =
        entity.region === 'UNCONTROLLED' &&
        Boolean(viewerPlayerId && entity.controllerId === viewerPlayerId);

      const radius = 11;
      const centerX = cardW - radius - 4;
      const centerY = radius + 4;

      if (
        isOwnUncontrolled &&
        !Number.isNaN(bloodVal) &&
        bloodVal > 0 &&
        !Number.isNaN(capacityVal)
      ) {
        const label = `${bloodVal}/${capacityVal}`;
        const pillText = new Text({
          text: label,
          style: { fill: '#ffffff', fontSize: 10.5, fontWeight: 'bold', fontFamily: 'sans-serif' },
        });
        const pillW = Math.max(30, Math.ceil(pillText.width) + 10);
        const pillH = 20;
        const pillBg = new Graphics();
        pillBg
          .roundRect(cardW - pillW - 4, 4, pillW, pillH, pillH / 2)
          .fill(0xb83244)
          .stroke({ width: 1, color: 0xf4e8d1 });
        tile.addChild(pillBg);
        pillText.anchor.set(0.5);
        pillText.x = cardW - pillW / 2 - 4;
        pillText.y = 4 + pillH / 2;
        tile.addChild(pillText);
      } else if (!Number.isNaN(bloodVal) && bloodVal > 0) {
        const badge = new Graphics();
        badge.circle(centerX, centerY, radius).fill(0xb83244).stroke({ width: 1, color: 0xf4e8d1 });
        tile.addChild(badge);

        const bloodText = new Text({
          text: String(bloodVal),
          style: { fill: '#ffffff', fontSize: 11, fontWeight: 'bold', fontFamily: 'sans-serif' },
        });
        bloodText.anchor.set(0.5);
        bloodText.x = centerX;
        bloodText.y = centerY;
        tile.addChild(bloodText);
      } else if (!Number.isNaN(lifeVal) && lifeVal > 0) {
        const badge = new Graphics();
        badge.circle(centerX, centerY, radius).fill(0x1c7c7d).stroke({ width: 1, color: 0xd9f7f7 });
        tile.addChild(badge);

        const lifeText = new Text({
          text: String(lifeVal),
          style: { fill: '#ffffff', fontSize: 11, fontWeight: 'bold', fontFamily: 'sans-serif' },
        });
        lifeText.anchor.set(0.5);
        lifeText.x = centerX;
        lifeText.y = centerY;
        tile.addChild(lifeText);
      } else if (!Number.isNaN(countersVal) && countersVal > 0) {
        const badge = new Graphics();
        badge.circle(centerX, centerY, radius).fill(0xb47d24).stroke({ width: 1, color: 0xfef3c7 });
        tile.addChild(badge);

        const countersText = new Text({
          text: String(countersVal),
          style: { fill: '#ffffff', fontSize: 11, fontWeight: 'bold', fontFamily: 'sans-serif' },
        });
        countersText.anchor.set(0.5);
        countersText.x = centerX;
        countersText.y = centerY;
        tile.addChild(countersText);
      }

      parent.addChild(tile);
    };

    const drawMinionWithAttachments = (
      parent: Container,
      minion: ClientEntity,
      attachments: ClientEntity[],
      x: number,
      hostY: number,
      scale: SeatScale,
    ): void => {
      for (let i = 0; i < attachments.length; i += 1) {
        const attachment = attachments[i];
        const attY = hostY - (attachments.length - i) * scale.attachPeek;
        const attCard = attachment.cardId ? cardsById[attachment.cardId] : undefined;
        drawCardTile(parent, attachment, x, attY, scale.cardW, scale.cardH, attCard);
      }
      const hostCard = minion.cardId ? cardsById[minion.cardId] : undefined;
      drawCardTile(parent, minion, x, hostY, scale.cardW, scale.cardH, hostCard);
    };

    const drawSeatPanel = (
      seat: PlayerSeatGroup,
      metrics: SeatRowMetrics,
      scale: SeatScale,
      x: number,
      y: number,
      seatW: number,
      panelH: number,
    ): void => {
      const isActive = game?.activePlayerId === seat.player.id;
      const hasImpulse = game?.impulsePlayerId === seat.player.id;
      const isCandidatePlayer = candidateIds.has(seat.player.id);
      const isSelectedPlayer = selectedEntityId === seat.player.id;
      const hasEdge = game?.attributes.edgeHolder === seat.player.id;

      const seatContainer = new Container();
      seatContainer.x = x;
      seatContainer.y = y;

      const seatBox = new Graphics();
      seatBox
        .roundRect(0, 0, seatW, panelH, 8)
        .fill(seat.role === 'MINE' ? 0x1c1526 : 0x171120)
        .stroke({
          width: isSelectedPlayer || isCandidatePlayer || isActive || hasImpulse ? 2 : 1,
          color: isSelectedPlayer
            ? 0xd4a84f
            : isCandidatePlayer
              ? 0x38d9a9
              : hasImpulse
                ? 0xc73e52
                : isActive
                  ? 0xd4a84f
                  : seat.role === 'PREY'
                    ? 0x6b2f3f
                    : seat.role === 'MINE'
                      ? 0x4f3e69
                      : 0x312640,
        });
      if (isCandidatePlayer) {
        seatBox.eventMode = 'static';
        seatBox.cursor = 'pointer';
        seatBox.on('pointertap', () => {
          dispatch(selectEntity(seat.player.id));
        });
      }
      seatContainer.addChild(seatBox);

      // Header bar
      const roleStyle = roleBadgeStyle(seat.role, t);
      const pillW = drawBadgePill(
        seatContainer,
        roleStyle.label,
        scale.pad,
        6,
        roleStyle.bgColor,
        roleStyle.textColor,
        roleStyle.borderColor,
        130,
        10,
      );

      const pool = seat.player.attributes.pool ?? '0';
      const transfers = seat.player.attributes.transfers;
      const vp = seat.player.attributes.victoryPoints;
      const statusBadges = [
        isActive ? t('table.activeBadge') : '',
        hasImpulse ? t('table.impulseBadge') : '',
        isCandidatePlayer ? t('table.targetBadge') : '',
      ]
        .filter(Boolean)
        .join(' ');

      const statsParts = [
        readPlayerName(seat.player),
        t('table.pool', { pool }),
        ...(transfers && transfers !== '0' ? [t('table.transfers', { transfers })] : []),
        ...(vp && vp !== '0' ? [t('table.vp', { vp })] : []),
        `H:${seat.player.handCount} L:${seat.player.libraryCount} C:${seat.player.cryptCount} A:${seat.ashHeapCount}`,
        ...(statusBadges ? [statusBadges] : []),
      ];

      const narrowHeader = seatW < 520;
      const header = new Text({
        text: statsParts.join(' · '),
        style: {
          fill: isCandidatePlayer
            ? '#6ee7c2'
            : hasImpulse
              ? '#ff9aa8'
              : isActive
                ? '#f0c878'
                : '#dfd6ea',
          fontSize: narrowHeader ? 12 : 13,
          fontWeight: isCandidatePlayer || isActive || hasImpulse ? 'bold' : 'normal',
          fontFamily: 'system-ui, sans-serif',
        },
      });
      header.x = scale.pad + pillW + 8;
      header.y = 6;
      seatContainer.addChild(header);

      if (hasEdge) {
        const edgePillH = 22;
        const edgeIconSize = 20;
        const edgeLabel = new Text({
          text: t('table.edge'),
          style: {
            fill: '#ffd982',
            fontSize: 10,
            fontWeight: 'bold',
            fontFamily: 'system-ui, sans-serif',
          },
        });
        const edgePillW = 6 + edgeIconSize + 5 + Math.ceil(edgeLabel.width) + 7;
        const edgePill = new Container();
        edgePill.x = Math.max(header.x + 8, seatW - scale.pad - edgePillW);
        edgePill.y = 4;

        const edgePillBg = new Graphics();
        edgePillBg
          .roundRect(0, 0, edgePillW, edgePillH, 11)
          .fill(0x2b1a14)
          .stroke({ width: 1.2, color: 0xd4a84f });
        edgePill.addChild(edgePillBg);

        const edgeTex = requestTexture(EDGE_TOKEN_URL);
        if (edgeTex) {
          const edgeSprite = new Sprite(edgeTex);
          edgeSprite.x = 3;
          edgeSprite.y = 1;
          edgeSprite.width = edgeIconSize;
          edgeSprite.height = edgeIconSize;
          edgePill.addChild(edgeSprite);
        } else {
          const fallbackCoin = new Graphics();
          fallbackCoin
            .circle(3 + edgeIconSize / 2, edgePillH / 2, edgeIconSize / 2 - 1)
            .fill(0x5c1824)
            .stroke({ width: 1.5, color: 0xd4a84f });
          edgePill.addChild(fallbackCoin);
        }

        edgeLabel.x = 3 + edgeIconSize + 5;
        edgeLabel.y = Math.round((edgePillH - edgeLabel.height) / 2);
        edgePill.addChild(edgeLabel);
        seatContainer.addChild(edgePill);
      }

      // Header divider
      const headerLine = new Graphics();
      headerLine.moveTo(4, HEADER_H).lineTo(seatW - 4, HEADER_H).stroke({ width: 1, color: 0x2c223b });
      seatContainer.addChild(headerLine);

      const pileMetrics = computePileColumnMetrics(scale);
      const pileColX = seatW - pileMetrics.colW;
      const innerW = Math.max(scale.cardW, pileColX - scale.pad * 2);
      const row1Y = HEADER_H;
      const row2Y = row1Y + metrics.locationsH;
      const row3Y = row2Y + metrics.readyH;

      // Zone dividers
      const div12 = new Graphics();
      div12
        .moveTo(scale.pad, row2Y)
        .lineTo(pileColX - scale.pad, row2Y)
        .stroke({ width: 1, color: 0x261d33 });
      seatContainer.addChild(div12);

      const div23 = new Graphics();
      div23
        .moveTo(scale.pad, row3Y)
        .lineTo(pileColX - scale.pad, row3Y)
        .stroke({ width: 1, color: 0x261d33 });
      seatContainer.addChild(div23);

      // Right-side pile column divider
      const pileDivider = new Graphics();
      pileDivider
        .moveTo(pileColX, HEADER_H + 2)
        .lineTo(pileColX, panelH - 4)
        .stroke({ width: 1, color: 0x2c223b });
      seatContainer.addChild(pileDivider);

      // Row 1: Locations & non-minion permanents
      const locLabel = new Text({
        text:
          seat.locations.length > 0
            ? t('table.zones.locationsCount', { count: seat.locations.length })
            : t('table.zones.locations'),
        style: {
          fill: seat.locations.length > 0 ? '#9c8db2' : '#584b6b',
          fontSize: 10,
          fontWeight: 'bold',
          fontFamily: 'monospace',
        },
      });
      locLabel.x = scale.pad;
      locLabel.y = row1Y + 3;
      seatContainer.addChild(locLabel);

      if (seat.locations.length > 0) {
        const locPositions = computeCardRowPositions(seat.locations.length, scale.cardW, scale.gap, innerW);
        seat.locations.forEach((entity, idx) => {
          const cardX = scale.pad + (locPositions[idx] ?? 0);
          const krcg = entity.cardId ? cardsById[entity.cardId] : undefined;
          drawCardTile(seatContainer, entity, cardX, row1Y + ZONE_LABEL_H, scale.cardW, scale.cardH, krcg);
        });
      }

      // Row 2: Ready minions + attachments
      const readyLabel = new Text({
        text:
          seat.readyMinions.length > 0
            ? t('table.zones.readyCount', { count: seat.readyMinions.length })
            : t('table.zones.readyMinions'),
        style: {
          fill: seat.readyMinions.length > 0 ? '#9c8db2' : '#584b6b',
          fontSize: 10,
          fontWeight: 'bold',
          fontFamily: 'monospace',
        },
      });
      readyLabel.x = scale.pad;
      readyLabel.y = row2Y + 3;
      seatContainer.addChild(readyLabel);

      if (seat.readyMinions.length > 0) {
        const readyPositions = computeCardRowPositions(seat.readyMinions.length, scale.cardW, scale.gap, innerW);
        const readyHostY = row2Y + ZONE_LABEL_H + metrics.readyMaxAttach * scale.attachPeek;
        seat.readyMinions.forEach((minion, idx) => {
          const cardX = scale.pad + (readyPositions[idx] ?? 0);
          const attached = seat.attachmentsByHostId[minion.id] ?? [];
          drawMinionWithAttachments(seatContainer, minion, attached, cardX, readyHostY, scale);
        });
      }

      // Row 3: Torpor / Incapacitated (left) ... Uncontrolled (right)
      const torporLabel = new Text({
        text:
          seat.torporMinions.length > 0
            ? t('table.zones.torporCount', { count: seat.torporMinions.length })
            : t('table.zones.torpor'),
        style: {
          fill: seat.torporMinions.length > 0 ? '#d98a95' : '#584b6b',
          fontSize: 10,
          fontWeight: 'bold',
          fontFamily: 'monospace',
        },
      });
      torporLabel.x = scale.pad;
      torporLabel.y = row3Y + 3;
      seatContainer.addChild(torporLabel);

      const unctrlLabel = new Text({
        text:
          seat.uncontrolled.length > 0
            ? t('table.zones.uncontrolledCount', { count: seat.uncontrolled.length })
            : t('table.zones.uncontrolled'),
        style: {
          fill: seat.uncontrolled.length > 0 ? '#9c8db2' : '#584b6b',
          fontSize: 10,
          fontWeight: 'bold',
          fontFamily: 'monospace',
        },
      });
      unctrlLabel.x = Math.max(scale.pad + 70, pileColX - scale.pad - Math.ceil(unctrlLabel.width));
      unctrlLabel.y = row3Y + 3;
      seatContainer.addChild(unctrlLabel);

      if (seat.torporMinions.length > 0 || seat.uncontrolled.length > 0) {
        const splitPos = computeSplitRowPositions(
          seat.torporMinions.length,
          seat.uncontrolled.length,
          scale.cardW,
          scale.gap,
          innerW,
          24,
        );
        const row3HostY = row3Y + ZONE_LABEL_H + metrics.torporMaxAttach * scale.attachPeek;

        seat.torporMinions.forEach((minion, idx) => {
          const cardX = scale.pad + (splitPos.left[idx] ?? 0);
          const attached = seat.attachmentsByHostId[minion.id] ?? [];
          drawMinionWithAttachments(seatContainer, minion, attached, cardX, row3HostY, scale);
        });

        seat.uncontrolled.forEach((card, idx) => {
          const cardX = scale.pad + (splitPos.right[idx] ?? 0);
          const attached = seat.attachmentsByHostId[card.id] ?? [];
          drawMinionWithAttachments(seatContainer, card, attached, cardX, row3HostY, scale);
        });
      }

      // Right-side pile column (top-down: Library, Crypt, Ash Heap)
      const drawPileTile = (
        label: string,
        count: number,
        imageUrl: string | null,
        fallbackTitle: string | null,
        pileY: number,
        interactiveAshHeapEntity?: ClientEntity | null,
        isAshHeapPile = false,
      ): void => {
        const pileTile = new Container();
        pileTile.x = pileColX + pileMetrics.pilePad;
        pileTile.y = pileY;

        const pileBg = new Graphics();
        pileBg
          .roundRect(0, 0, pileMetrics.pileW, pileMetrics.pileH, 5)
          .fill(isAshHeapPile && count === 0 ? 0x130e1b : 0x211a2c)
          .stroke({
            width: isAshHeapPile ? 1.5 : 1,
            color: isAshHeapPile ? 0x6f5a8c : 0x4b3d61,
          });
        pileTile.addChild(pileBg);

        const tex = imageUrl ? requestTexture(imageUrl) : null;
        if (tex) {
          const inset = 2;
          const mask = new Graphics();
          mask
            .roundRect(inset, inset, pileMetrics.pileW - inset * 2, pileMetrics.pileH - inset * 2, 4)
            .fill(0xffffff);
          pileTile.addChild(mask);

          const sprite = new Sprite(tex);
          sprite.x = inset;
          sprite.y = inset;
          sprite.width = pileMetrics.pileW - inset * 2;
          sprite.height = pileMetrics.pileH - inset * 2;
          sprite.mask = mask;
          pileTile.addChild(sprite);
        } else {
          const placeholder = new Text({
            text: fallbackTitle ?? label,
            style: {
              fill: count === 0 ? '#6e5f85' : '#cfc4df',
              fontSize: 9,
              fontWeight: 'bold',
              fontFamily: 'system-ui, sans-serif',
              wordWrap: true,
              wordWrapWidth: pileMetrics.pileW - 8,
              align: 'center',
            },
          });
          placeholder.anchor.set(0.5);
          placeholder.x = pileMetrics.pileW / 2;
          placeholder.y = pileMetrics.pileH / 2 - 4;
          pileTile.addChild(placeholder);
        }

        drawBadgePill(
          pileTile,
          label,
          3,
          3,
          0x16101d,
          '#dfd6ea',
          0x5b4a73,
          pileMetrics.pileW - 6,
          8,
        );
        drawBadgePill(
          pileTile,
          String(count),
          3,
          pileMetrics.pileH - 18,
          0x16101d,
          '#ffd982',
          0xd4a84f,
          pileMetrics.pileW - 6,
          10,
        );

        if (isAshHeapPile) {
          pileTile.eventMode = 'static';
          pileTile.cursor = 'pointer';
          pileTile.on('pointertap', (event) => {
            event.stopPropagation();
            setAshHeapModalPlayerId(seat.player.id);
          });
          if (interactiveAshHeapEntity) {
            pileTile.on('pointerover', () => {
              setHoveredEntityId(interactiveAshHeapEntity.id);
            });
            pileTile.on('pointerout', () => {
              setHoveredEntityId((current) =>
                current === interactiveAshHeapEntity.id ? null : current,
              );
            });
          }
        }

        seatContainer.addChild(pileTile);
      };

      const libY = HEADER_H + pileMetrics.pilePad;
      const cryptY = libY + pileMetrics.pileH + pileMetrics.pileGap;
      const ashY = cryptY + pileMetrics.pileH + pileMetrics.pileGap;
      const topAshCard = getTopAshHeapCard(seat.ashHeap);
      const topAshKrcg = topAshCard?.cardId ? cardsById[topAshCard.cardId] : undefined;
      const topAshImageUrl = topAshCard
        ? resolveEntityCardImageUrl(topAshCard, topAshKrcg)
        : null;

      drawPileTile(
        t('table.piles.lib'),
        seat.player.libraryCount,
        LIBRARY_CARD_BACK_URL,
        t('table.piles.lib'),
        libY,
      );
      drawPileTile(
        t('table.piles.crypt'),
        seat.player.cryptCount,
        CRYPT_CARD_BACK_URL,
        t('table.piles.crypt'),
        cryptY,
      );
      drawPileTile(
        t('table.piles.ash'),
        seat.ashHeapCount,
        topAshImageUrl,
        topAshKrcg?.name ?? topAshCard?.cardId ?? t('table.piles.ash'),
        ashY,
        topAshCard,
        true,
      );

      app.stage.addChild(seatContainer);
    };

    app.stage.removeChildren();
    const width = Math.max(viewportSize.width - 8, 620);
    const viewportHeight = Math.max(viewportSize.height, 480);

    if (!game || tableProjection.seats.length === 0) {
      app.renderer.resize(width, viewportHeight);
      const promptText = new Text({
        text:
          connectionStatus === 'connected'
            ? t('table.awaitingSnapshot')
            : t('table.connectPrompt'),
        style: {
          fill: '#b5a8c9',
          fontSize: 15,
          fontFamily: 'system-ui, sans-serif',
        },
      });
      promptText.anchor.set(0.5);
      promptText.x = width / 2;
      promptText.y = viewportHeight / 2;
      app.stage.addChild(promptText);
      return () => {
        cancelled = true;
      };
    }

    const mineScale: SeatScale = {
      cardW: Math.round(MINE_SCALE.cardW * cardScale),
      cardH: Math.round(MINE_SCALE.cardH * cardScale),
      gap: Math.max(4, Math.round(MINE_SCALE.gap * cardScale)),
      emptyRowH: Math.round(MINE_SCALE.emptyRowH * cardScale),
      attachPeek: Math.max(10, Math.round(MINE_SCALE.attachPeek * cardScale)),
      pad: MINE_SCALE.pad,
    };
    const oppScale: SeatScale = {
      cardW: Math.round(OPP_SCALE.cardW * cardScale),
      cardH: Math.round(OPP_SCALE.cardH * cardScale),
      gap: Math.max(4, Math.round(OPP_SCALE.gap * cardScale)),
      emptyRowH: Math.round(OPP_SCALE.emptyRowH * cardScale),
      attachPeek: Math.max(10, Math.round(OPP_SCALE.attachPeek * cardScale)),
      pad: OPP_SCALE.pad,
    };
    const handCardW = Math.round(HAND_CARD_W * cardScale);
    const handCardH = Math.round(HAND_CARD_H * cardScale);
    const handGap = Math.max(4, Math.round(HAND_GAP * cardScale));

    const { topRow, middleRow, mine, ousted } = tableProjection.seatRows;
    const oustedStripH = ousted.length > 0 ? 28 : 0;

    const topMetrics = topRow.map((s) => measureSeat(s, oppScale));
    const topTierH = topMetrics.length > 0 ? Math.max(...topMetrics.map((m) => m.totalH)) : 0;

    const middleMetrics = middleRow.map((s) => measureSeat(s, oppScale));
    const middleTierH = middleMetrics.length > 0 ? Math.max(...middleMetrics.map((m) => m.totalH)) : 0;

    const mineMetrics = mine ? measureSeat(mine, mineScale) : null;
    const mineTierH = mineMetrics ? mineMetrics.totalH : 0;

    const handDockH = handCardH + 42;

    let totalContentH = OUTER_PAD;
    if (oustedStripH > 0) {
      totalContentH += oustedStripH + TIER_GAP;
    }
    if (topTierH > 0) {
      totalContentH += topTierH + TIER_GAP;
    }
    if (middleTierH > 0) {
      totalContentH += middleTierH + TIER_GAP;
    }
    if (mineTierH > 0) {
      totalContentH += mineTierH + TIER_GAP;
    }
    totalContentH += handDockH + OUTER_PAD;

    const canvasHeight = Math.max(viewportHeight, totalContentH);
    app.renderer.resize(width, canvasHeight);

    const stageHitBg = new Graphics();
    stageHitBg.rect(0, 0, width, canvasHeight).fill({ color: 0x000000, alpha: 0.001 });
    stageHitBg.eventMode = 'static';
    stageHitBg.on('pointertap', () => {
      setActionMenu(null);
      if (selectedEntityId) {
        dispatch(selectEntity(null));
      }
    });
    app.stage.addChild(stageHitBg);

    const innerTableW = width - OUTER_PAD * 2;
    let cursorY = OUTER_PAD;

    // 1. Ousted players compact strip (if any)
    if (ousted.length > 0) {
      const oustedBar = new Graphics();
      oustedBar
        .roundRect(OUTER_PAD, cursorY, innerTableW, oustedStripH, 6)
        .fill(0x1a1219)
        .stroke({ width: 1, color: 0x452a35 });
      app.stage.addChild(oustedBar);

      const names = ousted
        .map(
          (o) =>
            `${readPlayerName(o.player)} (${t('table.vp', { vp: o.player.attributes.victoryPoints ?? '0' })})`,
        )
        .join('  ·  ');
      const oustedText = new Text({
        text: t('table.oustedBar', { names }),
        style: {
          fill: '#b58d95',
          fontSize: 11,
          fontFamily: 'system-ui, sans-serif',
        },
      });
      oustedText.x = OUTER_PAD + 10;
      oustedText.y = cursorY + 7;
      app.stage.addChild(oustedText);
      cursorY += oustedStripH + TIER_GAP;
    }

    // 2. Top row: Grand Prey | Grand Predator (or Cross-Table for 4p)
    if (topRow.length > 0) {
      const colW =
        topRow.length === 1
          ? innerTableW
          : Math.floor((innerTableW - COL_GAP * (topRow.length - 1)) / topRow.length);
      topRow.forEach((seat, idx) => {
        const colX = OUTER_PAD + idx * (colW + COL_GAP);
        drawSeatPanel(seat, topMetrics[idx], oppScale, colX, cursorY, colW, topTierH);
      });
      cursorY += topTierH + TIER_GAP;
    }

    // 3. Middle row: Prey | Predator (or single Opponent for 2p)
    if (middleRow.length > 0) {
      const colW =
        middleRow.length === 1
          ? innerTableW
          : Math.floor((innerTableW - COL_GAP * (middleRow.length - 1)) / middleRow.length);
      middleRow.forEach((seat, idx) => {
        const colX = OUTER_PAD + idx * (colW + COL_GAP);
        drawSeatPanel(seat, middleMetrics[idx], oppScale, colX, cursorY, colW, middleTierH);
      });
      cursorY += middleTierH + TIER_GAP;
    }

    // 4. Mine (full width at bottom above hand dock)
    if (mine && mineMetrics) {
      drawSeatPanel(mine, mineMetrics, mineScale, OUTER_PAD, cursorY, innerTableW, mineTierH);
      cursorY += mineTierH + TIER_GAP;
    }

    // 5. My Hand Dock (anchored to bottom if viewport is taller, otherwise right below Mine)
    const dockY = Math.max(cursorY, canvasHeight - handDockH - OUTER_PAD);
    const dockContainer = new Container();
    dockContainer.x = OUTER_PAD;
    dockContainer.y = dockY;

    const dockBox = new Graphics();
    dockBox.roundRect(0, 0, innerTableW, handDockH, 8).fill(0x16101e).stroke({
      width: 1,
      color: 0x3f3254,
    });
    dockContainer.addChild(dockBox);

    const handLabel = new Text({
      text: viewerPlayerId
        ? t('table.myHand', { count: tableProjection.viewerHand.length })
        : t('table.spectatorView'),
      style: {
        fill: '#b5a8c9',
        fontSize: 12,
        fontWeight: 'bold',
        fontFamily: 'system-ui, sans-serif',
      },
    });
    handLabel.x = mineScale.pad;
    handLabel.y = 7;
    dockContainer.addChild(handLabel);

    const availableHandW = Math.max(handCardW, innerTableW - mineScale.pad * 2);
    const handPositions = computeCardRowPositions(
      tableProjection.viewerHand.length,
      handCardW,
      handGap,
      availableHandW,
    );
    tableProjection.viewerHand.forEach((entity, cardIdx) => {
      const cardX = mineScale.pad + (handPositions[cardIdx] ?? 0);
      const krcg = entity.cardId ? cardsById[entity.cardId] : undefined;
      drawCardTile(dockContainer, entity, cardX, 32, handCardW, handCardH, krcg);
    });

    app.stage.addChild(dockContainer);

    return () => {
      cancelled = true;
    };
  }, [
    appReady,
    argumentPrompt,
    candidateIds,
    cardScale,
    cardsById,
    connectionStatus,
    dispatch,
    entitiesById,
    game,
    highlights,
    i18n.language,
    lockedAngleDeg,
    selectedEntityId,
    t,
    tableProjection,
    textureRevision,
    viewerPlayerId,
    viewportSize,
  ]);

  const ashHeapModalSeat = ashHeapModalPlayerId
    ? (tableProjection.seats.find((seat) => seat.player.id === ashHeapModalPlayerId) ?? null)
    : null;

  return (
    <div
      ref={wrapperRef}
      className="pixi-table-wrapper"
      onMouseLeave={() => setHoveredEntityId(null)}
    >
      <div ref={containerRef} className="pixi-table-host" />

      <ContextOverlay
        asIsPlayed={tableProjection.asIsPlayed}
        onHoverEntity={setHoveredEntityId}
      />

      {ashHeapModalSeat && (
        <AshHeapModal
          playerName={readPlayerName(ashHeapModalSeat.player)}
          ashHeap={ashHeapModalSeat.ashHeap}
          cardsById={cardsById}
          onClose={() => setAshHeapModalPlayerId(null)}
          onSelectEntity={(entityId) => dispatch(selectEntity(entityId))}
        />
      )}

      {actionMenu &&
        game &&
        viewerPlayerId &&
        (actionMenu.kind !== 'UNCONTROLLED' ||
          getUncontrolledEntityActions(entitiesById[actionMenu.entityId]).length > 0) && (
        <div
          className="card-action-menu-backdrop"
          onClick={() => {
            setActionMenu(null);
            setPendingUncontrolledMenu(null);
          }}
        >
          <div
            className="card-action-menu"
            role="menu"
            aria-label={actionMenu.title}
            style={{ left: actionMenu.x, top: actionMenu.y }}
            onClick={(event) => event.stopPropagation()}
          >
            <div className="card-action-menu-title">{actionMenu.title}</div>
            <div className="card-action-menu-list">
              {actionMenu.kind === 'ACTION' ? (
                actionMenu.choices.map((choice, idx) => (
                  <button
                    key={`${choice.actionId}-${choice.subjectId ?? ''}-${choice.providerId ?? ''}-${idx}`}
                    type="button"
                    role="menuitem"
                    className="card-action-menu-item"
                    onClick={() => {
                      dispatch(
                        sendGameMessage({
                          type: 'CHOOSE_GAME_ACTION',
                          gameId: game.id,
                          playerId: viewerPlayerId,
                          actionId: choice.actionId,
                          ...(choice.subjectId ? { subjectId: choice.subjectId } : {}),
                          ...(choice.providerId ? { providerId: choice.providerId } : {}),
                        }),
                      );
                      setActionMenu(null);
                      dispatch(selectEntity(null));
                    }}
                  >
                    {formatPairedActionOptionLabel(
                      choice,
                      idx,
                      actionMenu.choices,
                      actionMenu.card,
                      t,
                    )}
                  </button>
                ))
              ) : actionMenu.kind === 'UNCONTROLLED' ? (
                getUncontrolledEntityActions(entitiesById[actionMenu.entityId]).map((choice, idx) => (
                  <button
                    key={`${choice.actionId}-${choice.subjectId ?? ''}-${choice.providerId ?? ''}-${idx}`}
                    type="button"
                    role="menuitem"
                    className="card-action-menu-item"
                    onClick={() => {
                      setPendingUncontrolledMenu({
                        entityId: actionMenu.entityId,
                        x: actionMenu.x,
                        y: actionMenu.y,
                        title: actionMenu.title,
                        dispatchedSequence: lastSequence,
                      });
                      setActionMenu(null);
                      dispatch(
                        sendGameMessage({
                          type: 'CHOOSE_GAME_ACTION',
                          gameId: game.id,
                          playerId: viewerPlayerId,
                          actionId: choice.actionId,
                          ...(choice.subjectId ? { subjectId: choice.subjectId } : {}),
                          ...(choice.providerId ? { providerId: choice.providerId } : {}),
                        }),
                      );
                    }}
                  >
                    {formatActionChoiceLabel(
                      choice,
                      game.attributes?.phase,
                      entitiesById,
                      cardsById,
                      t,
                    )}
                  </button>
                ))
              ) : (
                <>
                  <button
                    type="button"
                    role="menuitem"
                    className="card-action-menu-item"
                    onClick={() => {
                      dispatch(
                        sendGameMessage(
                          buildProvideArgumentCommand(game.id, viewerPlayerId, actionMenu.prompt, {
                            kind: 'ENTITIES',
                            entityIds: [actionMenu.entityId],
                          }),
                        ),
                      );
                      setActionMenu(null);
                      dispatch(selectEntity(null));
                    }}
                  >
                    {t('table.contextMenu.target')}
                  </button>
                  <button
                    type="button"
                    role="menuitem"
                    className="card-action-menu-item"
                    onClick={() => {
                      setActionMenu(null);
                      dispatch(selectEntity(null));
                    }}
                  >
                    {t('table.contextMenu.forget')}
                  </button>
                </>
              )}
            </div>
          </div>
        </div>
      )}

      {hoveredEntity && hoveredCard?.url && (
        <div className="card-hover-preview" role="tooltip">
          <img src={hoveredCard.url} alt={hoveredCard.name} />
          <div className="card-hover-title">{hoveredCard.name}</div>
          <div className="card-hover-caption">
            {translateRegion(t, hoveredEntity.region)}
            {(() => {
              const hoveredSect = readEntityAttr(hoveredEntity, 'sect');
              const hoveredClan = readEntityAttr(hoveredEntity, 'clan');
              const hoveredPath = readEntityAttr(hoveredEntity, 'path');
              return (
                <>
                  {hoveredSect ? ` · ${hoveredSect}` : ''}
                  {hoveredClan ? ` · ${hoveredClan}` : ''}
                  {hoveredPath ? ` · ${t('table.hover.path', { path: hoveredPath })}` : ''}
                </>
              );
            })()}
            {hoveredBlood !== null ? ` · ${t('table.hover.blood', { blood: hoveredBlood })}` : ''}
            {hoveredCounters !== null
              ? ` · ${t('table.hover.counters', { counters: hoveredCounters })}`
              : ''}
            {readEntityAttr(hoveredEntity, 'contestedInPlay') === 'true'
              ? ` · ${t('table.hover.contestedInPlay')}`
              : ''}
            {readEntityAttr(hoveredEntity, 'contestedTitle') === 'true'
              ? ` · ${t('table.hover.contestedTitle')}${(() => {
                  const titleAttr = readEntityAttr(hoveredEntity, 'title');
                  const cityAttr = readEntityAttr(hoveredEntity, 'city');
                  return titleAttr ? `: ${titleAttr}${cityAttr ? ` (${cityAttr})` : ''}` : '';
                })()}`
              : ''}
          </div>
        </div>
      )}
    </div>
  );
}
