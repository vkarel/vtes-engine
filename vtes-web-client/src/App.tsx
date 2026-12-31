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
import { KRCG_DATA_URL } from './config';
import i18n from './i18n';
import { useAppDispatch, useAppSelector } from './store';
import { loadKrcgCards } from './store/cardsSlice';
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

export function App() {
  const { t } = useTranslation();
  const dispatch = useAppDispatch();
  const viewMode = useAppSelector((state) => state.lobby.viewMode);
  const language = useAppSelector((state) => state.settings.language);
  const textScale = useAppSelector((state) => state.settings.textScale);
  const sidebarWidthPx = useAppSelector((state) => state.settings.sidebarWidthPx);

  const workspaceRef = useRef<HTMLElement | null>(null);
  const dragWidthRef = useRef<number | null>(null);
  const [dragWidthPx, setDragWidthPx] = useState<number | null>(null);
  const isResizingSidebar = dragWidthPx !== null;
  const effectiveSidebarWidthPx = dragWidthPx ?? sidebarWidthPx;

  useEffect(() => {
    void dispatch(loadKrcgCards(KRCG_URL));
  }, [dispatch]);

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
