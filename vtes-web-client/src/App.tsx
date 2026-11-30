import { useEffect } from 'react';

import { ActionPanel } from './components/ActionPanel';
import { ConnectionBar } from './components/ConnectionBar';
import { LobbyPanel } from './components/LobbyPanel';
import { PixiTableCanvas } from './components/PixiTableCanvas';
import { SecretChoiceModal } from './components/SecretChoiceModal';
import { ScenarioBuilderPanel } from './components/ScenarioBuilderPanel';
import { useAppDispatch, useAppSelector } from './store';
import { loadKrcgCards } from './store/cardsSlice';

const KRCG_URL = import.meta.env.VITE_KRCG_DATA_URL;

export function App() {
  const dispatch = useAppDispatch();
  const viewMode = useAppSelector((state) => state.lobby.viewMode);

  useEffect(() => {
    void dispatch(loadKrcgCards(KRCG_URL));
  }, [dispatch]);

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
