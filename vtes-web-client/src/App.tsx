import {
  useCallback,
  useEffect,
  useRef,
  useState,
  type CSSProperties,
  type KeyboardEvent,
  type PointerEvent as ReactPointerEvent,
} from 'react';
import { useTranslation } from 'react-i18next';

import { ActionPanel } from './components/ActionPanel';
import { ConnectionBar } from './components/ConnectionBar';
import { LobbyPanel } from './components/LobbyPanel';
import { PixiTableCanvas } from './components/PixiTableCanvas';
import { SecretChoiceModal } from './components/SecretChoiceModal';
import { ScenarioBuilderPanel } from './components/ScenarioBuilderPanel';
import { DEFAULT_WS_URL, KRCG_DATA_URL } from './config';
import i18n from './i18n';
import { useAppDispatch, useAppSelector } from './store';
import { loadKrcgCards } from './store/cardsSlice';
import { setViewMode } from './store/lobbySlice';
import { connectWs } from './store/wsMiddleware';
import {
  clampSidebarWidthPx,
  DEFAULT_SIDEBAR_WIDTH_PX,
  MAX_SIDEBAR_WIDTH_PX,
  MIN_SIDEBAR_WIDTH_PX,
  setSidebarWidthPx,
} from './store/settingsSlice';

const KRCG_URL = KRCG_DATA_URL;
const MIN_CANVAS_WIDTH_PX = 360;
const RESIZER_WIDTH_PX = 6;
const KEYBOARD_RESIZE_STEP_PX = 20;
const KEYBOARD_RESIZE_FAST_STEP_PX = 50;

function parseGameHash(): { gameId: string; asSpectator: boolean } | null {
  if (typeof window === 'undefined') {
    return null;
  }
  const match = /^#\/game\/([^/?#]+)(?:\?(.*))?$/.exec(window.location.hash);
  if (!match) {
    return null;
  }
  const gameId = decodeURIComponent(match[1]).trim();
  if (!gameId) {
    return null;
  }
  const params = new URLSearchParams(match[2] ?? '');
  return { gameId, asSpectator: params.get('spectator') === '1' };
}

export function App() {
  const { t } = useTranslation();
  const dispatch = useAppDispatch();
  const viewMode = useAppSelector((state) => state.lobby.viewMode);
  const authUser = useAppSelector((state) => state.auth.user);
  const sessionChecked = useAppSelector((state) => state.auth.sessionChecked);
  const subscribedGameId = useAppSelector((state) => state.game.subscribedGameId);
  const asSpectator = useAppSelector((state) => state.game.asSpectator);
  const connectionStatus = useAppSelector((state) => state.game.connectionStatus);
  const language = useAppSelector((state) => state.settings.language);
  const textScale = useAppSelector((state) => state.settings.textScale);
  const sidebarWidthPx = useAppSelector((state) => state.settings.sidebarWidthPx);

  const workspaceRef = useRef<HTMLElement | null>(null);
  const dragWidthRef = useRef<number | null>(null);
  const hashAutoRejoinedRef = useRef(false);
  const [dragWidthPx, setDragWidthPx] = useState<number | null>(null);
  const isResizingSidebar = dragWidthPx !== null;
  const effectiveSidebarWidthPx = dragWidthPx ?? sidebarWidthPx;

  useEffect(() => {
    void dispatch(loadKrcgCards(KRCG_URL));
  }, [dispatch]);

  // Auto-rejoin #/game/<gameId> after page reload or clicking the Update banner
  useEffect(() => {
    if (hashAutoRejoinedRef.current || !sessionChecked || !authUser) {
      return;
    }
    const target = parseGameHash();
    if (!target) {
      return;
    }
    hashAutoRejoinedRef.current = true;
    dispatch(
      connectWs({
        wsUrl: DEFAULT_WS_URL,
        playerExternalId: authUser.playerId,
        gameId: target.gameId,
        asSpectator: target.asSpectator,
      }),
    );
    dispatch(setViewMode('table'));
  }, [authUser, dispatch, sessionChecked]);

  // Keep #/game/<gameId> URL hash synced with active table session
  useEffect(() => {
    if (typeof window === 'undefined') {
      return;
    }
    if (viewMode === 'table' && subscribedGameId) {
      const nextHash = `#/game/${encodeURIComponent(subscribedGameId)}${asSpectator ? '?spectator=1' : ''}`;
      if (window.location.hash !== nextHash) {
        window.history.replaceState(null, '', `${window.location.pathname}${window.location.search}${nextHash}`);
      }
    } else if (viewMode !== 'table' && connectionStatus === 'disconnected' && window.location.hash.startsWith('#/game/')) {
      window.history.replaceState(null, '', `${window.location.pathname}${window.location.search}`);
    }
  }, [asSpectator, connectionStatus, subscribedGameId, viewMode]);

  useEffect(() => {
    if (i18n.language !== language) {
      void i18n.changeLanguage(language);
    }
    if (typeof document !== 'undefined') {
      document.documentElement.lang = language;
    }
  }, [language]);

  useEffect(() => {
    if (typeof document !== 'undefined') {
      document.documentElement.style.setProperty('--ui-text-scale', String(textScale));
    }
  }, [textScale]);

  const clampToWorkspace = useCallback((desiredWidthPx: number): number => {
    const workspaceWidth = workspaceRef.current?.getBoundingClientRect().width ?? 0;
    const maxAllowed =
      workspaceWidth > 0
        ? Math.min(
            MAX_SIDEBAR_WIDTH_PX,
            Math.max(
              MIN_SIDEBAR_WIDTH_PX,
              Math.floor(workspaceWidth - MIN_CANVAS_WIDTH_PX - RESIZER_WIDTH_PX),
            ),
          )
        : MAX_SIDEBAR_WIDTH_PX;
    return Math.min(maxAllowed, Math.max(MIN_SIDEBAR_WIDTH_PX, clampSidebarWidthPx(desiredWidthPx)));
  }, []);

  useEffect(() => {
    if (!isResizingSidebar) {
      return;
    }
    if (typeof document !== 'undefined') {
      document.body.classList.add('is-resizing-sidebar');
    }

    const handlePointerMove = (event: PointerEvent) => {
      const rect = workspaceRef.current?.getBoundingClientRect();
      if (!rect) {
        return;
      }
      const nextWidth = clampToWorkspace(rect.right - event.clientX);
      dragWidthRef.current = nextWidth;
      setDragWidthPx(nextWidth);
    };

    const finishResize = () => {
      const finalWidth = dragWidthRef.current;
      dragWidthRef.current = null;
      setDragWidthPx(null);
      if (finalWidth !== null) {
        dispatch(setSidebarWidthPx(finalWidth));
      }
    };

    window.addEventListener('pointermove', handlePointerMove);
    window.addEventListener('pointerup', finishResize);
    window.addEventListener('pointercancel', finishResize);

    return () => {
      window.removeEventListener('pointermove', handlePointerMove);
      window.removeEventListener('pointerup', finishResize);
      window.removeEventListener('pointercancel', finishResize);
      if (typeof document !== 'undefined') {
        document.body.classList.remove('is-resizing-sidebar');
      }
    };
  }, [clampToWorkspace, dispatch, isResizingSidebar]);

  const handleResizerPointerDown = useCallback(
    (event: ReactPointerEvent<HTMLDivElement>) => {
      if (event.button !== 0) {
        return;
      }
      event.preventDefault();
      event.currentTarget.setPointerCapture?.(event.pointerId);
      const initialWidth = clampToWorkspace(sidebarWidthPx);
      dragWidthRef.current = initialWidth;
      setDragWidthPx(initialWidth);
    },
    [clampToWorkspace, sidebarWidthPx],
  );

  const handleResizerDoubleClick = useCallback(() => {
    dragWidthRef.current = null;
    setDragWidthPx(null);
    dispatch(setSidebarWidthPx(DEFAULT_SIDEBAR_WIDTH_PX));
  }, [dispatch]);

  const handleResizerKeyDown = useCallback(
    (event: KeyboardEvent<HTMLDivElement>) => {
      const step = event.shiftKey ? KEYBOARD_RESIZE_FAST_STEP_PX : KEYBOARD_RESIZE_STEP_PX;
      if (event.key === 'ArrowLeft') {
        event.preventDefault();
        dispatch(setSidebarWidthPx(clampToWorkspace(effectiveSidebarWidthPx + step)));
      } else if (event.key === 'ArrowRight') {
        event.preventDefault();
        dispatch(setSidebarWidthPx(clampToWorkspace(effectiveSidebarWidthPx - step)));
      } else if (event.key === 'Home') {
        event.preventDefault();
        dispatch(setSidebarWidthPx(DEFAULT_SIDEBAR_WIDTH_PX));
      }
    },
    [clampToWorkspace, dispatch, effectiveSidebarWidthPx],
  );

  const workspaceStyle = {
    '--sidebar-width': `${effectiveSidebarWidthPx}px`,
  } as CSSProperties;

  return (
    <div className="app-shell">
      <ConnectionBar />
      {viewMode === 'lobby' ? (
        <LobbyPanel />
      ) : viewMode === 'scenario' ? (
        <ScenarioBuilderPanel />
      ) : (
        <main className="workspace" ref={workspaceRef} style={workspaceStyle}>
          <PixiTableCanvas />
          <div
            className={`workspace-resizer${isResizingSidebar ? ' is-dragging' : ''}`}
            role="separator"
            aria-orientation="vertical"
            aria-label={t('workspace.resizeSidebar')}
            aria-valuemin={MIN_SIDEBAR_WIDTH_PX}
            aria-valuemax={MAX_SIDEBAR_WIDTH_PX}
            aria-valuenow={effectiveSidebarWidthPx}
            tabIndex={0}
            title={t('workspace.resizeSidebarHint')}
            onPointerDown={handleResizerPointerDown}
            onDoubleClick={handleResizerDoubleClick}
            onKeyDown={handleResizerKeyDown}
          />
          <ActionPanel />
          <SecretChoiceModal />
        </main>
      )}
    </div>
  );
}

export default App;
