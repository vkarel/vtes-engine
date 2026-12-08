import { describe, expect, it } from 'vitest';

import {
  parseScenarioFile,
  serializeScenarioDraft,
  type ScenarioDraft,
} from './scenarioSerialization';

function makeSequentialUidFactory() {
  let seq = 0;
  return () => `uid-${++seq}`;
}

describe('scenarioSerialization', () => {
  it('round-trips a scenario draft including custom attributes and card attachments', () => {
    const draft: ScenarioDraft = {
      phase: 'INFLUENCE',
      round: 3,
      activePlayerIndex: 1,
      gameAttributes: [
        { uid: 'ga-1', key: 'customFlag', value: 'true', isCustom: true },
      ],
      players: [
        {
          uid: 'p-1',
          playerExternalId: 'ext-1',
          name: 'Alice',
          preconstructedDeckId: '2P:BH',
          dealStartingCards: true,
          attributes: [
            { uid: 'pa-1', key: 'pool', value: '24' },
            { uid: 'pa-2', key: 'transfers', value: '4' },
          ],
          cards: [
            {
              uid: 'vamp-1',
              cardId: '200016',
              region: 'READY',
              attachedToUid: '',
              attributes: [{ uid: 'ca-1', key: 'blood', value: '5' }],
            },
            {
              uid: 'equip-1',
              cardId: '100001',
              region: 'IN_PLAY',
              attachedToUid: 'vamp-1',
              attributes: [{ uid: 'ca-2', key: 'customEquipNote', value: 'test', isCustom: true }],
            },
          ],
          cardSearch: '',
          selectedCardId: '',
          selectedRegion: 'READY',
          selectedAttachedToUid: '',
        },
        {
          uid: 'p-2',
          playerExternalId: 'ext-2',
          name: 'Bob',
          preconstructedDeckId: 'V5:PV',
          dealStartingCards: false,
          attributes: [{ uid: 'pa-3', key: 'pool', value: '30' }],
          cards: [],
          cardSearch: '',
          selectedCardId: '',
          selectedRegion: 'READY',
          selectedAttachedToUid: '',
        },
      ],
    };

    const json = JSON.stringify(serializeScenarioDraft(draft), null, 2);
    const loaded = parseScenarioFile(json, makeSequentialUidFactory());

    expect(loaded.phase).toBe('INFLUENCE');
    expect(loaded.round).toBe(3);
    expect(loaded.activePlayerIndex).toBe(1);
    expect(loaded.gameAttributes).toEqual([
      { uid: 'uid-1', key: 'customFlag', value: 'true', isCustom: true },
    ]);
    expect(loaded.players).toHaveLength(2);
    expect(loaded.players[0].name).toBe('Alice');
    expect(loaded.players[0].preconstructedDeckId).toBe('2P:BH');
    expect(loaded.players[0].dealStartingCards).toBe(true);
    expect(loaded.players[1].preconstructedDeckId).toBe('V5:PV');
    expect(loaded.players[1].dealStartingCards).toBe(false);
    expect(loaded.players[0].attributes).toEqual([
      { uid: 'uid-2', key: 'pool', value: '24' },
      { uid: 'uid-3', key: 'transfers', value: '4' },
    ]);

    const loadedVamp = loaded.players[0].cards[0];
    const loadedEquip = loaded.players[0].cards[1];
    expect(loadedVamp.cardId).toBe('200016');
    expect(loadedVamp.attachedToUid).toBe('');
    expect(loadedEquip.cardId).toBe('100001');
    expect(loadedEquip.attachedToUid).toBe(loadedVamp.uid);
    expect(loadedEquip.attributes[0].isCustom).toBe(true);
  });

  it('rejects invalid JSON or fewer than 2 players and drops dangling attachment refs', () => {
    expect(() => parseScenarioFile('{not-json')).toThrow('Invalid JSON file.');
    expect(() => parseScenarioFile('[]')).toThrow('JSON object');
    expect(() => parseScenarioFile(JSON.stringify({ players: [{ name: 'Solo' }] }))).toThrow(
      'at least 2 players',
    );

    const parsed = parseScenarioFile(
      JSON.stringify({
        version: 1,
        phase: 'UNKNOWN_PHASE',
        round: -4,
        activePlayerIndex: 99,
        players: [
          {
            name: 'Alice',
            cards: [
              {
                clientId: 'c1',
                cardId: '200016',
                region: 'INVALID_REGION',
                attachedToClientId: 'missing-host',
              },
            ],
          },
          { name: 'Bob', cards: [] },
        ],
      }),
      makeSequentialUidFactory(),
    );

    expect(parsed.phase).toBe('MINION');
    expect(parsed.round).toBe(1);
    expect(parsed.activePlayerIndex).toBe(1);
    expect(parsed.players[0].cards[0].region).toBe('READY');
    expect(parsed.players[0].cards[0].attachedToUid).toBe('');
    expect(parsed.players[0].preconstructedDeckId).toBe('');
    expect(parsed.players[0].dealStartingCards).toBe(true);
  });
});
