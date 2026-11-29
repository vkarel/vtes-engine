import { useMemo, useState } from 'react';

import { useAppDispatch, useAppSelector } from '../store';
import { clearLobbyError, createScenario } from '../store/lobbySlice';
import { connectWs } from '../store/wsMiddleware';

const DEFAULT_WS_URL = import.meta.env.VITE_WS_URL ?? 'ws://localhost:8080/ws';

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

interface AttributeEntry {
  uid: string;
  key: string;
  value: string;
}

interface DraftCard {
  uid: string;
  cardId: string;
  region: string;
  attributes: AttributeEntry[];
}

interface DraftPlayer {
  uid: string;
  playerExternalId: string;
  name: string;
  attributes: AttributeEntry[];
  cards: DraftCard[];
  cardSearch: string;
  selectedCardId: string;
  selectedRegion: string;
}

function newUid(): string {
  return globalThis.crypto.randomUUID();
}

function createDefaultPlayer(index: number): DraftPlayer {
  const defaultNames = ['Alice', 'Bob', 'Charles', 'Diana', 'Eve'];
  const name = defaultNames[index] ?? `Player ${index + 1}`;
  return {
    uid: newUid(),
    playerExternalId: newUid(),
    name,
    attributes: [
      { uid: newUid(), key: 'pool', value: '30' },
      { uid: newUid(), key: 'transfers', value: '4' },
      { uid: newUid(), key: 'masterActions', value: '1' },
    ],
    cards: [],
    cardSearch: '',
    selectedCardId: '',
    selectedRegion: 'READY',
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

export function ScenarioBuilderPanel() {
  const dispatch = useAppDispatch();
  const busy = useAppSelector((state) => state.lobby.busy);
  const error = useAppSelector((state) => state.lobby.error);
  const cardsById = useAppSelector((state) => state.cards.cardsById);

  const [phase, setPhase] = useState<string>('MINION');
  const [round, setRound] = useState<number>(1);
  const [activePlayerIndex, setActivePlayerIndex] = useState<number>(0);
  const [gameAttributes, setGameAttributes] = useState<AttributeEntry[]>([]);
  const [players, setPlayers] = useState<DraftPlayer[]>(() => [
    createDefaultPlayer(0),
    createDefaultPlayer(1),
  ]);

  const allCards = useMemo(
    () =>
      Object.values(cardsById).sort((a, b) => a.name.localeCompare(b.name)),
    [cardsById],
  );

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
      const next = prev.filter((_, idx) => idx !== index);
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
          attributes: toAttributeMap(p.attributes),
          cards: p.cards.map((c) => ({
            cardId: c.cardId.trim(),
            region: c.region,
            attributes: toAttributeMap(c.attributes),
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

  return (
    <main className="lobby-shell">
      {error && (
        <div className="lobby-error" role="alert">
          <span>{error}</span>
          <button type="button" className="secondary-btn" onClick={() => dispatch(clearLobbyError())}>
            Dismiss
          </button>
        </div>
      )}

      <section className="panel-card">
        <div className="scenario-header">
          <div>
            <h2>Scenario Builder</h2>
            <p className="hint">
              Configure players, minions/cards, custom attributes, starting phase, and active player.
              All players start with 4 transfers by default.
            </p>
          </div>
          <div className="action-buttons">
            <button type="button" className="secondary-btn" onClick={addPlayer}>
              + Add Player
            </button>
            <button type="button" disabled={busy || players.length < 2} onClick={() => void handleStartScenario()}>
              {busy ? 'Starting...' : 'Start Scenario'}
            </button>
          </div>
        </div>

        <div className="scenario-setup-grid">
          <div className="form-row">
            <label htmlFor="scenario-phase">Starting Phase</label>
            <select
              id="scenario-phase"
              value={phase}
              onChange={(e) => setPhase(e.target.value)}
            >
              {PHASES.map((p) => (
                <option key={p} value={p}>
                  {p}
                </option>
              ))}
            </select>
          </div>

          <div className="form-row">
            <label htmlFor="scenario-active-player">Active Player</label>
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
            <label htmlFor="scenario-round">Round</label>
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
            <span className="hint">Game Attributes</span>
            <button
              type="button"
              className="secondary-btn"
              onClick={() =>
                setGameAttributes((prev) => [...prev, { uid: newUid(), key: '', value: '' }])
              }
            >
              + Game Attribute
            </button>
          </div>
          {gameAttributes.map((attr) => (
            <div key={attr.uid} className="scenario-attr-row">
              <input
                type="text"
                placeholder="Attribute key"
                value={attr.key}
                onChange={(e) =>
                  setGameAttributes((prev) =>
                    prev.map((a) => (a.uid === attr.uid ? { ...a, key: e.target.value } : a)),
                  )
                }
              />
              <input
                type="text"
                placeholder="Value"
                value={attr.value}
                onChange={(e) =>
                  setGameAttributes((prev) =>
                    prev.map((a) => (a.uid === attr.uid ? { ...a, value: e.target.value } : a)),
                  )
                }
              />
              <button
                type="button"
                className="danger-btn"
                onClick={() =>
                  setGameAttributes((prev) => prev.filter((a) => a.uid !== attr.uid))
                }
              >
                ×
              </button>
            </div>
          ))}
        </div>
      </section>

      <div className="scenario-players-grid">
        {players.map((player, playerIdx) => {
          const query = player.cardSearch.trim().toLowerCase();
          const matchingCards = query
            ? allCards
                .filter(
                  (c) =>
                    c.name.toLowerCase().includes(query) ||
                    c.id.toLowerCase().includes(query),
                )
                .slice(0, 40)
            : allCards.slice(0, 40);

          const effectiveCardId =
            player.selectedCardId || matchingCards[0]?.id || player.cardSearch.trim();

          return (
            <section key={player.uid} className="panel-card scenario-player-card">
              <div className="scenario-player-header">
                <h3>
                  Seat {playerIdx + 1}: {player.name || 'Unnamed'}
                  {activePlayerIndex === playerIdx ? ' (Active)' : ''}
                </h3>
                {players.length > 2 && (
                  <button
                    type="button"
                    className="danger-btn"
                    onClick={() => removePlayer(playerIdx)}
                  >
                    Remove Player
                  </button>
                )}
              </div>

              <div className="form-row">
                <label htmlFor={`player-name-${player.uid}`}>Player Name</label>
                <input
                  id={`player-name-${player.uid}`}
                  type="text"
                  value={player.name}
                  onChange={(e) =>
                    updatePlayer(player.uid, (p) => ({ ...p, name: e.target.value }))
                  }
                />
              </div>

              <div className="scenario-attr-section">
                <div className="scenario-attr-header">
                  <span className="hint">Player Attributes</span>
                  <button
                    type="button"
                    className="secondary-btn"
                    onClick={() =>
                      updatePlayer(player.uid, (p) => ({
                        ...p,
                        attributes: [...p.attributes, { uid: newUid(), key: '', value: '' }],
                      }))
                    }
                  >
                    + Attribute
                  </button>
                </div>
                {player.attributes.map((attr) => (
                  <div key={attr.uid} className="scenario-attr-row">
                    <input
                      type="text"
                      placeholder="key (e.g. pool, transfers)"
                      value={attr.key}
                      onChange={(e) =>
                        updatePlayer(player.uid, (p) => ({
                          ...p,
                          attributes: p.attributes.map((a) =>
                            a.uid === attr.uid ? { ...a, key: e.target.value } : a,
                          ),
                        }))
                      }
                    />
                    <input
                      type="text"
                      placeholder="value"
                      value={attr.value}
                      onChange={(e) =>
                        updatePlayer(player.uid, (p) => ({
                          ...p,
                          attributes: p.attributes.map((a) =>
                            a.uid === attr.uid ? { ...a, value: e.target.value } : a,
                          ),
                        }))
                      }
                    />
                    <button
                      type="button"
                      className="danger-btn"
                      onClick={() =>
                        updatePlayer(player.uid, (p) => ({
                          ...p,
                          attributes: p.attributes.filter((a) => a.uid !== attr.uid),
                        }))
                      }
                    >
                      ×
                    </button>
                  </div>
                ))}
              </div>

              <div className="scenario-add-card-box">
                <span className="hint">Add Minion / Card</span>
                <div className="scenario-add-card-controls">
                  <input
                    type="text"
                    placeholder="Search card name or ID..."
                    aria-label={`Search card for ${player.name}`}
                    value={player.cardSearch}
                    onChange={(e) =>
                      updatePlayer(player.uid, (p) => ({
                        ...p,
                        cardSearch: e.target.value,
                        selectedCardId: '',
                      }))
                    }
                  />
                  <select
                    aria-label={`Select card for ${player.name}`}
                    value={effectiveCardId}
                    onChange={(e) =>
                      updatePlayer(player.uid, (p) => ({ ...p, selectedCardId: e.target.value }))
                    }
                  >
                    {matchingCards.length === 0 ? (
                      <option value={player.cardSearch.trim()}>
                        {player.cardSearch.trim() || 'Type card ID'}
                      </option>
                    ) : (
                      matchingCards.map((c) => (
                        <option key={c.id} value={c.id}>
                          {c.name} [{c.id}] ({c.types.join('/')})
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
                        {r}
                      </option>
                    ))}
                  </select>
                  <button
                    type="button"
                    disabled={!effectiveCardId}
                    onClick={() =>
                      updatePlayer(player.uid, (p) => ({
                        ...p,
                        cards: [
                          ...p.cards,
                          {
                            uid: newUid(),
                            cardId: effectiveCardId,
                            region: p.selectedRegion,
                            attributes: [],
                          },
                        ],
                      }))
                    }
                  >
                    + Add Card
                  </button>
                </div>
              </div>

              <div className="scenario-cards-list">
                {player.cards.length === 0 ? (
                  <p className="hint">No cards placed yet.</p>
                ) : (
                  player.cards.map((card) => {
                    const cardMeta = cardsById[card.cardId];
                    return (
                      <div key={card.uid} className="scenario-card-item">
                        <div className="scenario-card-item-header">
                          <strong>
                            {cardMeta ? cardMeta.name : `Card ${card.cardId}`} [{card.cardId}]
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
                                  {r}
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
                                            { uid: newUid(), key: '', value: '' },
                                          ],
                                        }
                                      : c,
                                  ),
                                }))
                              }
                            >
                              + Attr
                            </button>
                            <button
                              type="button"
                              className="danger-btn"
                              onClick={() =>
                                updatePlayer(player.uid, (p) => ({
                                  ...p,
                                  cards: p.cards.filter((c) => c.uid !== card.uid),
                                }))
                              }
                            >
                              ×
                            </button>
                          </div>
                        </div>
                        {card.attributes.map((attr) => (
                          <div key={attr.uid} className="scenario-attr-row">
                            <input
                              type="text"
                              placeholder="attr (e.g. blood, locked)"
                              value={attr.key}
                              onChange={(e) =>
                                updatePlayer(player.uid, (p) => ({
                                  ...p,
                                  cards: p.cards.map((c) =>
                                    c.uid === card.uid
                                      ? {
                                          ...c,
                                          attributes: c.attributes.map((a) =>
                                            a.uid === attr.uid ? { ...a, key: e.target.value } : a,
                                          ),
                                        }
                                      : c,
                                  ),
                                }))
                              }
                            />
                            <input
                              type="text"
                              placeholder="value"
                              value={attr.value}
                              onChange={(e) =>
                                updatePlayer(player.uid, (p) => ({
                                  ...p,
                                  cards: p.cards.map((c) =>
                                    c.uid === card.uid
                                      ? {
                                          ...c,
                                          attributes: c.attributes.map((a) =>
                                            a.uid === attr.uid ? { ...a, value: e.target.value } : a,
                                          ),
                                        }
                                      : c,
                                  ),
                                }))
                              }
                            />
                            <button
                              type="button"
                              className="danger-btn"
                              onClick={() =>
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
                            >
                              ×
                            </button>
                          </div>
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
