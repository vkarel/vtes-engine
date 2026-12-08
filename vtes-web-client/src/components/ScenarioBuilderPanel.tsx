import { useEffect, useMemo, useRef, useState, type ChangeEvent } from 'react';
import { useTranslation } from 'react-i18next';

import { translatePhase, translateRegion } from '../i18n';
import { useAppDispatch, useAppSelector } from '../store';
import { loadKrcgCards } from '../store/cardsSlice';
import { clearLobbyError, createScenario, fetchPreconstructedDecks } from '../store/lobbySlice';
import { connectWs } from '../store/wsMiddleware';
import type { PreconstructedDeckSummary } from '../types/protocol';
import { searchCards } from './cardSearch';
import {
  type AttributeScope,
  attributesForScope,
  findAttributeMetadata,
} from './scenarioAttributes';
import {
  type AttributeEntry,
  type DraftPlayer,
  parseScenarioFile,
  serializeScenarioDraft,
} from './scenarioSerialization';

const DEFAULT_WS_URL = import.meta.env.VITE_WS_URL ?? 'ws://localhost:8080/ws';
const KRCG_URL = import.meta.env.VITE_KRCG_DATA_URL;

const PHASES = ['UNLOCK', 'MASTER', 'MINION', 'INFLUENCE', 'DISCARD'] as const;
const REGIONS = [
  'READY',
  'UNCONTROLLED',
  'TORPOR',
  'HAND',
  'LIBRARY',
  'CRYPT',
  'ASH_HEAP',
  'IN_PLAY',
] as const;

const CUSTOM_ATTR_KEY = '__custom__';

function newUid(): string {
  return globalThis.crypto.randomUUID();
}

function groupPreconsBySet(
  precons: PreconstructedDeckSummary[] | undefined,
): Array<[string, PreconstructedDeckSummary[]]> {
  if (!precons || precons.length === 0) {
    return [];
  }
  const grouped = new Map<string, PreconstructedDeckSummary[]>();
  for (const precon of precons) {
    const list = grouped.get(precon.setName);
    if (list) {
      list.push(precon);
    } else {
      grouped.set(precon.setName, [precon]);
    }
  }
  return Array.from(grouped.entries());
}

function createDefaultPlayer(index: number): DraftPlayer {
  const defaultNames = ['Alice', 'Bob', 'Charles', 'Diana', 'Eve'];
  const name = defaultNames[index] ?? `Player ${index + 1}`;
  return {
    uid: newUid(),
    playerExternalId: newUid(),
    name,
    preconstructedDeckId: '',
    dealStartingCards: true,
    attributes: [
      { uid: newUid(), key: 'pool', value: '30' },
      { uid: newUid(), key: 'transfers', value: '4' },
      { uid: newUid(), key: 'masterActions', value: '1' },
    ],
    cards: [],
    cardSearch: '',
    selectedCardId: '',
    selectedRegion: 'READY',
    selectedAttachedToUid: '',
  };
}

function createDefaultAttribute(scope: AttributeScope): AttributeEntry {
  const first = attributesForScope(scope)[0];
  return {
    uid: newUid(),
    key: first?.key ?? '',
    value: first?.defaultValue ?? '',
  };
}

function toAttributeMap(entries: AttributeEntry[]): Record<string, string> {
  const result: Record<string, string> = {};
  for (const entry of entries) {
    const key = entry.key.trim();
    if (key.length > 0) {
      result[key] = entry.value;
    }
  }
  return result;
}

function AttributeRowEditor({
  scope,
  entry,
  onChange,
  onRemove,
}: {
  scope: AttributeScope;
  entry: AttributeEntry;
  onChange: (next: AttributeEntry) => void;
  onRemove: () => void;
}) {
  const { t } = useTranslation();
  const knownAttrs = attributesForScope(scope);
  const meta = !entry.isCustom ? findAttributeMetadata(scope, entry.key) : undefined;
  const isCustom = entry.isCustom || (entry.key !== '' && meta === undefined);
  const selectValue = isCustom ? CUSTOM_ATTR_KEY : entry.key;

  return (
    <div className="scenario-attr-item">
      <div className="scenario-attr-row">
        <select
          aria-label={`Attribute key (${scope})`}
          value={selectValue}
          onChange={(e) => {
            const nextKey = e.target.value;
            if (nextKey === CUSTOM_ATTR_KEY) {
              onChange({ ...entry, key: '', isCustom: true });
              return;
            }
            const nextMeta = findAttributeMetadata(scope, nextKey);
            onChange({
              ...entry,
              key: nextKey,
              value: nextMeta ? nextMeta.defaultValue : entry.value,
              isCustom: false,
            });
          }}
        >
          {knownAttrs.map((attr) => (
            <option key={attr.key} value={attr.key}>
              {attr.label} ({attr.key})
            </option>
          ))}
          <option value={CUSTOM_ATTR_KEY}>{t('scenario.customAttribute')}</option>
        </select>

        {meta && (meta.valueType === 'enum' || meta.valueType === 'boolean') && meta.options ? (
          <select
            aria-label={`Value for ${meta.key}`}
            value={meta.options.includes(entry.value) ? entry.value : meta.defaultValue}
            onChange={(e) => onChange({ ...entry, value: e.target.value })}
          >
            {meta.options.map((opt) => (
              <option key={opt} value={opt}>
                {opt}
              </option>
            ))}
          </select>
        ) : meta && meta.valueType === 'number' ? (
          <input
            aria-label={`Value for ${meta.key}`}
            type="number"
            min={meta.min}
            max={meta.max}
            value={entry.value}
            onChange={(e) => onChange({ ...entry, value: e.target.value })}
          />
        ) : (
          <input
            aria-label={`Value for ${entry.key || 'custom attribute'}`}
            type="text"
            placeholder={t('scenario.valuePlaceholder')}
            value={entry.value}
            onChange={(e) => onChange({ ...entry, value: e.target.value })}
          />
        )}

        <button
          type="button"
          className="danger-btn"
          onClick={onRemove}
          title={t('scenario.removeAttributeTitle')}
        >
          ×
        </button>
      </div>

      {isCustom && (
        <input
          type="text"
          placeholder={t('scenario.customAttrKeyPlaceholder')}
          value={entry.key}
          onChange={(e) => onChange({ ...entry, key: e.target.value, isCustom: true })}
        />
      )}

      {meta && (
        <div className="scenario-attr-help">
          <span className="badge">{meta.valueType}</span> {meta.description}
        </div>
      )}
    </div>
  );
}

export function ScenarioBuilderPanel() {
  const { t } = useTranslation();
  const dispatch = useAppDispatch();
  const busy = useAppSelector((state) => state.lobby.busy);
  const error = useAppSelector((state) => state.lobby.error);
  const allPrecons = useAppSelector((state) => state.lobby.preconsByValidator.ALL);
  const loadingPrecons = useAppSelector((state) => state.lobby.loadingPrecons);
  const cardsById = useAppSelector((state) => state.cards.cardsById);
  const cardsStatus = useAppSelector((state) => state.cards.status);
  const cardsError = useAppSelector((state) => state.cards.error);

  useEffect(() => {
    if (!allPrecons) {
      void dispatch(fetchPreconstructedDecks({ validator: 'ALL' }));
    }
  }, [allPrecons, dispatch]);

  const preconGroups = useMemo(() => groupPreconsBySet(allPrecons), [allPrecons]);

  const [phase, setPhase] = useState<string>('MINION');
  const [round, setRound] = useState<number>(1);
  const [activePlayerIndex, setActivePlayerIndex] = useState<number>(0);
  const [gameAttributes, setGameAttributes] = useState<AttributeEntry[]>([]);
  const [showAttrGuide, setShowAttrGuide] = useState<boolean>(false);
  const [showImplementedOnly, setShowImplementedOnly] = useState<boolean>(false);
  const [importError, setImportError] = useState<string | null>(null);
  const [importNotice, setImportNotice] = useState<string | null>(null);
  const fileInputRef = useRef<HTMLInputElement | null>(null);
  const [players, setPlayers] = useState<DraftPlayer[]>(() => [
    createDefaultPlayer(0),
    createDefaultPlayer(1),
  ]);

  const hasImplementedMetadata = useMemo(
    () => Object.values(cardsById).some((c) => typeof c.implemented === 'boolean'),
    [cardsById],
  );

  const allCards = useMemo(
    () =>
      Object.values(cardsById)
        .filter((c) => !showImplementedOnly || (hasImplementedMetadata ? c.implemented === true : c.implemented !== false))
        .sort((a, b) => a.name.localeCompare(b.name)),
    [cardsById, showImplementedOnly, hasImplementedMetadata],
  );

  const allPlacedTargets = useMemo(() => {
    const targets: Array<{ uid: string; label: string }> = [];
    for (const p of players) {
      for (const c of p.cards) {
        const cardName = cardsById[c.cardId]?.name ?? `Card ${c.cardId}`;
        targets.push({
          uid: c.uid,
          label: `${p.name || 'Player'} — ${cardName} [${c.region}]`,
        });
      }
    }
    return targets;
  }, [players, cardsById]);

  const updatePlayer = (uid: string, updater: (p: DraftPlayer) => DraftPlayer) => {
    setPlayers((prev) => prev.map((p) => (p.uid === uid ? updater(p) : p)));
  };

  const addPlayer = () => {
    setPlayers((prev) => [...prev, createDefaultPlayer(prev.length)]);
  };

  const removePlayer = (index: number) => {
    setPlayers((prev) => {
      if (prev.length <= 2) {
        return prev;
      }
      const removedUids = new Set(prev[index].cards.map((c) => c.uid));
      const next = prev
        .filter((_, idx) => idx !== index)
        .map((p) => ({
          ...p,
          selectedAttachedToUid: removedUids.has(p.selectedAttachedToUid)
            ? ''
            : p.selectedAttachedToUid,
          cards: p.cards.map((c) =>
            removedUids.has(c.attachedToUid) ? { ...c, attachedToUid: '' } : c,
          ),
        }));
      if (activePlayerIndex >= next.length) {
        setActivePlayerIndex(Math.max(0, next.length - 1));
      }
      return next;
    });
  };

  const handleStartScenario = async () => {
    dispatch(clearLobbyError());
    const result = await dispatch(
      createScenario({
        phase,
        activePlayerIndex,
        round,
        gameAttributes: toAttributeMap(gameAttributes),
        players: players.map((p) => ({
          playerExternalId: p.playerExternalId,
          name: p.name.trim() || 'Player',
          ...(p.preconstructedDeckId.trim()
            ? {
                preconstructedDeckId: p.preconstructedDeckId.trim(),
                dealStartingCards: p.dealStartingCards,
              }
            : {}),
          attributes: toAttributeMap(p.attributes),
          cards: p.cards.map((c) => ({
            cardId: c.cardId.trim(),
            region: c.region,
            attributes: toAttributeMap(c.attributes),
            clientId: c.uid,
            attachedToClientId: c.attachedToUid || undefined,
          })),
        })),
      }),
    );

    if (createScenario.fulfilled.match(result)) {
      dispatch(
        connectWs({
          wsUrl: DEFAULT_WS_URL,
          playerExternalId: result.payload.activePlayerExternalId,
          gameId: result.payload.created.gameId,
          asSpectator: false,
        }),
      );
    }
  };

  const handleSaveScenarioFile = () => {
    setImportError(null);
    const payload = serializeScenarioDraft({
      phase,
      round,
      activePlayerIndex,
      gameAttributes,
      players,
    });
    const blob = new Blob([`${JSON.stringify(payload, null, 2)}\n`], {
      type: 'application/json',
    });
    const url = URL.createObjectURL(blob);
    const anchor = document.createElement('a');
    anchor.href = url;
    anchor.download = 'vtes-scenario.json';
    document.body.appendChild(anchor);
    anchor.click();
    document.body.removeChild(anchor);
    URL.revokeObjectURL(url);
  };

  const handleLoadScenarioFile = async (event: ChangeEvent<HTMLInputElement>) => {
    const input = event.target;
    const file = input.files?.[0];
    input.value = '';
    if (!file) {
      return;
    }
    setImportError(null);
    setImportNotice(null);
    try {
      const text = await file.text();
      const loaded = parseScenarioFile(text);
      setPhase(loaded.phase);
      setRound(loaded.round);
      setActivePlayerIndex(loaded.activePlayerIndex);
      setGameAttributes(loaded.gameAttributes);
      setPlayers(loaded.players);
      setImportNotice(t('scenario.importLoaded', { players: loaded.players.length }));
    } catch (err) {
      const reason = err instanceof Error ? err.message : String(err);
      setImportError(t('scenario.importError', { reason }));
    }
  };

  return (
    <main className="lobby-shell">
      {error && (
        <div className="lobby-error" role="alert">
          <span>{error}</span>
          <button type="button" className="secondary-btn" onClick={() => dispatch(clearLobbyError())}>
            {t('lobby.dismiss')}
          </button>
        </div>
      )}

      {importError && (
        <div className="lobby-error" role="alert">
          <span>{importError}</span>
          <button type="button" className="secondary-btn" onClick={() => setImportError(null)}>
            {t('lobby.dismiss')}
          </button>
        </div>
      )}

      {importNotice && (
        <div className="panel-card hint">
          <span>{importNotice}</span>
        </div>
      )}

      {cardsStatus === 'loading' && (
        <div className="panel-card hint">{t('scenario.loadingKrcg')}</div>
      )}

      {cardsStatus === 'failed' && (
        <div className="lobby-error" role="alert">
          <span>
            {t('scenario.krcgFailed', { error: cardsError ?? t('scenario.networkError') })}
          </span>
          <button
            type="button"
            className="secondary-btn"
            onClick={() => void dispatch(loadKrcgCards(KRCG_URL))}
          >
            {t('scenario.retryKrcg')}
          </button>
        </div>
      )}

      <section className="panel-card">
        <div className="scenario-header">
          <div>
            <h2>{t('scenario.title')}</h2>
            <p className="hint">{t('scenario.description')}</p>
          </div>
          <div className="action-buttons">
            <label className="checkbox-label">
              <input
                type="checkbox"
                checked={showImplementedOnly}
                onChange={(e) => setShowImplementedOnly(e.target.checked)}
              />
              {t('scenario.implementedOnly')}
            </label>
            <button
              type="button"
              className="secondary-btn"
              onClick={() => setShowAttrGuide((v) => !v)}
            >
              {showAttrGuide ? t('scenario.hideAttrHelp') : t('scenario.showAttrHelp')}
            </button>
            <button type="button" className="secondary-btn" onClick={addPlayer}>
              {t('scenario.addPlayer')}
            </button>
            <button type="button" className="secondary-btn" onClick={handleSaveScenarioFile}>
              {t('scenario.saveScenario')}
            </button>
            <button
              type="button"
              className="secondary-btn"
              onClick={() => fileInputRef.current?.click()}
            >
              {t('scenario.loadScenario')}
            </button>
            <input
              ref={fileInputRef}
              type="file"
              accept=".json,application/json"
              style={{ display: 'none' }}
              onChange={(e) => void handleLoadScenarioFile(e)}
            />
            <button type="button" disabled={busy || players.length < 2} onClick={() => void handleStartScenario()}>
              {busy ? t('scenario.starting') : t('scenario.startScenario')}
            </button>
          </div>
        </div>

        {showAttrGuide && (
          <div className="scenario-help-drawer">
            <strong>{t('scenario.attrReferenceTitle')}</strong>
            <div className="scenario-help-grid">
              {attributesForScope('card').map((attr) => (
                <div key={attr.key} className="scenario-help-item">
                  <code>{attr.key}</code> <span className="badge">{attr.valueType}</span>
                  {attr.options && <span className="hint"> [{attr.options.join(' | ')}]</span>}
                  <div className="hint">{attr.description}</div>
                </div>
              ))}
            </div>
          </div>
        )}

        <div className="scenario-setup-grid">
          <div className="form-row">
            <label htmlFor="scenario-phase">{t('scenario.startingPhase')}</label>
            <select
              id="scenario-phase"
              value={phase}
              onChange={(e) => setPhase(e.target.value)}
            >
              {PHASES.map((p) => (
                <option key={p} value={p}>
                  {translatePhase(t, p)}
                </option>
              ))}
            </select>
          </div>

          <div className="form-row">
            <label htmlFor="scenario-active-player">{t('scenario.activePlayer')}</label>
            <select
              id="scenario-active-player"
              value={activePlayerIndex}
              onChange={(e) => setActivePlayerIndex(Number(e.target.value))}
            >
              {players.map((p, idx) => (
                <option key={p.uid} value={idx}>
                  {p.name || `Player ${idx + 1}`}
                </option>
              ))}
            </select>
          </div>

          <div className="form-row">
            <label htmlFor="scenario-round">{t('scenario.round')}</label>
            <input
              id="scenario-round"
              type="number"
              min={1}
              value={round}
              onChange={(e) => setRound(Math.max(1, Number(e.target.value) || 1))}
            />
          </div>
        </div>

        <div className="scenario-attr-section">
          <div className="scenario-attr-header">
            <span className="hint">{t('scenario.gameAttributes')}</span>
            <button
              type="button"
              className="secondary-btn"
              onClick={() =>
                setGameAttributes((prev) => [...prev, createDefaultAttribute('game')])
              }
            >
              {t('scenario.addGameAttribute')}
            </button>
          </div>
          {gameAttributes.map((attr) => (
            <AttributeRowEditor
              key={attr.uid}
              scope="game"
              entry={attr}
              onChange={(next) =>
                setGameAttributes((prev) => prev.map((a) => (a.uid === attr.uid ? next : a)))
              }
              onRemove={() =>
                setGameAttributes((prev) => prev.filter((a) => a.uid !== attr.uid))
              }
            />
          ))}
        </div>
      </section>

      <div className="scenario-players-grid">
        {players.map((player, playerIdx) => {
          const trimmedSearch = player.cardSearch.trim();
          const { matches: matchingCards, totalMatches } = searchCards(
            allCards,
            player.cardSearch,
            50,
          );
          const numericFallbackId = /^\d+$/.test(trimmedSearch) ? trimmedSearch : '';
          const effectiveCardId =
            player.selectedCardId || matchingCards[0]?.id || numericFallbackId;

          const addSelectedCard = () => {
            if (!effectiveCardId) {
              return;
            }
            updatePlayer(player.uid, (p) => ({
              ...p,
              cards: [
                ...p.cards,
                {
                  uid: newUid(),
                  cardId: effectiveCardId,
                  region: p.selectedRegion,
                  attachedToUid: p.selectedAttachedToUid,
                  attributes: [],
                },
              ],
              selectedAttachedToUid: '',
            }));
          };

          return (
            <section key={player.uid} className="panel-card scenario-player-card">
              <div className="scenario-player-header">
                <h3>
                  {t('scenario.seatHeader', {
                    seat: playerIdx + 1,
                    name: player.name || t('scenario.unnamed'),
                    active: activePlayerIndex === playerIdx ? t('scenario.activeSuffix') : '',
                  })}
                </h3>
                {players.length > 2 && (
                  <button
                    type="button"
                    className="danger-btn"
                    onClick={() => removePlayer(playerIdx)}
                  >
                    {t('scenario.removePlayer')}
                  </button>
                )}
              </div>

              <div className="form-row">
                <label htmlFor={`player-name-${player.uid}`}>{t('scenario.playerName')}</label>
                <input
                  id={`player-name-${player.uid}`}
                  type="text"
                  value={player.name}
                  onChange={(e) =>
                    updatePlayer(player.uid, (p) => ({ ...p, name: e.target.value }))
                  }
                />
              </div>

              <div className="form-row">
                <label htmlFor={`player-precon-${player.uid}`}>
                  {t('scenario.preconDeckOptional')}
                </label>
                <select
                  id={`player-precon-${player.uid}`}
                  value={player.preconstructedDeckId}
                  onChange={(e) =>
                    updatePlayer(player.uid, (p) => ({
                      ...p,
                      preconstructedDeckId: e.target.value,
                    }))
                  }
                >
                  <option value="">
                    {loadingPrecons && preconGroups.length === 0
                      ? t('scenario.preconLoading')
                      : t('scenario.preconNone')}
                  </option>
                  {preconGroups.map(([setName, precons]) => (
                    <optgroup key={setName} label={setName}>
                      {precons.map((precon) => (
                        <option key={precon.id} value={precon.id}>
                          {t('scenario.preconOption', {
                            name: precon.name,
                            crypt: precon.cryptCount,
                            library: precon.libraryCount,
                          })}
                        </option>
                      ))}
                    </optgroup>
                  ))}
                </select>
                {player.preconstructedDeckId && (
                  <>
                    <label className="checkbox-inline">
                      <input
                        type="checkbox"
                        checked={player.dealStartingCards}
                        onChange={(e) =>
                          updatePlayer(player.uid, (p) => ({
                            ...p,
                            dealStartingCards: e.target.checked,
                          }))
                        }
                      />
                      {t('scenario.preconDealStarting')}
                    </label>
                    <span className="hint">{t('scenario.preconHint')}</span>
                  </>
                )}
              </div>

              <div className="scenario-attr-section">
                <div className="scenario-attr-header">
                  <span className="hint">{t('scenario.playerAttributes')}</span>
                  <button
                    type="button"
                    className="secondary-btn"
                    onClick={() =>
                      updatePlayer(player.uid, (p) => ({
                        ...p,
                        attributes: [...p.attributes, createDefaultAttribute('player')],
                      }))
                    }
                  >
                    {t('scenario.addAttribute')}
                  </button>
                </div>
                {player.attributes.map((attr) => (
                  <AttributeRowEditor
                    key={attr.uid}
                    scope="player"
                    entry={attr}
                    onChange={(next) =>
                      updatePlayer(player.uid, (p) => ({
                        ...p,
                        attributes: p.attributes.map((a) => (a.uid === attr.uid ? next : a)),
                      }))
                    }
                    onRemove={() =>
                      updatePlayer(player.uid, (p) => ({
                        ...p,
                        attributes: p.attributes.filter((a) => a.uid !== attr.uid),
                      }))
                    }
                  />
                ))}
              </div>

              <div className="scenario-add-card-box">
                <span className="hint">{t('scenario.addCardTitle')}</span>
                <div className="scenario-add-card-controls">
                  <input
                    type="text"
                    placeholder={t('scenario.searchPlaceholder')}
                    aria-label={`Search card for ${player.name}`}
                    value={player.cardSearch}
                    onChange={(e) =>
                      updatePlayer(player.uid, (p) => ({
                        ...p,
                        cardSearch: e.target.value,
                        selectedCardId: '',
                      }))
                    }
                    onKeyDown={(e) => {
                      if (e.key === 'Enter' && effectiveCardId) {
                        e.preventDefault();
                        addSelectedCard();
                      }
                    }}
                  />
                  {trimmedSearch && (
                    <span className="hint">
                      {totalMatches === 0
                        ? numericFallbackId
                          ? t('scenario.usingNumericId', { id: numericFallbackId })
                          : t('scenario.noMatchingCardsFound')
                        : totalMatches > matchingCards.length
                          ? t('scenario.showingTopMatches', {
                              shown: matchingCards.length,
                              total: totalMatches,
                            })
                          : t('scenario.matchCount', { count: totalMatches })}
                    </span>
                  )}
                  <select
                    aria-label={`Select card for ${player.name}`}
                    value={effectiveCardId}
                    onChange={(e) =>
                      updatePlayer(player.uid, (p) => ({ ...p, selectedCardId: e.target.value }))
                    }
                  >
                    {matchingCards.length === 0 ? (
                      <option value={numericFallbackId}>
                        {numericFallbackId
                          ? t('scenario.cardIdOption', { id: numericFallbackId })
                          : t('scenario.noMatchingCards')}
                      </option>
                    ) : (
                      matchingCards.map((c) => (
                        <option key={c.id} value={c.id}>
                          {c.name} [{c.id}] ({c.types.join('/')})
                          {c.implemented === false ? t('scenario.unfinishedTag') : ''}
                        </option>
                      ))
                    )}
                  </select>
                  <select
                    aria-label={`Select region for ${player.name}`}
                    value={player.selectedRegion}
                    onChange={(e) =>
                      updatePlayer(player.uid, (p) => ({ ...p, selectedRegion: e.target.value }))
                    }
                  >
                    {REGIONS.map((r) => (
                      <option key={r} value={r}>
                        {translateRegion(t, r)}
                      </option>
                    ))}
                  </select>
                  <select
                    aria-label={`Attach to permanent for ${player.name}`}
                    value={player.selectedAttachedToUid}
                    onChange={(e) => {
                      const nextHost = e.target.value;
                      updatePlayer(player.uid, (p) => ({
                        ...p,
                        selectedAttachedToUid: nextHost,
                        selectedRegion: nextHost ? 'IN_PLAY' : p.selectedRegion,
                      }));
                    }}
                  >
                    <option value="">{t('scenario.unattachedOption')}</option>
                    {allPlacedTargets.map((target) => (
                      <option key={target.uid} value={target.uid}>
                        {t('scenario.attachToPrefix', { label: target.label })}
                      </option>
                    ))}
                  </select>
                  <button
                    type="button"
                    disabled={!effectiveCardId}
                    onClick={addSelectedCard}
                  >
                    {t('scenario.addCard')}
                  </button>
                </div>
              </div>

              <div className="scenario-cards-list">
                {player.cards.length === 0 ? (
                  <p className="hint">{t('scenario.noCardsPlaced')}</p>
                ) : (
                  player.cards.map((card) => {
                    const cardMeta = cardsById[card.cardId];
                    const attachTargets = allPlacedTargets.filter((t) => t.uid !== card.uid);
                    return (
                      <div key={card.uid} className="scenario-card-item">
                        <div className="scenario-card-item-header">
                          <strong>
                            {cardMeta ? cardMeta.name : `Card ${card.cardId}`} [{card.cardId}]
                            {cardMeta?.implemented === false && (
                              <span className="badge" title={t('scenario.unfinishedTooltip')}>
                                {t('scenario.unfinishedBadge')}
                              </span>
                            )}
                          </strong>
                          <div className="action-buttons">
                            <select
                              value={card.region}
                              onChange={(e) =>
                                updatePlayer(player.uid, (p) => ({
                                  ...p,
                                  cards: p.cards.map((c) =>
                                    c.uid === card.uid ? { ...c, region: e.target.value } : c,
                                  ),
                                }))
                              }
                            >
                              {REGIONS.map((r) => (
                                <option key={r} value={r}>
                                  {translateRegion(t, r)}
                                </option>
                              ))}
                            </select>
                            <button
                              type="button"
                              className="secondary-btn"
                              onClick={() =>
                                updatePlayer(player.uid, (p) => ({
                                  ...p,
                                  cards: p.cards.map((c) =>
                                    c.uid === card.uid
                                      ? {
                                          ...c,
                                          attributes: [
                                            ...c.attributes,
                                            createDefaultAttribute('card'),
                                          ],
                                        }
                                      : c,
                                  ),
                                }))
                              }
                            >
                              {t('scenario.addAttrShort')}
                            </button>
                            <button
                              type="button"
                              className="danger-btn"
                              onClick={() =>
                                setPlayers((prev) =>
                                  prev.map((p) => ({
                                    ...p,
                                    cards: p.cards
                                      .filter((c) => c.uid !== card.uid)
                                      .map((c) =>
                                        c.attachedToUid === card.uid
                                          ? { ...c, attachedToUid: '' }
                                          : c,
                                      ),
                                  })),
                                )
                              }
                            >
                              ×
                            </button>
                          </div>
                        </div>

                        <div className="scenario-attach-row">
                          <span className="hint">{t('scenario.attachedTo')}</span>
                          <select
                            aria-label={`Attached to for ${cardMeta?.name ?? card.cardId}`}
                            value={card.attachedToUid}
                            onChange={(e) => {
                              const nextHost = e.target.value;
                              updatePlayer(player.uid, (p) => ({
                                ...p,
                                cards: p.cards.map((c) =>
                                  c.uid === card.uid
                                    ? {
                                        ...c,
                                        attachedToUid: nextHost,
                                        region:
                                          nextHost &&
                                          (c.region === 'HAND' ||
                                            c.region === 'LIBRARY' ||
                                            c.region === 'CRYPT')
                                            ? 'IN_PLAY'
                                            : c.region,
                                      }
                                    : c,
                                ),
                              }));
                            }}
                          >
                            <option value="">{t('scenario.unattachedShort')}</option>
                            {attachTargets.map((target) => (
                              <option key={target.uid} value={target.uid}>
                                {target.label}
                              </option>
                            ))}
                          </select>
                        </div>

                        {card.attributes.map((attr) => (
                          <AttributeRowEditor
                            key={attr.uid}
                            scope="card"
                            entry={attr}
                            onChange={(next) =>
                              updatePlayer(player.uid, (p) => ({
                                ...p,
                                cards: p.cards.map((c) =>
                                  c.uid === card.uid
                                    ? {
                                        ...c,
                                        attributes: c.attributes.map((a) =>
                                          a.uid === attr.uid ? next : a,
                                        ),
                                      }
                                    : c,
                                ),
                              }))
                            }
                            onRemove={() =>
                              updatePlayer(player.uid, (p) => ({
                                ...p,
                                cards: p.cards.map((c) =>
                                  c.uid === card.uid
                                    ? {
                                        ...c,
                                        attributes: c.attributes.filter((a) => a.uid !== attr.uid),
                                      }
                                    : c,
                                ),
                              }))
                            }
                          />
                        ))}
                      </div>
                    );
                  })
                )}
              </div>
            </section>
          );
        })}
      </div>
    </main>
  );
}
