import { useEffect } from 'react';

import { ActionPanel } from './components/ActionPanel';
import { ConnectionBar } from './components/ConnectionBar';
import { PixiTableCanvas } from './components/PixiTableCanvas';
import { useAppDispatch } from './store';
import { loadKrcgCards } from './store/cardsSlice';

const KRCG_URL = import.meta.env.VITE_KRCG_DATA_URL;

export function App() {
  const dispatch = useAppDispatch();

  useEffect(() => {
    void dispatch(loadKrcgCards(KRCG_URL));
  }, [dispatch]);

  return (
    <div className="app-shell">
      <ConnectionBar />
      <main className="workspace">
        <PixiTableCanvas />
        <ActionPanel />
      </main>
    </div>
  );
}

export default App;
