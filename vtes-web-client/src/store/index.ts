import { configureStore } from '@reduxjs/toolkit';
import { useDispatch, useSelector } from 'react-redux';

import authReducer from './authSlice';
import cardsReducer from './cardsSlice';
import communityReducer from './communitySlice';
import gameReducer from './gameSlice';
import lobbyReducer from './lobbySlice';
import settingsReducer from './settingsSlice';
import { createWsMiddleware, type WebSocketFactory } from './wsMiddleware';

export function createAppStore(wsFactory?: WebSocketFactory) {
  return configureStore({
    reducer: {
      auth: authReducer,
      cards: cardsReducer,
      community: communityReducer,
      game: gameReducer,
      lobby: lobbyReducer,
      settings: settingsReducer,
    },
    middleware: (getDefaultMiddleware) =>
      getDefaultMiddleware({
        immutableCheck: {
          ignoredPaths: ['cards.cardsById'],
        },
        serializableCheck: {
          ignoredPaths: ['cards.cardsById'],
          ignoredActions: ['cards/loadKrcgCards/fulfilled'],
        },
      }).concat(createWsMiddleware(wsFactory)),
  });
}

export const store = createAppStore();

export type AppStore = ReturnType<typeof createAppStore>;
export type RootState = ReturnType<AppStore['getState']>;
export type AppDispatch = AppStore['dispatch'];

export const useAppDispatch = useDispatch.withTypes<AppDispatch>();
export const useAppSelector = useSelector.withTypes<RootState>();
