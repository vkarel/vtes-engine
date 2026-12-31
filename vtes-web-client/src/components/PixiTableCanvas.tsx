import type { TFunction } from 'i18next';
import { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import 'pixi.js/unsafe-eval';
import { Application, Container, Graphics, Sprite, Text, Texture } from 'pixi.js';
import { useTranslation } from 'react-i18next';

import { translateRegion } from '../i18n';
import { useAppDispatch, useAppSelector } from '../store';
import {
  CRYPT_CARD_BACK_URL,
  LIBRARY_CARD_BACK_URL,
  resolveEntityCardImageUrl,
} from '../store/cardsSlice';
import {
  clearEntityMenuRequest,
  clearPromptSelectedEntityIds,
  selectEntity,
  togglePromptEntityTarget,
} from '../store/gameSlice';
import { sendGameMessage } from '../store/wsMiddleware';
import type {
  ClientArgumentPrompt,
  ClientChooseAction,
  ClientEntity,
  KrcgCard,
} from '../types/protocol';
import {
  formatPixiEffectLevelBadge,
  parseCorruptionCounters,
  parseEntityEffectDisciplines,
} from './entityStatsUtils';
import {
  buildProvideArgumentCommand,
  canConfirmSingleEntityTarget,
  canTargetEntityFromPrompt,
  extractChosenGameActionTargetIds,
  extractPromptCandidateIds,
  togglePromptTargetSelection,
} from './argumentPromptUtils';
import { AshHeapModal } from './AshHeapModal';
import { getTopAshHeapCard } from './ashHeapUtils';
import {
  BLOCKER_MENU_DELAY_MS,
  buildActionMenuChoiceDisplay,
  buildNumberRangeValues,
  computeActionableHighlights,
  computeTableEntityRoles,
  findPairedActions,
  formatActionChoiceLabel,
  getHandCardContextActions,
  getPermanentInPlayActions,
  getUncontrolledEntityActions,
  INFLUENCE_FROM_ACTION_ID,
  INFLUENCE_TO_ACTION_ID,
  isDoubleTap,
  isEligibleBlocker,
  isPermanentInPlay,
  isUncontrolledTransferPrompt,
  resolveTargetMenuVerb,
  shouldAutoSubmitDiscardCardTarget,
  shouldReopenUncontrolledMenu,
  splitUncontrolledEntityActions,
  type PendingUncontrolledMenu,
  type TableEntityRole,
  type TapRecord,
} from './cardInteractionUtils';
import { getCachedCardTexture, loadCardTexture } from './cardTextureCache';
import { ContextOverlay } from './ContextOverlay';
import { PlayModeBadge } from './PlayModeBadge';
import {
  buildPlayerHeadlineSegments,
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
  emptyRowH: 30,
  attachPeek: 22,
  pad: 12,
};

const OPP_SCALE: SeatScale = {
  cardW: 96,
  cardH: 134,
  gap: 8,
  emptyRowH: 28,
  attachPeek: 18,
  pad: 10,
};

const HAND_CARD_W = 112;
const HAND_CARD_H = 156;
const HAND_GAP = 10;
const OUTER_PAD = 12;
const TIER_GAP = 12;
const COL_GAP = 12;
const HEADER_H = 34;
const ZONE_LABEL_H = 20;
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

function measureSeat(
  seat: PlayerSeatGroup,
  scale: SeatScale,
  headerH = HEADER_H,
  zoneLabelH = ZONE_LABEL_H,
): SeatRowMetrics {
  const locationsH =
    seat.locations.length > 0 ? zoneLabelH + scale.cardH + ZONE_ROW_PAD : scale.emptyRowH;
  const readyMaxAttach = maxAttachmentsOn(seat.readyMinions, seat.attachmentsByHostId);
  const readyH =
    seat.readyMinions.length > 0
      ? zoneLabelH + readyMaxAttach * scale.attachPeek + scale.cardH + ZONE_ROW_PAD
      : scale.emptyRowH;
  const torporMaxAttach = Math.max(
    maxAttachmentsOn(seat.torporMinions, seat.attachmentsByHostId),
    maxAttachmentsOn(seat.uncontrolled, seat.attachmentsByHostId),
  );
  const hasSplitCards = seat.torporMinions.length > 0 || seat.uncontrolled.length > 0;
  const splitH = hasSplitCards
    ? zoneLabelH + torporMaxAttach * scale.attachPeek + scale.cardH + ZONE_ROW_PAD
    : scale.emptyRowH;
  const pileMetrics = computePileColumnMetrics(scale);
  const totalH = Math.max(
    headerH + locationsH + readyH + splitH + 6,
    headerH + pileMetrics.minBodyH,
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
  fontSize = 10,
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
      sourceEntityId?: string;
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
      activeTransferActionId: string | null;
      fallbackChoices: ClientChooseAction[];
    }
  | {
      kind: 'BLOCKER';
      x: number;
      y: number;
      title: string;
      entityId: string;
    }
  | {
      kind: 'PERMANENT';
      x: number;
      y: number;
      title: string;
      entityId: string;
    }
  | {
      kind: 'HAND';
      x: number;
      y: number;
      title: string;
      entityId: string;
    };

interface PendingAfterCancel {
  choice: ClientChooseAction;
  reopenTransferMenu?: {
    entityId: string;
    x: number;
    y: number;
    title: string;
    fallbackChoices: ClientChooseAction[];
  };
}

export function PixiTableCanvas() {
  const { t, i18n } = useTranslation();
  const dispatch = useAppDispatch();
  const wrapperRef = useRef<HTMLDivElement | null>(null);
  const containerRef = useRef<HTMLDivElement | null>(null);
  const appRef = useRef<Application | null>(null);
  const [textureRevision, setTextureRevision] = useState(0);
  const [appReady, setAppReady] = useState(false);
  const [rendererError, setRendererError] = useState<string | null>(null);
  const [viewportSize, setViewportSize] = useState<{ width: number; height: number }>({
    width: 960,
    height: 640,
  });
  const [hoveredEntityId, setHoveredEntityId] = useState<string | null>(null);
  const [ashHeapModalPlayerId, setAshHeapModalPlayerId] = useState<string | null>(null);
  const [actionMenu, setActionMenu] = useState<TableContextMenu | null>(null);
  const [pendingUncontrolledMenu, setPendingUncontrolledMenu] =
    useState<PendingUncontrolledMenu | null>(null);
  const [pendingAfterCancel, setPendingAfterCancel] = useState<PendingAfterCancel | null>(null);
  const [pendingDiscardCardId, setPendingDiscardCardId] = useState<string | null>(null);
  const [hoveredHeadlineTooltip, setHoveredHeadlineTooltip] = useState<{
    text: string;
    x: number;
    y: number;
  } | null>(null);
  const [failedMenuIconUrls, setFailedMenuIconUrls] = useState<Record<string, boolean>>({});
  const markMenuIconFailed = useCallback((url: string) => {
    setFailedMenuIconUrls((prev) => (prev[url] ? prev : { ...prev, [url]: true }));
  }, []);
  const hoveredRegionRef = useRef<{ id: string; region: string } | null>(null);
  const entityTileAnchorsRef = useRef<Map<string, Container>>(new Map());
  const hadTransferPromptRef = useRef(false);
  const cancelPendingTransferRef = useRef(false);
  const lastTapRef = useRef<TapRecord | null>(null);
  const blockerMenuTimerRef = useRef<ReturnType<typeof globalThis.setTimeout> | null>(null);

  const game = useAppSelector((state) => state.game.game);
  const lastSequence = useAppSelector((state) => state.game.lastSequence);
  const playerOrder = useAppSelector((state) => state.game.playerOrder);
  const playersById = useAppSelector((state) => state.game.playersById);
  const entitiesById = useAppSelector((state) => state.game.entitiesById);
  const viewerPlayerId = useAppSelector((state) => state.game.viewerPlayerId);
  const selectedEntityId = useAppSelector((state) => state.game.selectedEntityId);
  const entityMenuRequest = useAppSelector((state) => state.game.entityMenuRequest);
  const promptSelectedEntityIds = useAppSelector((state) => state.game.promptSelectedEntityIds);
  const currentAction = useAppSelector((state) => state.game.action);
  const currentCombat = useAppSelector((state) => state.game.combat);
  const currentGameAction = useAppSelector((state) => state.game.gameAction);
  const argumentPrompt = useAppSelector((state) => state.game.prompts?.argumentPrompt);
  const actionPrompt = useAppSelector((state) => state.game.prompts?.actionPrompt);
  const connectionStatus = useAppSelector((state) => state.game.connectionStatus);
  const cardsById = useAppSelector((state) => state.cards.cardsById);
  const lockedAngleDeg = useAppSelector((state) => state.settings.lockedAngleDeg);
  const cardScale = useAppSelector((state) => state.settings.cardScale);
  const textScale = useAppSelector((state) => state.settings.textScale);

  const clearBlockerMenuTimer = useCallback(() => {
    if (blockerMenuTimerRef.current !== null) {
      globalThis.clearTimeout(blockerMenuTimerRef.current);
      blockerMenuTimerRef.current = null;
    }
  }, []);

  const dismissActionMenu = useCallback(
    (cancelActiveTransfer = true) => {
      clearBlockerMenuTimer();
      if (
        cancelActiveTransfer &&
        actionMenu?.kind === 'UNCONTROLLED' &&
        actionMenu.activeTransferActionId &&
        game &&
        viewerPlayerId
      ) {
        if (argumentPrompt && isUncontrolledTransferPrompt(argumentPrompt)) {
          dispatch(
            sendGameMessage({
              type: 'CANCEL_GAME_ACTION',
              gameId: game.id,
              playerId: viewerPlayerId,
              gameActionId: argumentPrompt.gameActionId,
            }),
          );
          cancelPendingTransferRef.current = false;
        } else {
          cancelPendingTransferRef.current = true;
        }
      }
      hadTransferPromptRef.current = false;
      setActionMenu(null);
      setPendingUncontrolledMenu(null);
      setPendingAfterCancel(null);
    },
    [actionMenu, argumentPrompt, clearBlockerMenuTimer, dispatch, game, viewerPlayerId],
  );

  const candidateIds = useMemo(
    () => extractPromptCandidateIds(argumentPrompt),
    [argumentPrompt],
  );
  const chosenTargetOrder = useMemo(() => {
    const order = new Map<string, number>();
    const committedIds =
      argumentPrompt && currentGameAction && currentGameAction.id === argumentPrompt.gameActionId
        ? extractChosenGameActionTargetIds(currentGameAction, entitiesById, playersById)
        : [];
    for (const id of committedIds) {
      if (!order.has(id)) {
        order.set(id, order.size + 1);
      }
    }
    for (const id of promptSelectedEntityIds) {
      if (!order.has(id)) {
        order.set(id, order.size + 1);
      }
    }
    return order;
  }, [argumentPrompt, currentGameAction, entitiesById, playersById, promptSelectedEntityIds]);

  const tableProjection = useMemo(
    () => groupTableByPlayer(playerOrder, playersById, entitiesById, viewerPlayerId),
    [playerOrder, playersById, entitiesById, viewerPlayerId],
  );

  const viewerPlayer = viewerPlayerId ? (playersById[viewerPlayerId] ?? null) : null;
  const highlights = useMemo(
    () =>
      computeActionableHighlights(
        selectedEntityId,
        entitiesById,
        viewerPlayer,
        actionPrompt?.eligibleBlockerIds,
      ),
    [selectedEntityId, entitiesById, viewerPlayer, actionPrompt?.eligibleBlockerIds],
  );
  const entityRoles = useMemo(
    () => computeTableEntityRoles(currentAction, currentCombat, currentGameAction),
    [currentAction, currentCombat, currentGameAction],
  );

  useEffect(() => {
    return () => {
      clearBlockerMenuTimer();
    };
  }, [clearBlockerMenuTimer]);

  // Open the standard local card context menu anchored to the card tile on canvas when requested from ActionPanel
  useEffect(() => {
    if (!entityMenuRequest) {
      return;
    }
    dispatch(clearEntityMenuRequest());
    if (!game || !viewerPlayerId) {
      return;
    }
    const entity = entitiesById[entityMenuRequest.entityId];
    if (!entity) {
      return;
    }
    const krcgCard = entity.cardId ? cardsById[entity.cardId] : undefined;
    const menuTitle = krcgCard?.name ?? entity.cardId ?? entity.type;

    const hostRect = containerRef.current?.getBoundingClientRect() ?? null;
    const tile = entityTileAnchorsRef.current.get(entity.id) ?? null;
    let anchorX = hostRect ? hostRect.left + hostRect.width * 0.5 : window.innerWidth * 0.4;
    let anchorY = hostRect ? hostRect.top + hostRect.height * 0.5 : window.innerHeight * 0.4;
    if (hostRect && tile && !tile.destroyed) {
      const bounds = tile.getBounds();
      anchorX = hostRect.left + bounds.x + Math.round(bounds.width * 0.65);
      anchorY = hostRect.top + bounds.y + 12;
    }

    if (!argumentPrompt && isPermanentInPlay(entity)) {
      const { permanentActions, handActions } = getPermanentInPlayActions(
        entity,
        entitiesById,
        viewerPlayer,
      );
      const totalActions = permanentActions.length + handActions.length;
      if (totalActions > 0) {
        dismissActionMenu(true);
        const estimatedHeight = Math.min(380, 56 + totalActions * 52);
        const menuX = Math.max(8, Math.min(anchorX, window.innerWidth - 350));
        const menuY = Math.max(8, Math.min(anchorY, window.innerHeight - estimatedHeight));
        dispatch(selectEntity(entity.id));
        setActionMenu({
          kind: 'PERMANENT',
          x: menuX,
          y: menuY,
          title: menuTitle,
          entityId: entity.id,
        });
      }
      return;
    }

    if (getUncontrolledEntityActions(entity).length > 0) {
      const hasTransferPrompt = Boolean(argumentPrompt && isUncontrolledTransferPrompt(argumentPrompt));
      if (argumentPrompt && !hasTransferPrompt) {
        return;
      }
      const grouped = splitUncontrolledEntityActions(entity);
      const menuX = Math.max(8, Math.min(anchorX, window.innerWidth - 250));
      const menuY = Math.max(8, Math.min(anchorY, window.innerHeight - 220));
      dispatch(selectEntity(entity.id));

      if (hasTransferPrompt && argumentPrompt) {
        hadTransferPromptRef.current = false;
        setActionMenu(null);
        setPendingUncontrolledMenu(null);
        dispatch(
          sendGameMessage({
            type: 'CANCEL_GAME_ACTION',
            gameId: game.id,
            playerId: viewerPlayerId,
            gameActionId: argumentPrompt.gameActionId,
          }),
        );
        if (grouped.transferTo) {
          const fallbackChoices = [
            ...(grouped.influenceOut ? [grouped.influenceOut] : []),
            ...(grouped.transferFrom ? [grouped.transferFrom] : []),
            ...grouped.otherActions,
          ];
          setPendingAfterCancel({
            choice: grouped.transferTo,
            reopenTransferMenu: {
              entityId: entity.id,
              x: menuX,
              y: menuY,
              title: menuTitle,
              fallbackChoices,
            },
          });
        } else {
          setActionMenu({
            kind: 'UNCONTROLLED',
            x: menuX,
            y: menuY,
            title: menuTitle,
            entityId: entity.id,
            activeTransferActionId: null,
            fallbackChoices: [],
          });
        }
        return;
      }

      dismissActionMenu(true);
      if (grouped.transferTo) {
        const fallbackChoices = [
          ...(grouped.influenceOut ? [grouped.influenceOut] : []),
          ...(grouped.transferFrom ? [grouped.transferFrom] : []),
          ...grouped.otherActions,
        ];
        hadTransferPromptRef.current = false;
        cancelPendingTransferRef.current = false;
        setActionMenu({
          kind: 'UNCONTROLLED',
          x: menuX,
          y: menuY,
          title: menuTitle,
          entityId: entity.id,
          activeTransferActionId: INFLUENCE_TO_ACTION_ID,
          fallbackChoices,
        });
        dispatch(
          sendGameMessage({
            type: 'CHOOSE_GAME_ACTION',
            gameId: game.id,
            playerId: viewerPlayerId,
            actionId: grouped.transferTo.actionId,
            ...(grouped.transferTo.subjectId ? { subjectId: grouped.transferTo.subjectId } : {}),
            ...(grouped.transferTo.providerId ? { providerId: grouped.transferTo.providerId } : {}),
          }),
        );
        return;
      }
      setActionMenu({
        kind: 'UNCONTROLLED',
        x: menuX,
        y: menuY,
        title: menuTitle,
        entityId: entity.id,
        activeTransferActionId: null,
        fallbackChoices: [],
      });
    }
  }, [
    argumentPrompt,
    cardsById,
    dismissActionMenu,
    dispatch,
    entitiesById,
    entityMenuRequest,
    game,
    viewerPlayer,
    viewerPlayerId,
  ]);

  // If the user dismissed or switched away before the transfer prompt arrived, cancel it immediately
  useEffect(() => {
    if (
      cancelPendingTransferRef.current &&
      argumentPrompt &&
      isUncontrolledTransferPrompt(argumentPrompt) &&
      game &&
      viewerPlayerId
    ) {
      cancelPendingTransferRef.current = false;
      dispatch(
        sendGameMessage({
          type: 'CANCEL_GAME_ACTION',
          gameId: game.id,
          playerId: viewerPlayerId,
          gameActionId: argumentPrompt.gameActionId,
        }),
      );
    }
  }, [argumentPrompt, dispatch, game, viewerPlayerId]);

  // Once a cancelled transfer clears argumentPrompt, dispatch any queued follow-up action (e.g. Influence Out)
  useEffect(() => {
    if (!pendingAfterCancel || argumentPrompt || cancelPendingTransferRef.current) {
      return;
    }
    if (!game || !viewerPlayerId) {
      setPendingAfterCancel(null);
      return;
    }
    const next = pendingAfterCancel;
    setPendingAfterCancel(null);
    if (next.reopenTransferMenu) {
      hadTransferPromptRef.current = false;
      setActionMenu({
        kind: 'UNCONTROLLED',
        x: next.reopenTransferMenu.x,
        y: next.reopenTransferMenu.y,
        title: next.reopenTransferMenu.title,
        entityId: next.reopenTransferMenu.entityId,
        activeTransferActionId: next.choice.actionId,
        fallbackChoices: next.reopenTransferMenu.fallbackChoices,
      });
    } else {
      dispatch(selectEntity(null));
    }
    dispatch(
      sendGameMessage({
        type: 'CHOOSE_GAME_ACTION',
        gameId: game.id,
        playerId: viewerPlayerId,
        actionId: next.choice.actionId,
        ...(next.choice.subjectId ? { subjectId: next.choice.subjectId } : {}),
        ...(next.choice.providerId ? { providerId: next.choice.providerId } : {}),
      }),
    );
  }, [pendingAfterCancel, argumentPrompt, dispatch, game, viewerPlayerId]);

  useEffect(() => {
    if (argumentPrompt) {
      setActionMenu((prev) => {
        if (
          prev?.kind === 'UNCONTROLLED' &&
          prev.activeTransferActionId !== null &&
          argumentPrompt.gameActionDefinitionId === prev.activeTransferActionId
        ) {
          hadTransferPromptRef.current = true;
          return prev;
        }
        if (
          prev?.kind === 'TARGET' &&
          prev.prompt.gameActionId === argumentPrompt.gameActionId &&
          prev.prompt.argumentName === argumentPrompt.argumentName &&
          canTargetEntityFromPrompt(argumentPrompt, prev.entityId)
        ) {
          return prev;
        }
        return null;
      });
      return;
    }
    setActionMenu((prev) => {
      if (prev?.kind === 'UNCONTROLLED') {
        if (prev.activeTransferActionId !== null && hadTransferPromptRef.current) {
          hadTransferPromptRef.current = false;
          return null;
        }
        return prev.entityId === selectedEntityId ? prev : null;
      }
      if (prev?.kind === 'BLOCKER') {
        return prev.entityId === selectedEntityId && isEligibleBlocker(actionPrompt, prev.entityId)
          ? prev
          : null;
      }
      if (prev?.kind === 'PERMANENT' || prev?.kind === 'HAND') {
        return prev.entityId === selectedEntityId ? prev : null;
      }
      return null;
    });
  }, [selectedEntityId, argumentPrompt, actionPrompt]);

  useEffect(() => {
    if (!pendingDiscardCardId || !game || !viewerPlayerId) {
      return;
    }
    if (game.attributes?.phase?.toUpperCase() !== 'DISCARD') {
      setPendingDiscardCardId(null);
      return;
    }
    if (shouldAutoSubmitDiscardCardTarget(argumentPrompt, pendingDiscardCardId) && argumentPrompt) {
      const targetId = pendingDiscardCardId;
      setPendingDiscardCardId(null);
      dispatch(clearPromptSelectedEntityIds());
      dispatch(
        sendGameMessage(
          buildProvideArgumentCommand(game.id, viewerPlayerId, argumentPrompt, {
            kind: 'ENTITIES',
            entityIds: [targetId],
          }),
        ),
      );
      dispatch(selectEntity(null));
    }
  }, [pendingDiscardCardId, argumentPrompt, game, viewerPlayerId, dispatch]);

  useEffect(() => {
    clearBlockerMenuTimer();
    hadTransferPromptRef.current = false;
    cancelPendingTransferRef.current = false;
    lastTapRef.current = null;
    setActionMenu(null);
    setPendingUncontrolledMenu(null);
    setPendingAfterCancel(null);
    setPendingDiscardCardId(null);
  }, [game?.id, clearBlockerMenuTimer]);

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
      const entity = entitiesById[pendingUncontrolledMenu.entityId];
      const grouped = splitUncontrolledEntityActions(entity);
      if (grouped.influenceOut) {
        hadTransferPromptRef.current = false;
        setActionMenu({
          kind: 'UNCONTROLLED',
          x: pendingUncontrolledMenu.x,
          y: pendingUncontrolledMenu.y,
          title: pendingUncontrolledMenu.title,
          entityId: pendingUncontrolledMenu.entityId,
          activeTransferActionId: null,
          fallbackChoices: [],
        });
        setPendingUncontrolledMenu(null);
        return;
      }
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
        dismissActionMenu(true);
      }
    };
    window.addEventListener('keydown', onKeyDown);
    return () => {
      window.removeEventListener('keydown', onKeyDown);
    };
  }, [actionMenu, dismissActionMenu]);

  const hoveredEntity = hoveredEntityId ? (entitiesById[hoveredEntityId] ?? null) : null;
  const hoveredCard =
    hoveredEntity?.cardId ? (cardsById[hoveredEntity.cardId] ?? null) : null;
  const hoveredBlood = hoveredEntity ? readEntityAttr(hoveredEntity, 'blood') : null;
  const hoveredCounters = hoveredEntity ? readEntityAttr(hoveredEntity, 'counters') : null;
  const hoveredCorruptionTotal = hoveredEntity
    ? parseCorruptionCounters(readEntityAttr(hoveredEntity, 'corruptionCounters')).total
    : 0;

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
    setRendererError(null);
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
      })
      .catch((err: unknown) => {
        if (cancelled) {
          return;
        }
        const message = err instanceof Error ? err.message : String(err);
        console.error('Failed to initialize PixiJS table renderer:', err);
        setRendererError(message);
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
    entityTileAnchorsRef.current.clear();
    const scaledFont = (px: number) => Math.max(8, Math.round(px * textScale * 10) / 10);
    const headerH = Math.round(HEADER_H * Math.max(1, textScale));
    const zoneLabelH = Math.round(ZONE_LABEL_H * Math.max(1, textScale));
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
      tile.on('pointerdown', (event) => {
        if (event.button !== 0) {
          return;
        }
        event.stopPropagation();
        dismissActionMenu(true);

        const now = Date.now();
        if (candidateIds.has(entity.id)) {
          const canConfirmSingle = Boolean(
            game &&
              viewerPlayerId &&
              argumentPrompt &&
              canConfirmSingleEntityTarget(argumentPrompt, entity.id),
          );
          if (canConfirmSingle && isDoubleTap(lastTapRef.current, entity.id, now)) {
            lastTapRef.current = null;
            dispatch(clearPromptSelectedEntityIds());
            dispatch(
              sendGameMessage(
                buildProvideArgumentCommand(game!.id, viewerPlayerId!, argumentPrompt!, {
                  kind: 'ENTITIES',
                  entityIds: [entity.id],
                }),
              ),
            );
            dispatch(selectEntity(null));
            return;
          }
          lastTapRef.current = { targetId: entity.id, timestamp: now };
          if (
            game &&
            viewerPlayerId &&
            argumentPrompt &&
            canTargetEntityFromPrompt(argumentPrompt, entity.id)
          ) {
            const menuX = Math.max(8, Math.min(event.clientX, window.innerWidth - 250));
            const menuY = Math.max(8, Math.min(event.clientY, window.innerHeight - 190));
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
          const selectedEntity = selectedEntityId ? (entitiesById[selectedEntityId] ?? null) : null;
          if (selectedEntity && selectedEntity.id !== entity.id && game && viewerPlayerId) {
            const paired = findPairedActions(selectedEntity, entity);
            if (paired.length === 1) {
              lastTapRef.current = null;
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
              lastTapRef.current = null;
              const cardEntity = selectedEntity.region === 'HAND' ? selectedEntity : entity;
              const menuCard = cardEntity.cardId ? cardsById[cardEntity.cardId] : undefined;
              const menuX = Math.max(8, Math.min(event.clientX, window.innerWidth - 350));
              const menuY = Math.max(8, Math.min(event.clientY, window.innerHeight - 200));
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

          if (game && viewerPlayerId && !argumentPrompt && isEligibleBlocker(actionPrompt, entity.id)) {
            if (isDoubleTap(lastTapRef.current, entity.id, now)) {
              lastTapRef.current = null;
              clearBlockerMenuTimer();
              dispatch(
                sendGameMessage({
                  type: 'DECLARE_BLOCK',
                  gameId: game.id,
                  playerId: viewerPlayerId,
                  minionId: entity.id,
                }),
              );
              dispatch(selectEntity(null));
              return;
            }
            lastTapRef.current = { targetId: entity.id, timestamp: now };
            const menuX = Math.max(8, Math.min(event.clientX, window.innerWidth - 350));
            const menuY = Math.max(8, Math.min(event.clientY, window.innerHeight - 220));
            const menuTitle = krcgCard?.name ?? entity.cardId ?? entity.type;
            dispatch(selectEntity(entity.id));
            clearBlockerMenuTimer();
            blockerMenuTimerRef.current = globalThis.setTimeout(() => {
              blockerMenuTimerRef.current = null;
              setActionMenu({
                kind: 'BLOCKER',
                x: menuX,
                y: menuY,
                title: menuTitle,
                entityId: entity.id,
              });
            }, BLOCKER_MENU_DELAY_MS);
            return;
          }

          if (game && viewerPlayerId && !argumentPrompt && entity.region === 'HAND') {
            const { discardAction, playActions } = getHandCardContextActions(
              entity,
              game.attributes?.phase,
              entitiesById,
              viewerPlayer,
            );
            const totalActions = playActions.length + (discardAction ? 1 : 0);
            if (totalActions > 0) {
              lastTapRef.current = null;
              const estimatedHeight = Math.min(380, 56 + totalActions * 52);
              const menuX = Math.max(8, Math.min(event.clientX, window.innerWidth - 350));
              const menuY = Math.max(8, Math.min(event.clientY, window.innerHeight - estimatedHeight));
              dispatch(selectEntity(entity.id));
              setActionMenu({
                kind: 'HAND',
                x: menuX,
                y: menuY,
                title: krcgCard?.name ?? entity.cardId ?? entity.type,
                entityId: entity.id,
              });
              return;
            }
          }

          if (game && viewerPlayerId && !argumentPrompt && isPermanentInPlay(entity)) {
            const { permanentActions, handActions } = getPermanentInPlayActions(
              entity,
              entitiesById,
              viewerPlayer,
            );
            const totalActions = permanentActions.length + handActions.length;
            if (totalActions > 0) {
              lastTapRef.current = null;
              const estimatedHeight = Math.min(380, 56 + totalActions * 52);
              const menuX = Math.max(8, Math.min(event.clientX, window.innerWidth - 350));
              const menuY = Math.max(8, Math.min(event.clientY, window.innerHeight - estimatedHeight));
              dispatch(selectEntity(entity.id));
              setActionMenu({
                kind: 'PERMANENT',
                x: menuX,
                y: menuY,
                title: krcgCard?.name ?? entity.cardId ?? entity.type,
                entityId: entity.id,
              });
              return;
            }
          }

          if (selectedEntityId === entity.id) {
            lastTapRef.current = { targetId: entity.id, timestamp: now };
            dispatch(selectEntity(null));
            return;
          }

          if (game && viewerPlayerId && !argumentPrompt && getUncontrolledEntityActions(entity).length > 0) {
            lastTapRef.current = null;
            const grouped = splitUncontrolledEntityActions(entity);
            const menuX = Math.max(8, Math.min(event.clientX, window.innerWidth - 250));
            const menuY = Math.max(8, Math.min(event.clientY, window.innerHeight - 220));
            const menuTitle = krcgCard?.name ?? entity.cardId ?? entity.type;
            dispatch(selectEntity(entity.id));
            if (grouped.transferTo) {
              const fallbackChoices = [
                ...(grouped.influenceOut ? [grouped.influenceOut] : []),
                ...(grouped.transferFrom ? [grouped.transferFrom] : []),
                ...grouped.otherActions,
              ];
              hadTransferPromptRef.current = false;
              cancelPendingTransferRef.current = false;
              setActionMenu({
                kind: 'UNCONTROLLED',
                x: menuX,
                y: menuY,
                title: menuTitle,
                entityId: entity.id,
                activeTransferActionId: INFLUENCE_TO_ACTION_ID,
                fallbackChoices,
              });
              dispatch(
                sendGameMessage({
                  type: 'CHOOSE_GAME_ACTION',
                  gameId: game.id,
                  playerId: viewerPlayerId,
                  actionId: grouped.transferTo.actionId,
                  ...(grouped.transferTo.subjectId ? { subjectId: grouped.transferTo.subjectId } : {}),
                  ...(grouped.transferTo.providerId ? { providerId: grouped.transferTo.providerId } : {}),
                }),
              );
              return;
            }
            setActionMenu({
              kind: 'UNCONTROLLED',
              x: menuX,
              y: menuY,
              title: menuTitle,
              entityId: entity.id,
              activeTransferActionId: null,
              fallbackChoices: [],
            });
            return;
          }
        }

        lastTapRef.current = { targetId: entity.id, timestamp: now };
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
      const chosenTargetIdx = chosenTargetOrder.get(entity.id) ?? null;
      const isChosenTarget = chosenTargetIdx !== null;
      const isPaired = highlights.pairedIds.has(entity.id);
      const isActionable = highlights.actionableIds.has(entity.id);
      const entityRole: TableEntityRole | undefined = entityRoles[entity.id];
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

      const roleHighlightColor =
        entityRole === 'ACTING'
          ? 0xf59e0b
          : entityRole === 'BLOCKING'
            ? 0xe11d48
            : entityRole === 'TARGET'
              ? 0x38bdf8
              : null;

      if (isChosenTarget) {
        const chosenGlow = new Graphics();
        chosenGlow
          .roundRect(-3, -3, cardW + 6, cardH + 6, 9)
          .stroke({
            width: 4,
            color: 0x38bdf8,
            alpha: 0.9,
          });
        tile.addChild(chosenGlow);
      } else if (!selected && !isCandidate && (roleHighlightColor !== null || isPaired || isActionable)) {
        const glow = new Graphics();
        glow
          .roundRect(-2, -2, cardW + 4, cardH + 4, 8)
          .stroke({
            width: roleHighlightColor !== null ? 3.5 : 3,
            color: roleHighlightColor ?? (isPaired ? 0x38bdf8 : 0xf59e0b),
            alpha: roleHighlightColor !== null ? 0.68 : isPaired ? 0.5 : 0.35,
          });
        tile.addChild(glow);
      }

      const bg = new Graphics();
      bg.roundRect(0, 0, cardW, cardH, 6)
        .fill(faceDown ? 0x261d2e : inTorpor ? 0x351822 : 0x211a2c)
        .stroke({
          width: isChosenTarget
            ? 3
            : selected || isCandidate || roleHighlightColor !== null || isPaired || isActionable
              ? 2.5
              : 1.5,
          color: isChosenTarget
            ? 0x38bdf8
            : selected
              ? 0xd4a84f
              : isCandidate
                ? 0x38d9a9
                : roleHighlightColor !== null
                  ? roleHighlightColor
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
            fontSize: scaledFont(isOppScale ? 12 : 14),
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
            fontSize: scaledFont(isOppScale ? 12 : 13),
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
            fontSize: scaledFont(10),
            fontFamily: 'monospace',
          },
        });
        regionBadge.x = 6;
        regionBadge.y = cardH - Math.ceil(scaledFont(10)) - 8;
        tile.addChild(regionBadge);
      }

      const pillFont = scaledFont(isOppScale ? 10 : 11);
      let nextBadgeY = cardH - Math.ceil(pillFont) - 10;
      const isVampireInPlay =
        (entity.region === 'READY' || entity.region === 'TORPOR') &&
        (Boolean(krcgCard?.types?.includes('Vampire')) ||
          readEntityAttr(entity, 'type') === 'Vampire' ||
          readEntityAttr(entity, 'capacity') !== null);
      if (locked && !isVampireInPlay) {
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
      const isMerged = readEntityAttr(entity, 'merged') === 'true';
      if (isMerged && (texture || faceDown)) {
        drawBadgePill(tile, 'MERGED', 4, nextBadgeY, 0x3a2459, '#f5d0fe', 0xc084fc, cardW - 8, pillFont);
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

      const counterFontSize = scaledFont(12);
      const radius = Math.max(11, Math.round(counterFontSize));
      const centerX = cardW - radius - 4;
      const centerY = radius + 4;
      let topRightBadgeBottom: number | null = null;

      if (
        isOwnUncontrolled &&
        !Number.isNaN(bloodVal) &&
        bloodVal > 0 &&
        !Number.isNaN(capacityVal)
      ) {
        const label = `${bloodVal}/${capacityVal}`;
        const pillText = new Text({
          text: label,
          style: {
            fill: '#ffffff',
            fontSize: scaledFont(11.5),
            fontWeight: 'bold',
            fontFamily: 'sans-serif',
          },
        });
        const pillW = Math.max(32, Math.ceil(pillText.width) + 10);
        const pillH = Math.max(20, Math.ceil(pillText.height) + 6);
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
        topRightBadgeBottom = 4 + pillH;
      } else if (!Number.isNaN(bloodVal) && bloodVal > 0) {
        const badge = new Graphics();
        badge.circle(centerX, centerY, radius).fill(0xb83244).stroke({ width: 1, color: 0xf4e8d1 });
        tile.addChild(badge);

        const bloodText = new Text({
          text: String(bloodVal),
          style: { fill: '#ffffff', fontSize: counterFontSize, fontWeight: 'bold', fontFamily: 'sans-serif' },
        });
        bloodText.anchor.set(0.5);
        bloodText.x = centerX;
        bloodText.y = centerY;
        tile.addChild(bloodText);
        topRightBadgeBottom = centerY + radius;
      } else if (!Number.isNaN(lifeVal) && lifeVal > 0) {
        const badge = new Graphics();
        badge.circle(centerX, centerY, radius).fill(0x1c7c7d).stroke({ width: 1, color: 0xd9f7f7 });
        tile.addChild(badge);

        const lifeText = new Text({
          text: String(lifeVal),
          style: { fill: '#ffffff', fontSize: counterFontSize, fontWeight: 'bold', fontFamily: 'sans-serif' },
        });
        lifeText.anchor.set(0.5);
        lifeText.x = centerX;
        lifeText.y = centerY;
        tile.addChild(lifeText);
        topRightBadgeBottom = centerY + radius;
      } else if (!Number.isNaN(countersVal) && countersVal > 0) {
        const badge = new Graphics();
        badge.circle(centerX, centerY, radius).fill(0xb47d24).stroke({ width: 1, color: 0xfef3c7 });
        tile.addChild(badge);

        const countersText = new Text({
          text: String(countersVal),
          style: { fill: '#ffffff', fontSize: counterFontSize, fontWeight: 'bold', fontFamily: 'sans-serif' },
        });
        countersText.anchor.set(0.5);
        countersText.x = centerX;
        countersText.y = centerY;
        tile.addChild(countersText);
        topRightBadgeBottom = centerY + radius;
      }

      const corruptionSummary = parseCorruptionCounters(
        readEntityAttr(entity, 'corruptionCounters'),
      );
      if (corruptionSummary.total > 0) {
        const corruptionCenterY =
          topRightBadgeBottom !== null ? topRightBadgeBottom + radius + 3 : centerY;
        const corruptionBadge = new Graphics();
        corruptionBadge
          .circle(centerX, corruptionCenterY, radius)
          .fill(0x16803c)
          .stroke({ width: 1, color: 0xdcfce7 });
        tile.addChild(corruptionBadge);

        const corruptionText = new Text({
          text: String(corruptionSummary.total),
          style: {
            fill: '#ffffff',
            fontSize: counterFontSize,
            fontWeight: 'bold',
            fontFamily: 'sans-serif',
          },
        });
        corruptionText.anchor.set(0.5);
        corruptionText.x = centerX;
        corruptionText.y = corruptionCenterY;
        tile.addChild(corruptionText);
      }

      if (isChosenTarget) {
        const showNumber =
          chosenTargetOrder.size > 1 ||
          (argumentPrompt?.spec?.kind === 'ENTITY_CHOICE' && argumentPrompt.spec.maxSelections > 1);
        const chosenLabel = showNumber
          ? t('table.chosenTargetNumberedBadge', { index: chosenTargetIdx })
          : t('table.chosenTargetBadge');
        drawBadgePill(
          tile,
          chosenLabel,
          4,
          4,
          0x0b3a53,
          '#e0f2fe',
          0x38bdf8,
          Math.max(54, cardW - 34),
          scaledFont(isOppScale ? 9.5 : 10.5),
        );
      } else if (entityRole) {
        const roleBg =
          entityRole === 'ACTING'
            ? 0x4a310d
            : entityRole === 'BLOCKING'
              ? 0x541326
              : 0x10344a;
        const roleBorder =
          entityRole === 'ACTING'
            ? 0xf59e0b
            : entityRole === 'BLOCKING'
              ? 0xf43f5e
              : 0x38bdf8;
        const roleText =
          entityRole === 'ACTING'
            ? '#fde68a'
            : entityRole === 'BLOCKING'
              ? '#fecdd3'
              : '#bae6fd';
        drawBadgePill(
          tile,
          t(`table.entityRoles.${entityRole}`),
          4,
          4,
          roleBg,
          roleText,
          roleBorder,
          Math.max(48, cardW - 34),
          scaledFont(isOppScale ? 9.5 : 10.5),
        );
      }

      const effectLevelBadge = formatPixiEffectLevelBadge(entity, krcgCard?.disciplines);
      if (effectLevelBadge) {
        const hasTopLeftBadge = isChosenTarget || Boolean(entityRole);
        const levelY = hasTopLeftBadge ? 21 : 4;
        const levelBg = effectLevelBadge.isSuperior ? 0x452c05 : 0x162b40;
        const levelFg = effectLevelBadge.isSuperior ? '#fde68a' : '#bae6fd';
        const levelBorder = effectLevelBadge.isSuperior ? 0xf59e0b : 0x38bdf8;
        drawBadgePill(
          tile,
          effectLevelBadge.label,
          4,
          levelY,
          levelBg,
          levelFg,
          levelBorder,
          Math.max(32, cardW - 34),
          scaledFont(isOppScale ? 9 : 10),
        );
      }

      parent.addChild(tile);
      entityTileAnchorsRef.current.set(entity.id, tile);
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
      const chosenPlayerIdx = chosenTargetOrder.get(seat.player.id) ?? null;
      const isChosenPlayer = chosenPlayerIdx !== null;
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
          width: isChosenPlayer
            ? 3
            : isSelectedPlayer || isCandidatePlayer || isActive || hasImpulse
              ? 2
              : 1,
          color: isChosenPlayer
            ? 0x38bdf8
            : isSelectedPlayer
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
        seatBox.on('pointerdown', (event) => {
          if (event.button !== 0) {
            return;
          }
          event.stopPropagation();
          dismissActionMenu(true);
          const now = Date.now();
          const canConfirmSingle = Boolean(
            game &&
              viewerPlayerId &&
              argumentPrompt &&
              canConfirmSingleEntityTarget(argumentPrompt, seat.player.id),
          );
          if (canConfirmSingle && isDoubleTap(lastTapRef.current, seat.player.id, now)) {
            lastTapRef.current = null;
            dispatch(clearPromptSelectedEntityIds());
            dispatch(
              sendGameMessage(
                buildProvideArgumentCommand(game!.id, viewerPlayerId!, argumentPrompt!, {
                  kind: 'ENTITIES',
                  entityIds: [seat.player.id],
                }),
              ),
            );
            dispatch(selectEntity(null));
            return;
          }
          lastTapRef.current = { targetId: seat.player.id, timestamp: now };
          if (
            game &&
            viewerPlayerId &&
            argumentPrompt &&
            canTargetEntityFromPrompt(argumentPrompt, seat.player.id)
          ) {
            const menuX = Math.max(8, Math.min(event.clientX, window.innerWidth - 250));
            const menuY = Math.max(8, Math.min(event.clientY, window.innerHeight - 190));
            setActionMenu({
              kind: 'TARGET',
              x: menuX,
              y: menuY,
              title: readPlayerName(seat.player),
              entityId: seat.player.id,
              prompt: argumentPrompt,
            });
            return;
          }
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

      const statusBadges = [
        isActive ? t('table.activeBadge') : '',
        hasImpulse ? t('table.impulseBadge') : '',
        isChosenPlayer
          ? t('table.chosenTargetBadge')
          : isCandidatePlayer
            ? t('table.targetBadge')
            : '',
      ]
        .filter(Boolean)
        .join(' ');

      const headlineSegments = buildPlayerHeadlineSegments({
        player: seat.player,
        phase: game?.attributes?.phase,
        isActive,
        statusBadges,
        t,
      });

      const narrowHeader = seatW < 520;
      const headerFill = isCandidatePlayer
        ? '#6ee7c2'
        : hasImpulse
          ? '#ff9aa8'
          : isActive
            ? '#f0c878'
            : '#dfd6ea';
      const headerFontSize = scaledFont(narrowHeader ? 14 : 15);
      const headerFontWeight = isCandidatePlayer || isActive || hasImpulse ? 'bold' : 'normal';
      const headerStartX = scale.pad + pillW + 8;
      const headerRow = new Container();
      headerRow.x = headerStartX;
      let cursorX = 0;

      headlineSegments.forEach((seg, segIdx) => {
        if (segIdx > 0) {
          const sep = new Text({
            text: ' · ',
            style: {
              fill: headerFill,
              fontSize: headerFontSize,
              fontWeight: headerFontWeight,
              fontFamily: 'system-ui, sans-serif',
            },
          });
          sep.x = cursorX;
          headerRow.addChild(sep);
          cursorX += sep.width;
        }

        const segText = new Text({
          text: seg.label,
          style: {
            fill: seg.hasExplanations ? '#ffe29a' : headerFill,
            fontSize: headerFontSize,
            fontWeight: headerFontWeight,
            fontFamily: 'system-ui, sans-serif',
          },
        });

        if (seg.tooltip) {
          const segBox = new Container();
          segBox.x = cursorX;
          segBox.addChild(segText);
          if (seg.hasExplanations) {
            const underline = new Graphics();
            const y = Math.ceil(segText.height);
            for (let dx = 0; dx < segText.width; dx += 4) {
              underline.rect(dx, y, 2, 1.2).fill({ color: 0xf0c878, alpha: 0.9 });
            }
            segBox.addChild(underline);
          }
          segBox.eventMode = 'static';
          segBox.cursor = 'help';
          const tooltipText = seg.tooltip;
          segBox.on('pointerover', (event) => {
            setHoveredHeadlineTooltip({
              text: tooltipText,
              x: event.clientX,
              y: event.clientY,
            });
          });
          segBox.on('pointermove', (event) => {
            setHoveredHeadlineTooltip({
              text: tooltipText,
              x: event.clientX,
              y: event.clientY,
            });
          });
          segBox.on('pointerout', () => {
            setHoveredHeadlineTooltip(null);
          });
          headerRow.addChild(segBox);
        } else {
          segText.x = cursorX;
          headerRow.addChild(segText);
        }

        cursorX += segText.width;
      });

      headerRow.y = Math.max(4, Math.round((headerH - headerRow.height) / 2));
      seatContainer.addChild(headerRow);

      if (hasEdge) {
        const edgeIconSize = Math.max(22, Math.round(headerH - 6));
        const edgeBadge = new Container();
        edgeBadge.x = Math.max(headerStartX + 8, seatW - scale.pad - edgeIconSize);
        edgeBadge.y = Math.max(2, Math.round((headerH - edgeIconSize) / 2));

        const edgeTex = requestTexture(EDGE_TOKEN_URL);
        if (edgeTex) {
          const edgeSprite = new Sprite(edgeTex);
          edgeSprite.x = 0;
          edgeSprite.y = 0;
          edgeSprite.width = edgeIconSize;
          edgeSprite.height = edgeIconSize;
          edgeBadge.addChild(edgeSprite);
        } else {
          const fallbackCoin = new Graphics();
          fallbackCoin
            .circle(edgeIconSize / 2, edgeIconSize / 2, edgeIconSize / 2 - 1)
            .fill(0x5c1824)
            .stroke({ width: 1.5, color: 0xd4a84f });
          edgeBadge.addChild(fallbackCoin);
        }

        const edgeTooltip = t('table.edge');
        edgeBadge.eventMode = 'static';
        edgeBadge.cursor = 'help';
        edgeBadge.on('pointerover', (event) => {
          setHoveredHeadlineTooltip({
            text: edgeTooltip,
            x: event.clientX,
            y: event.clientY,
          });
        });
        edgeBadge.on('pointermove', (event) => {
          setHoveredHeadlineTooltip({
            text: edgeTooltip,
            x: event.clientX,
            y: event.clientY,
          });
        });
        edgeBadge.on('pointerout', () => {
          setHoveredHeadlineTooltip(null);
        });
        seatContainer.addChild(edgeBadge);
      }

      // Header divider
      const headerLine = new Graphics();
      headerLine.moveTo(4, headerH).lineTo(seatW - 4, headerH).stroke({ width: 1, color: 0x2c223b });
      seatContainer.addChild(headerLine);

      const pileMetrics = computePileColumnMetrics(scale);
      const pileColX = seatW - pileMetrics.colW;
      const innerW = Math.max(scale.cardW, pileColX - scale.pad * 2);
      const row1Y = headerH;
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
        .moveTo(pileColX, headerH + 2)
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
          fontSize: scaledFont(12),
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
          drawCardTile(seatContainer, entity, cardX, row1Y + zoneLabelH, scale.cardW, scale.cardH, krcg);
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
          fontSize: scaledFont(12),
          fontWeight: 'bold',
          fontFamily: 'monospace',
        },
      });
      readyLabel.x = scale.pad;
      readyLabel.y = row2Y + 3;
      seatContainer.addChild(readyLabel);

      if (seat.readyMinions.length > 0) {
        const readyPositions = computeCardRowPositions(seat.readyMinions.length, scale.cardW, scale.gap, innerW);
        const readyHostY = row2Y + zoneLabelH + metrics.readyMaxAttach * scale.attachPeek;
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
          fontSize: scaledFont(12),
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
          fontSize: scaledFont(12),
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
        const row3HostY = row3Y + zoneLabelH + metrics.torporMaxAttach * scale.attachPeek;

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
              fontSize: scaledFont(11),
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
          scaledFont(9.5),
        );
        const countFont = scaledFont(11);
        drawBadgePill(
          pileTile,
          String(count),
          3,
          pileMetrics.pileH - Math.ceil(countFont) - 9,
          0x16101d,
          '#ffd982',
          0xd4a84f,
          pileMetrics.pileW - 6,
          countFont,
        );

        if (isAshHeapPile) {
          pileTile.eventMode = 'static';
          pileTile.cursor = 'pointer';
          pileTile.on('pointerdown', (event) => {
            if (event.button !== 0) {
              return;
            }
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

      const libY = headerH + pileMetrics.pilePad;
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
          fontSize: scaledFont(17),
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
    const oustedStripH = ousted.length > 0 ? Math.round(32 * Math.max(1, textScale)) : 0;

    const topMetrics = topRow.map((s) => measureSeat(s, oppScale, headerH, zoneLabelH));
    const topTierH = topMetrics.length > 0 ? Math.max(...topMetrics.map((m) => m.totalH)) : 0;

    const middleMetrics = middleRow.map((s) => measureSeat(s, oppScale, headerH, zoneLabelH));
    const middleTierH = middleMetrics.length > 0 ? Math.max(...middleMetrics.map((m) => m.totalH)) : 0;

    const mineMetrics = mine ? measureSeat(mine, mineScale, headerH, zoneLabelH) : null;
    const mineTierH = mineMetrics ? mineMetrics.totalH : 0;

    const handDockH = handCardH + Math.round(46 * Math.max(1, textScale));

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
    stageHitBg.on('pointerdown', (event) => {
      if (event.button !== 0) {
        return;
      }
      lastTapRef.current = null;
      dismissActionMenu(true);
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
          fontSize: scaledFont(13),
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
        fontSize: scaledFont(14),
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
    actionPrompt,
    appReady,
    argumentPrompt,
    candidateIds,
    cardScale,
    cardsById,
    chosenTargetOrder,
    clearBlockerMenuTimer,
    connectionStatus,
    dismissActionMenu,
    dispatch,
    entitiesById,
    entityRoles,
    game,
    highlights,
    i18n.language,
    lockedAngleDeg,
    selectedEntityId,
    t,
    tableProjection,
    textScale,
    textureRevision,
    viewerPlayer,
    viewerPlayerId,
    viewportSize,
  ]);

  const ashHeapModalSeat = ashHeapModalPlayerId
    ? (tableProjection.seats.find((seat) => seat.player.id === ashHeapModalPlayerId) ?? null)
    : null;

  const renderActionMenuChoice = (
    choice: ClientChooseAction,
    opts?: {
      card?: KrcgCard;
      hideSubjectId?: string | null;
      allChoices?: ClientChooseAction[];
      choiceIndex?: number;
      playFromHand?: boolean;
    },
  ) => {
    const display = buildActionMenuChoiceDisplay(choice, {
      entitiesById,
      cardsById,
      t,
      card: opts?.card,
      hideSubjectId: opts?.hideSubjectId,
      viewerPlayerId,
      allChoices: opts?.allChoices,
      choiceIndex: opts?.choiceIndex,
      playFromHand: opts?.playFromHand,
    });
    return (
      <span className="card-action-menu-item-body">
        <span className="card-action-menu-item-header">
          <PlayModeBadge
            effectLevel={display.effectLevel}
            disciplines={display.disciplines}
            fallbackCardDisciplines={display.fallbackCardDisciplines}
            failedIconUrls={failedMenuIconUrls}
            onIconError={markMenuIconFailed}
          />
          <span className="card-action-menu-item-title">
            {display.subjectPrefix ? `${display.subjectPrefix}: ${display.title}` : display.title}
          </span>
        </span>
        {display.summary && (
          <span className="card-action-menu-item-summary">{display.summary}</span>
        )}
      </span>
    );
  };

  return (
    <div
      ref={wrapperRef}
      className="pixi-table-wrapper"
      onMouseLeave={() => {
        setHoveredEntityId(null);
        setHoveredHeadlineTooltip(null);
      }}
    >
      <div
        ref={containerRef}
        className="pixi-table-host"
        onScroll={() => setHoveredHeadlineTooltip(null)}
      />

      {rendererError && (
        <div className="pixi-renderer-error" role="alert">
          Table renderer failed to initialize: {rendererError}
        </div>
      )}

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
          actionMenu.activeTransferActionId !== null ||
          getUncontrolledEntityActions(entitiesById[actionMenu.entityId]).length > 0) &&
        (actionMenu.kind !== 'BLOCKER' || isEligibleBlocker(actionPrompt, actionMenu.entityId)) &&
        (actionMenu.kind !== 'PERMANENT' ||
          (() => {
            const grouped = getPermanentInPlayActions(
              entitiesById[actionMenu.entityId],
              entitiesById,
              viewerPlayer,
            );
            return grouped.permanentActions.length + grouped.handActions.length > 0;
          })()) &&
        (actionMenu.kind !== 'HAND' ||
          (() => {
            const handMenu = getHandCardContextActions(
              entitiesById[actionMenu.entityId],
              game.attributes?.phase,
              entitiesById,
              viewerPlayer,
            );
            return Boolean(handMenu.discardAction || handMenu.playActions.length > 0);
          })()) && (
        <div
          className="card-action-menu-backdrop"
          onPointerDown={() => {
            dismissActionMenu(true);
          }}
        >
          <div
            className="card-action-menu"
            role="menu"
            aria-label={actionMenu.title}
            style={{ left: actionMenu.x, top: actionMenu.y }}
            onPointerDown={(event) => event.stopPropagation()}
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
                    {renderActionMenuChoice(choice, {
                      card: actionMenu.card,
                      hideSubjectId: actionMenu.sourceEntityId ?? null,
                      allChoices: actionMenu.choices,
                      choiceIndex: idx,
                    })}
                  </button>
                ))
              ) : actionMenu.kind === 'UNCONTROLLED' ? (
                actionMenu.activeTransferActionId !== null ? (
                  <>
                    {argumentPrompt &&
                    argumentPrompt.gameActionDefinitionId === actionMenu.activeTransferActionId &&
                    argumentPrompt.spec?.kind === 'NUMBER_RANGE' ? (
                      <div className="card-action-menu-transfer-section">
                        <div className="card-action-menu-section-label">
                          {actionMenu.activeTransferActionId === INFLUENCE_FROM_ACTION_ID
                            ? t('table.contextMenu.transferFromRange', {
                                min: argumentPrompt.spec.min,
                                max: argumentPrompt.spec.max,
                              })
                            : t('table.contextMenu.transferToRange', {
                                min: argumentPrompt.spec.min,
                                max: argumentPrompt.spec.max,
                              })}
                        </div>
                        <div className="card-action-menu-amount-grid">
                          {buildNumberRangeValues(argumentPrompt.spec).map((amount) => (
                            <button
                              key={amount}
                              type="button"
                              role="menuitem"
                              className="card-action-menu-amount-btn"
                              onClick={() => {
                                hadTransferPromptRef.current = false;
                                setPendingUncontrolledMenu({
                                  entityId: actionMenu.entityId,
                                  x: actionMenu.x,
                                  y: actionMenu.y,
                                  title: actionMenu.title,
                                  dispatchedSequence: lastSequence,
                                });
                                setActionMenu(null);
                                dispatch(
                                  sendGameMessage(
                                    buildProvideArgumentCommand(
                                      game.id,
                                      viewerPlayerId,
                                      argumentPrompt,
                                      { kind: 'NUMBER', value: amount },
                                    ),
                                  ),
                                );
                              }}
                            >
                              {actionMenu.activeTransferActionId === INFLUENCE_FROM_ACTION_ID
                                ? `-${amount}`
                                : `+${amount}`}
                            </button>
                          ))}
                        </div>
                      </div>
                    ) : (
                      <div className="card-action-menu-loading">
                        {t('table.contextMenu.loadingOptions')}
                      </div>
                    )}

                    {actionMenu.fallbackChoices.length > 0 && (
                      <>
                        <div className="card-action-menu-divider" />
                        {actionMenu.fallbackChoices.map((choice, idx) => (
                          <button
                            key={`${choice.actionId}-${choice.subjectId ?? ''}-${choice.providerId ?? ''}-${idx}`}
                            type="button"
                            role="menuitem"
                            className="card-action-menu-item"
                            onClick={() => {
                              const isTransferSwitch =
                                choice.actionId === INFLUENCE_TO_ACTION_ID ||
                                choice.actionId === INFLUENCE_FROM_ACTION_ID;
                              const nextFallbacks = [
                                ...actionMenu.fallbackChoices.filter((c) => c !== choice),
                                {
                                  actionId: actionMenu.activeTransferActionId!,
                                  subjectId: actionMenu.entityId,
                                  providerId: null,
                                },
                              ];
                              if (argumentPrompt && isUncontrolledTransferPrompt(argumentPrompt)) {
                                dispatch(
                                  sendGameMessage({
                                    type: 'CANCEL_GAME_ACTION',
                                    gameId: game.id,
                                    playerId: viewerPlayerId,
                                    gameActionId: argumentPrompt.gameActionId,
                                  }),
                                );
                              } else {
                                cancelPendingTransferRef.current = true;
                              }
                              hadTransferPromptRef.current = false;
                              setActionMenu(null);
                              setPendingAfterCancel({
                                choice,
                                ...(isTransferSwitch
                                  ? {
                                      reopenTransferMenu: {
                                        entityId: actionMenu.entityId,
                                        x: actionMenu.x,
                                        y: actionMenu.y,
                                        title: actionMenu.title,
                                        fallbackChoices: nextFallbacks,
                                      },
                                    }
                                  : {}),
                              });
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
                        ))}
                      </>
                    )}
                  </>
                ) : (
                  getUncontrolledEntityActions(entitiesById[actionMenu.entityId]).map((choice, idx) => (
                    <button
                      key={`${choice.actionId}-${choice.subjectId ?? ''}-${choice.providerId ?? ''}-${idx}`}
                      type="button"
                      role="menuitem"
                      className="card-action-menu-item"
                      onClick={() => {
                        const isTransfer =
                          choice.actionId === INFLUENCE_TO_ACTION_ID ||
                          choice.actionId === INFLUENCE_FROM_ACTION_ID;
                        if (isTransfer) {
                          const allChoices = getUncontrolledEntityActions(
                            entitiesById[actionMenu.entityId],
                          );
                          hadTransferPromptRef.current = false;
                          cancelPendingTransferRef.current = false;
                          setActionMenu({
                            ...actionMenu,
                            activeTransferActionId: choice.actionId,
                            fallbackChoices: allChoices.filter((c) => c.actionId !== choice.actionId),
                          });
                        } else {
                          setActionMenu(null);
                          dispatch(selectEntity(null));
                        }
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
                )
              ) : actionMenu.kind === 'BLOCKER' ? (
                <>
                  <button
                    type="button"
                    role="menuitem"
                    className="card-action-menu-item is-primary"
                    onClick={() => {
                      dispatch(
                        sendGameMessage({
                          type: 'DECLARE_BLOCK',
                          gameId: game.id,
                          playerId: viewerPlayerId,
                          minionId: actionMenu.entityId,
                        }),
                      );
                      setActionMenu(null);
                      dispatch(selectEntity(null));
                    }}
                  >
                    {t('table.contextMenu.declareBlock')}
                  </button>
                  {(entitiesById[actionMenu.entityId]?.usableGameActions ?? []).map((choice, idx) => (
                    <button
                      key={`blocker-act-${choice.actionId}-${choice.subjectId ?? ''}-${choice.providerId ?? ''}-${idx}`}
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
                      {renderActionMenuChoice(choice, {
                        hideSubjectId: actionMenu.entityId,
                      })}
                    </button>
                  ))}
                  {actionPrompt?.canDeclineBlocks && (
                    <>
                      <div className="card-action-menu-divider" />
                      <button
                        type="button"
                        role="menuitem"
                        className="card-action-menu-item"
                        onClick={() => {
                          dispatch(
                            sendGameMessage({
                              type: 'DECLINE_BLOCKS',
                              gameId: game.id,
                              playerId: viewerPlayerId,
                            }),
                          );
                          setActionMenu(null);
                          dispatch(selectEntity(null));
                        }}
                      >
                        {t('actionPanel.actionWindow.declineBlocks')}
                      </button>
                    </>
                  )}
                </>
              ) : actionMenu.kind === 'HAND' ? (
                (() => {
                  const handEntity = entitiesById[actionMenu.entityId];
                  const handCard = handEntity?.cardId ? cardsById[handEntity.cardId] : undefined;
                  const { discardAction, playActions } = getHandCardContextActions(
                    handEntity,
                    game.attributes?.phase,
                    entitiesById,
                    viewerPlayer,
                  );
                  return (
                    <>
                      {playActions.map((choice, idx) => (
                        <button
                          key={`hand-play-${choice.actionId}-${choice.subjectId ?? ''}-${choice.providerId ?? ''}-${idx}`}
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
                          {renderActionMenuChoice(choice, {
                            card: handCard,
                            hideSubjectId: actionMenu.entityId,
                            allChoices: playActions,
                            choiceIndex: idx,
                            playFromHand: true,
                          })}
                        </button>
                      ))}
                      {playActions.length > 0 && discardAction && (
                        <div className="card-action-menu-divider" />
                      )}
                      {discardAction && (
                        <button
                          type="button"
                          role="menuitem"
                          className="card-action-menu-item"
                          onClick={() => {
                            setPendingDiscardCardId(actionMenu.entityId);
                            dispatch(
                              sendGameMessage({
                                type: 'CHOOSE_GAME_ACTION',
                                gameId: game.id,
                                playerId: viewerPlayerId,
                                actionId: discardAction.actionId,
                                ...(discardAction.subjectId
                                  ? { subjectId: discardAction.subjectId }
                                  : {}),
                                ...(discardAction.providerId
                                  ? { providerId: discardAction.providerId }
                                  : {}),
                              }),
                            );
                            setActionMenu(null);
                            dispatch(selectEntity(null));
                          }}
                        >
                          {t('standardActions.standard_discard_card')}
                        </button>
                      )}
                    </>
                  );
                })()
              ) : actionMenu.kind === 'PERMANENT' ? (
                (() => {
                  const { permanentActions, handActions } = getPermanentInPlayActions(
                    entitiesById[actionMenu.entityId],
                    entitiesById,
                    viewerPlayer,
                  );
                  const renderChoiceButton = (choice: ClientChooseAction, idx: number, prefix: string) => (
                    <button
                      key={`${prefix}-${choice.actionId}-${choice.subjectId ?? ''}-${choice.providerId ?? ''}-${idx}`}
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
                      {renderActionMenuChoice(choice, {
                        hideSubjectId: actionMenu.entityId,
                      })}
                    </button>
                  );
                  return (
                    <>
                      {permanentActions.map((choice, idx) =>
                        renderChoiceButton(choice, idx, 'perm'),
                      )}
                      {permanentActions.length > 0 && handActions.length > 0 && (
                        <div className="card-action-menu-divider" />
                      )}
                      {handActions.map((choice, idx) =>
                        renderChoiceButton(choice, idx, 'hand'),
                      )}
                    </>
                  );
                })()
              ) : (
                (() => {
                  const targetSpec =
                    actionMenu.prompt.spec?.kind === 'ENTITY_CHOICE'
                      ? actionMenu.prompt.spec
                      : null;
                  const targetVerb = resolveTargetMenuVerb(actionMenu.prompt, cardsById, t);
                  const isMultiTarget = Boolean(targetSpec && targetSpec.maxSelections > 1);
                  if (!isMultiTarget || !targetSpec) {
                    return (
                      <>
                        <button
                          type="button"
                          role="menuitem"
                          className="card-action-menu-item"
                          onClick={() => {
                            dispatch(clearPromptSelectedEntityIds());
                            dispatch(
                              sendGameMessage(
                                buildProvideArgumentCommand(
                                  game.id,
                                  viewerPlayerId,
                                  actionMenu.prompt,
                                  {
                                    kind: 'ENTITIES',
                                    entityIds: [actionMenu.entityId],
                                  },
                                ),
                              ),
                            );
                            setActionMenu(null);
                            dispatch(selectEntity(null));
                          }}
                        >
                          {targetVerb.label}
                        </button>
                      </>
                    );
                  }

                  const alreadyChosen = promptSelectedEntityIds.includes(actionMenu.entityId);
                  const nextIfAdded = alreadyChosen
                    ? promptSelectedEntityIds
                    : togglePromptTargetSelection(
                        promptSelectedEntityIds,
                        actionMenu.entityId,
                        targetSpec.maxSelections,
                      );
                  const canAddMore =
                    !alreadyChosen && promptSelectedEntityIds.length < targetSpec.maxSelections;
                  const reachesMax = canAddMore && nextIfAdded.length === targetSpec.maxSelections;
                  const canConfirmAfterAdd =
                    canAddMore &&
                    nextIfAdded.length >= targetSpec.minSelections &&
                    nextIfAdded.length <= targetSpec.maxSelections;
                  const canConfirmCurrent =
                    promptSelectedEntityIds.length >= targetSpec.minSelections &&
                    promptSelectedEntityIds.length <= targetSpec.maxSelections &&
                    promptSelectedEntityIds.length > 0;

                  const submitTargets = (ids: string[]) => {
                    dispatch(clearPromptSelectedEntityIds());
                    dispatch(
                      sendGameMessage(
                        buildProvideArgumentCommand(game.id, viewerPlayerId, actionMenu.prompt, {
                          kind: 'ENTITIES',
                          entityIds: ids,
                        }),
                      ),
                    );
                    setActionMenu(null);
                    dispatch(selectEntity(null));
                  };

                  return (
                    <>
                      {reachesMax && (
                        <button
                          type="button"
                          role="menuitem"
                          className="card-action-menu-item"
                          onClick={() => submitTargets(nextIfAdded)}
                        >
                          {targetVerb.isSpecific
                            ? t('table.contextMenu.targetAndConfirmVerb', {
                                verb: targetVerb.label,
                                count: nextIfAdded.length,
                                max: targetSpec.maxSelections,
                              })
                            : t('table.contextMenu.targetAndConfirm', {
                                count: nextIfAdded.length,
                                max: targetSpec.maxSelections,
                              })}
                        </button>
                      )}
                      {canAddMore && !reachesMax && (
                        <button
                          type="button"
                          role="menuitem"
                          className="card-action-menu-item"
                          onClick={() => {
                            dispatch(
                              togglePromptEntityTarget({
                                entityId: actionMenu.entityId,
                                maxSelections: targetSpec.maxSelections,
                              }),
                            );
                            setActionMenu(null);
                            dispatch(selectEntity(null));
                          }}
                        >
                          {targetVerb.isSpecific
                            ? t('table.contextMenu.selectTargetVerb', {
                                verb: targetVerb.label,
                                count: nextIfAdded.length,
                                max: targetSpec.maxSelections,
                              })
                            : t('table.contextMenu.selectTarget', {
                                count: nextIfAdded.length,
                                max: targetSpec.maxSelections,
                              })}
                        </button>
                      )}
                      {!reachesMax && canConfirmAfterAdd && (
                        <button
                          type="button"
                          role="menuitem"
                          className="card-action-menu-item"
                          onClick={() => submitTargets(nextIfAdded)}
                        >
                          {targetVerb.isSpecific
                            ? t('table.contextMenu.targetAndConfirmCountVerb', {
                                verb: targetVerb.label,
                                count: nextIfAdded.length,
                              })
                            : t('table.contextMenu.targetAndConfirmCount', {
                                count: nextIfAdded.length,
                              })}
                        </button>
                      )}
                      {alreadyChosen && (
                        <button
                          type="button"
                          role="menuitem"
                          className="card-action-menu-item"
                          onClick={() => {
                            dispatch(
                              togglePromptEntityTarget({
                                entityId: actionMenu.entityId,
                                maxSelections: targetSpec.maxSelections,
                              }),
                            );
                            setActionMenu(null);
                            dispatch(selectEntity(null));
                          }}
                        >
                          {t('table.contextMenu.removeTarget')}
                        </button>
                      )}
                      {!canAddMore && canConfirmCurrent && (
                        <button
                          type="button"
                          role="menuitem"
                          className="card-action-menu-item"
                          onClick={() => submitTargets(promptSelectedEntityIds)}
                        >
                          {t('table.contextMenu.confirmTargets', {
                            count: promptSelectedEntityIds.length,
                          })}
                        </button>
                      )}
                    </>
                  );
                })()
              )}
            </div>
          </div>
        </div>
      )}

      {hoveredHeadlineTooltip && (
        <div
          className="table-stat-tooltip"
          role="tooltip"
          style={{
            left: Math.min(
              hoveredHeadlineTooltip.x + 12,
              (typeof window !== 'undefined' ? window.innerWidth : 1280) - 292,
            ),
            top: Math.min(
              hoveredHeadlineTooltip.y + 16,
              (typeof window !== 'undefined' ? window.innerHeight : 800) - 140,
            ),
          }}
        >
          {hoveredHeadlineTooltip.text}
        </div>
      )}

      {hoveredEntity && hoveredCard?.url && (
        <div className="card-hover-preview" role="tooltip">
          <img src={hoveredCard.url} alt={hoveredCard.name} />
          <div className="card-hover-title">
            <span>{hoveredCard.name}</span>
            {readEntityAttr(hoveredEntity, 'effectLevel') && (
              <PlayModeBadge
                effectLevel={readEntityAttr(hoveredEntity, 'effectLevel')}
                disciplines={parseEntityEffectDisciplines(hoveredEntity)}
                fallbackCardDisciplines={hoveredCard.disciplines}
                failedIconUrls={failedMenuIconUrls}
                onIconError={markMenuIconFailed}
              />
            )}
          </div>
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
            {hoveredCorruptionTotal > 0
              ? ` · ${t('table.hover.corruption', { count: hoveredCorruptionTotal })}`
              : ''}
            {readEntityAttr(hoveredEntity, 'merged') === 'true'
              ? ` · ${t('table.hover.merged')}`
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
