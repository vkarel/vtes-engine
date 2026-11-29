import { createSlice, type PayloadAction } from '@reduxjs/toolkit';

export const SETTINGS_STORAGE_KEY = 'vtes.web.settings';
export const DEFAULT_LOCKED_ANGLE_DEG = 45;
export const DEFAULT_CARD_SCALE = 1;
export const DEFAULT_AUTO_PASS_ONLY_OPTION = false;
export const MIN_LOCKED_ANGLE_DEG = 0;
export const MAX_LOCKED_ANGLE_DEG = 90;
export const MIN_CARD_SCALE = 0.6;
export const MAX_CARD_SCALE = 1.8;

export interface UserSettingsState {
  lockedAngleDeg: number;
  cardScale: number;
  autoPassOnlyOption: boolean;
}

function clampLockedAngle(value: number): number {
  if (!Number.isFinite(value)) {
    return DEFAULT_LOCKED_ANGLE_DEG;
  }
  return Math.min(MAX_LOCKED_ANGLE_DEG, Math.max(MIN_LOCKED_ANGLE_DEG, Math.round(value)));
}

function clampCardScale(value: number): number {
  if (!Number.isFinite(value)) {
    return DEFAULT_CARD_SCALE;
  }
  const clamped = Math.min(MAX_CARD_SCALE, Math.max(MIN_CARD_SCALE, value));
  return Math.round(clamped * 100) / 100;
}

export function loadPersistedSettings(): UserSettingsState {
  try {
    const raw = globalThis.localStorage?.getItem(SETTINGS_STORAGE_KEY);
    if (!raw) {
      return {
        lockedAngleDeg: DEFAULT_LOCKED_ANGLE_DEG,
        cardScale: DEFAULT_CARD_SCALE,
        autoPassOnlyOption: DEFAULT_AUTO_PASS_ONLY_OPTION,
      };
    }
    const parsed = JSON.parse(raw) as Partial<UserSettingsState>;
    return {
      lockedAngleDeg:
        typeof parsed.lockedAngleDeg === 'number'
          ? clampLockedAngle(parsed.lockedAngleDeg)
          : DEFAULT_LOCKED_ANGLE_DEG,
      cardScale:
        typeof parsed.cardScale === 'number'
          ? clampCardScale(parsed.cardScale)
          : DEFAULT_CARD_SCALE,
      autoPassOnlyOption:
        typeof parsed.autoPassOnlyOption === 'boolean'
          ? parsed.autoPassOnlyOption
          : DEFAULT_AUTO_PASS_ONLY_OPTION,
    };
  } catch {
    return {
      lockedAngleDeg: DEFAULT_LOCKED_ANGLE_DEG,
      cardScale: DEFAULT_CARD_SCALE,
      autoPassOnlyOption: DEFAULT_AUTO_PASS_ONLY_OPTION,
    };
  }
}

function persistSettings(state: UserSettingsState): void {
  try {
    globalThis.localStorage?.setItem(SETTINGS_STORAGE_KEY, JSON.stringify(state));
  } catch {
    // ignore storage quota / restricted environment errors
  }
}

const initialState: UserSettingsState = loadPersistedSettings();

const settingsSlice = createSlice({
  name: 'settings',
  initialState,
  reducers: {
    setLockedAngleDeg: (state, action: PayloadAction<number>) => {
      state.lockedAngleDeg = clampLockedAngle(action.payload);
      persistSettings(state);
    },
    setCardScale: (state, action: PayloadAction<number>) => {
      state.cardScale = clampCardScale(action.payload);
      persistSettings(state);
    },
    setAutoPassOnlyOption: (state, action: PayloadAction<boolean>) => {
      state.autoPassOnlyOption = Boolean(action.payload);
      persistSettings(state);
    },
    resetSettings: (state) => {
      state.lockedAngleDeg = DEFAULT_LOCKED_ANGLE_DEG;
      state.cardScale = DEFAULT_CARD_SCALE;
      state.autoPassOnlyOption = DEFAULT_AUTO_PASS_ONLY_OPTION;
      persistSettings(state);
    },
  },
});

export const { setLockedAngleDeg, setCardScale, setAutoPassOnlyOption, resetSettings } =
  settingsSlice.actions;
export default settingsSlice.reducer;
