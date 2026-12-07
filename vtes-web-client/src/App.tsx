import { useEffect } from 'react';

import { ActionPanel } from './components/ActionPanel';
import { ConnectionBar } from './components/ConnectionBar';
import { LobbyPanel } from './components/LobbyPanel';
import { PixiTableCanvas } from './components/PixiTableCanvas';
import { SecretChoiceModal } from './components/SecretChoiceModal';
import { ScenarioBuilderPanel } from './components/ScenarioBuilderPanel';
import i18n from './i18n';
import { useAppDispatch, useAppSelector } from './store';
import { loadKrcgCards } from './store/cardsSlice';

const KRCG_URL = import.meta.env.VITE_KRCG_DATA_URL;

export function App() {
  const dispatch = useAppDispatch();
  const viewMode = useAppSelector((state) => state.lobby.viewMode);
  const language = useAppSelector((state) => state.settings.language);
  const textScale = useAppSelector((state) => state.settings.textScale);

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

  return (
    <div className="app-shell">
      <ConnectionBar />
      {viewMode === 'lobby' ? (
        <LobbyPanel />
      ) : viewMode === 'scenario' ? (
        <ScenarioBuilderPanel />
      ) : (
        <main className="workspace">
          <PixiTableCanvas />
          <ActionPanel />
          <SecretChoiceModal />
        </main>
      )}
    </div>
  );
}

export default App;
