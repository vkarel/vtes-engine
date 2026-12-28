import { createSlice, type PayloadAction } from '@reduxjs/toolkit';

export const SETTINGS_STORAGE_KEY = 'vtes.web.settings';
export const SUPPORTED_LANGUAGES = ['en', 'cs'] as const;
export type SupportedLanguage = (typeof SUPPORTED_LANGUAGES)[number];
export const DEFAULT_LANGUAGE: SupportedLanguage = 'en';
export const DEFAULT_LOCKED_ANGLE_DEG = 45;
export const DEFAULT_CARD_SCALE = 1;
export const DEFAULT_TEXT_SCALE = 1;
export const DEFAULT_AUTO_PASS_ONLY_OPTION = false;
export const DEFAULT_SHOW_CLIENT_EVENT_LOG = false;
export const DEFAULT_SIDEBAR_WIDTH_PX = 380;
export const MIN_LOCKED_ANGLE_DEG = 0;
export const MAX_LOCKED_ANGLE_DEG = 90;
export const MIN_CARD_SCALE = 0.6;
export const MAX_CARD_SCALE = 1.8;
export const MIN_TEXT_SCALE = 0.8;
export const MAX_TEXT_SCALE = 1.5;
export const MIN_SIDEBAR_WIDTH_PX = 260;
export const MAX_SIDEBAR_WIDTH_PX = 760;

export interface UserSettingsState {
  language: SupportedLanguage;
  lockedAngleDeg: number;
  cardScale: number;
  textScale: number;
  autoPassOnlyOption: boolean;
  showClientEventLog: boolean;
  sidebarWidthPx: number;
}

export function normalizeLanguage(value: unknown): SupportedLanguage {
  return typeof value === 'string' &&
    (SUPPORTED_LANGUAGES as readonly string[]).includes(value)
    ? (value as SupportedLanguage)
    : DEFAULT_LANGUAGE;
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

function clampTextScale(value: number): number {
  if (!Number.isFinite(value)) {
    return DEFAULT_TEXT_SCALE;
  }
  const clamped = Math.min(MAX_TEXT_SCALE, Math.max(MIN_TEXT_SCALE, value));
  return Math.round(clamped * 100) / 100;
}

export function clampSidebarWidthPx(value: number): number {
  if (!Number.isFinite(value)) {
    return DEFAULT_SIDEBAR_WIDTH_PX;
  }
  return Math.min(MAX_SIDEBAR_WIDTH_PX, Math.max(MIN_SIDEBAR_WIDTH_PX, Math.round(value)));
}

export function loadPersistedSettings(): UserSettingsState {
  try {
    const raw = globalThis.localStorage?.getItem(SETTINGS_STORAGE_KEY);
    if (!raw) {
      return {
        language: DEFAULT_LANGUAGE,
        lockedAngleDeg: DEFAULT_LOCKED_ANGLE_DEG,
        cardScale: DEFAULT_CARD_SCALE,
        textScale: DEFAULT_TEXT_SCALE,
        autoPassOnlyOption: DEFAULT_AUTO_PASS_ONLY_OPTION,
        showClientEventLog: DEFAULT_SHOW_CLIENT_EVENT_LOG,
        sidebarWidthPx: DEFAULT_SIDEBAR_WIDTH_PX,
      };
    }
    const parsed = JSON.parse(raw) as Partial<UserSettingsState>;
    return {
      language: normalizeLanguage(parsed.language),
      lockedAngleDeg:
        typeof parsed.lockedAngleDeg === 'number'
          ? clampLockedAngle(parsed.lockedAngleDeg)
          : DEFAULT_LOCKED_ANGLE_DEG,
      cardScale:
        typeof parsed.cardScale === 'number'
          ? clampCardScale(parsed.cardScale)
          : DEFAULT_CARD_SCALE,
      textScale:
        typeof parsed.textScale === 'number'
          ? clampTextScale(parsed.textScale)
          : DEFAULT_TEXT_SCALE,
      autoPassOnlyOption:
        typeof parsed.autoPassOnlyOption === 'boolean'
          ? parsed.autoPassOnlyOption
          : DEFAULT_AUTO_PASS_ONLY_OPTION,
      showClientEventLog:
        typeof parsed.showClientEventLog === 'boolean'
          ? parsed.showClientEventLog
          : DEFAULT_SHOW_CLIENT_EVENT_LOG,
      sidebarWidthPx:
        typeof parsed.sidebarWidthPx === 'number'
          ? clampSidebarWidthPx(parsed.sidebarWidthPx)
          : DEFAULT_SIDEBAR_WIDTH_PX,
    };
  } catch {
    return {
      language: DEFAULT_LANGUAGE,
      lockedAngleDeg: DEFAULT_LOCKED_ANGLE_DEG,
      cardScale: DEFAULT_CARD_SCALE,
      textScale: DEFAULT_TEXT_SCALE,
      autoPassOnlyOption: DEFAULT_AUTO_PASS_ONLY_OPTION,
      showClientEventLog: DEFAULT_SHOW_CLIENT_EVENT_LOG,
      sidebarWidthPx: DEFAULT_SIDEBAR_WIDTH_PX,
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
    setLanguage: (state, action: PayloadAction<SupportedLanguage>) => {
      state.language = normalizeLanguage(action.payload);
      persistSettings(state);
    },
    setLockedAngleDeg: (state, action: PayloadAction<number>) => {
      state.lockedAngleDeg = clampLockedAngle(action.payload);
      persistSettings(state);
    },
    setCardScale: (state, action: PayloadAction<number>) => {
      state.cardScale = clampCardScale(action.payload);
      persistSettings(state);
    },
    setTextScale: (state, action: PayloadAction<number>) => {
      state.textScale = clampTextScale(action.payload);
      persistSettings(state);
    },
    setAutoPassOnlyOption: (state, action: PayloadAction<boolean>) => {
      state.autoPassOnlyOption = Boolean(action.payload);
      persistSettings(state);
    },
    setShowClientEventLog: (state, action: PayloadAction<boolean>) => {
      state.showClientEventLog = Boolean(action.payload);
      persistSettings(state);
    },
    setSidebarWidthPx: (state, action: PayloadAction<number>) => {
      state.sidebarWidthPx = clampSidebarWidthPx(action.payload);
      persistSettings(state);
    },
    resetSettings: (state) => {
      state.language = DEFAULT_LANGUAGE;
      state.lockedAngleDeg = DEFAULT_LOCKED_ANGLE_DEG;
      state.cardScale = DEFAULT_CARD_SCALE;
      state.textScale = DEFAULT_TEXT_SCALE;
      state.autoPassOnlyOption = DEFAULT_AUTO_PASS_ONLY_OPTION;
      state.showClientEventLog = DEFAULT_SHOW_CLIENT_EVENT_LOG;
      state.sidebarWidthPx = DEFAULT_SIDEBAR_WIDTH_PX;
      persistSettings(state);
    },
  },
});

export const {
  setLanguage,
  setLockedAngleDeg,
  setCardScale,
  setTextScale,
  setAutoPassOnlyOption,
  setShowClientEventLog,
  setSidebarWidthPx,
  resetSettings,
} = settingsSlice.actions;
export default settingsSlice.reducer;
