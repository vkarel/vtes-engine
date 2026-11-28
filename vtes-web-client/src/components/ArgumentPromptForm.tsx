import { useEffect, useState, type FormEvent } from 'react';

import { useAppDispatch, useAppSelector } from '../store';
import { selectCardById } from '../store/cardsSlice';
import { sendGameMessage } from '../store/wsMiddleware';
import type {
  AllocationSpec,
  ArgumentValue,
  ClientArgumentPrompt,
  EntityChoiceSpec,
  NumberRangeSpec,
  OptionChoiceSpec,
} from '../types/protocol';
import {
  buildProvideArgumentCommand,
  effectiveTargetCap,
  resolveEntityLabel,
  validateAllocationDraft,
} from './argumentPromptUtils';

interface ArgumentPromptFormProps {
  gameId: string;
  playerId: string;
  prompt: ClientArgumentPrompt;
}

export function ArgumentPromptForm({ gameId, playerId, prompt }: ArgumentPromptFormProps) {
  const dispatch = useAppDispatch();
  const playersById = useAppSelector((state) => state.game.playersById);
  const entitiesById = useAppSelector((state) => state.game.entitiesById);
  const selectedEntityId = useAppSelector((state) => state.game.selectedEntityId);
  const cardsById = useAppSelector((state) => state.cards.cardsById);
  const sourceCard = useAppSelector((state) => selectCardById(state, prompt.sourceCardId));

  const submitValue = (value: ArgumentValue) => {
    dispatch(sendGameMessage(buildProvideArgumentCommand(gameId, playerId, prompt, value)));
  };

  const title = `${prompt.actionName ?? prompt.gameActionDefinitionId}: ${prompt.argumentName}`;

  return (
    <div className="prompt-card">
      <div className="prompt-header">
        <div className="prompt-title">{title}</div>
        {sourceCard?.url && (
          <img src={sourceCard.url} alt={sourceCard.name} className="prompt-source-thumb" />
        )}
      </div>

      {!prompt.spec && (
        <LegacyArgumentInput
          gameId={gameId}
          playerId={playerId}
          prompt={prompt}
          selectedEntityId={selectedEntityId}
        />
      )}

      {prompt.spec?.kind === 'NUMBER_RANGE' && (
        <NumberRangeInput spec={prompt.spec} onSubmit={submitValue} />
      )}

      {prompt.spec?.kind === 'ENTITY_CHOICE' && (
        <EntityChoiceInput
          spec={prompt.spec}
          selectedEntityId={selectedEntityId}
          labelFor={(id) => resolveEntityLabel(id, playersById, entitiesById, cardsById)}
          onSubmit={submitValue}
        />
      )}

      {prompt.spec?.kind === 'ALLOCATION' && (
        <AllocationInput
          spec={prompt.spec}
          labelFor={(id) => resolveEntityLabel(id, playersById, entitiesById, cardsById)}
          onSubmit={submitValue}
        />
      )}

      {prompt.spec?.kind === 'OPTION_CHOICE' && (
        <OptionChoiceInput spec={prompt.spec} onSubmit={submitValue} />
      )}
    </div>
  );
}

function LegacyArgumentInput({
  gameId,
  playerId,
  prompt,
  selectedEntityId,
}: {
  gameId: string;
  playerId: string;
  prompt: ClientArgumentPrompt;
  selectedEntityId: string | null;
}) {
  const dispatch = useAppDispatch();
  const [text, setText] = useState('');

  const handleSubmit = (event: FormEvent) => {
    event.preventDefault();
    if (!text.trim()) {
      return;
    }
    dispatch(
      sendGameMessage({
        type: 'PROVIDE_GAME_ACTION_ARGUMENT',
        gameId,
        playerId,
        gameActionId: prompt.gameActionId,
        argumentName: prompt.argumentName,
        value: text.trim(),
      }),
    );
    setText('');
  };

  return (
    <form className="prompt-row" onSubmit={handleSubmit}>
      <input
        type="text"
        value={text}
        onChange={(e) => setText(e.target.value)}
        placeholder={selectedEntityId ? `Value (selected ${selectedEntityId})` : 'Enter argument value'}
      />
      {selectedEntityId && (
        <button type="button" className="secondary-btn" onClick={() => setText(selectedEntityId)}>
          Use Selected
        </button>
      )}
      <button type="submit">Submit</button>
    </form>
  );
}

function NumberRangeInput({
  spec,
  onSubmit,
}: {
  spec: NumberRangeSpec;
  onSubmit: (value: ArgumentValue) => void;
}) {
  const [value, setValue] = useState<number>(spec.min);

  useEffect(() => {
    setValue(spec.min);
  }, [spec.min, spec.max]);

  const quickValues: number[] = [];
  for (let n = spec.min; n <= spec.max && quickValues.length < 10; n += spec.step) {
    quickValues.push(n);
  }

  const valid =
    Number.isInteger(value) &&
    value >= spec.min &&
    value <= spec.max &&
    (value - spec.min) % spec.step === 0;

  return (
    <div className="prompt-stack">
      <div className="muted">
        Choose {spec.min}–{spec.max}
        {spec.unit ? ` ${spec.unit}` : ''}
      </div>
      {quickValues.length > 0 && (
        <div className="button-list">
          {quickValues.map((n) => (
            <button key={n} type="button" onClick={() => onSubmit({ kind: 'NUMBER', value: n })}>
              {n}
              {spec.unit ? ` ${spec.unit}` : ''}
            </button>
          ))}
        </div>
      )}
      {spec.max - spec.min + 1 > quickValues.length && (
        <form
          className="prompt-row"
          onSubmit={(e) => {
            e.preventDefault();
            if (valid) {
              onSubmit({ kind: 'NUMBER', value });
            }
          }}
        >
          <input
            type="number"
            min={spec.min}
            max={spec.max}
            step={spec.step}
            value={value}
            onChange={(e) => setValue(Number.parseInt(e.target.value, 10))}
          />
          <button type="submit" disabled={!valid}>
            Submit
          </button>
        </form>
      )}
    </div>
  );
}

function EntityChoiceInput({
  spec,
  selectedEntityId,
  labelFor,
  onSubmit,
}: {
  spec: EntityChoiceSpec;
  selectedEntityId: string | null;
  labelFor: (id: string) => string;
  onSubmit: (value: ArgumentValue) => void;
}) {
  const [selectedIds, setSelectedIds] = useState<string[]>([]);

  useEffect(() => {
    setSelectedIds([]);
  }, [spec]);

  const singleSelect = spec.minSelections === 1 && spec.maxSelections === 1;
  const candidateSelected =
    selectedEntityId && spec.candidateIds.includes(selectedEntityId) ? selectedEntityId : null;

  const toggleId = (id: string) => {
    setSelectedIds((prev) => {
      if (prev.includes(id)) {
        return prev.filter((item) => item !== id);
      }
      if (prev.length >= spec.maxSelections) {
        return prev;
      }
      return [...prev, id];
    });
  };

  return (
    <div className="prompt-stack">
      <div className="muted">
        Select {spec.minSelections === spec.maxSelections ? spec.minSelections : `${spec.minSelections}–${spec.maxSelections}`}{' '}
        target ({spec.entityTypes.join(' / ')}) — highlighted on table
      </div>
      {spec.candidateIds.length === 0 ? (
        <div className="muted">No eligible targets available.</div>
      ) : singleSelect ? (
        <div className="prompt-stack">
          {candidateSelected && (
            <button
              type="button"
              onClick={() => onSubmit({ kind: 'ENTITIES', entityIds: [candidateSelected] })}
            >
              Confirm Table Selection: {labelFor(candidateSelected)}
            </button>
          )}
          <div className="button-list">
            {spec.candidateIds.map((id) => (
              <button
                key={id}
                type="button"
                className={id === candidateSelected ? '' : 'secondary-btn'}
                onClick={() => onSubmit({ kind: 'ENTITIES', entityIds: [id] })}
              >
                {labelFor(id)}
              </button>
            ))}
          </div>
        </div>
      ) : (
        <div className="prompt-stack">
          <div className="button-list">
            {spec.candidateIds.map((id) => {
              const picked = selectedIds.includes(id);
              return (
                <button
                  key={id}
                  type="button"
                  className={picked ? '' : 'secondary-btn'}
                  onClick={() => toggleId(id)}
                >
                  {picked ? '✓ ' : ''}
                  {labelFor(id)}
                </button>
              );
            })}
          </div>
          <button
            type="button"
            disabled={
              selectedIds.length < spec.minSelections || selectedIds.length > spec.maxSelections
            }
            onClick={() => onSubmit({ kind: 'ENTITIES', entityIds: selectedIds })}
          >
            Confirm ({selectedIds.length})
          </button>
        </div>
      )}
    </div>
  );
}

function AllocationInput({
  spec,
  labelFor,
  onSubmit,
}: {
  spec: AllocationSpec;
  labelFor: (id: string) => string;
  onSubmit: (value: ArgumentValue) => void;
}) {
  const [draft, setDraft] = useState<Record<string, number>>({});

  useEffect(() => {
    setDraft({});
  }, [spec]);

  const status = validateAllocationDraft(spec, draft);

  const stepAmount = (id: string, delta: number) => {
    setDraft((prev) => {
      const current = prev[id] ?? 0;
      const cap = effectiveTargetCap(spec, id) ?? spec.maxTotal;
      let nextVal = current + delta;
      if (delta > 0 && current === 0 && spec.minPerTarget > 1) {
        nextVal = spec.minPerTarget;
      } else if (delta < 0 && nextVal < spec.minPerTarget) {
        nextVal = 0;
      }
      nextVal = Math.max(0, Math.min(cap, nextVal));
      return { ...prev, [id]: nextVal };
    });
  };

  const cleanedAllocations = (): Record<string, number> => {
    const out: Record<string, number> = {};
    for (const [id, amount] of Object.entries(draft)) {
      if (amount > 0) {
        out[id] = amount;
      }
    }
    return out;
  };

  return (
    <div className="prompt-stack">
      <div className="muted">
        Allocate {spec.minTotal === spec.maxTotal ? spec.maxTotal : `${spec.minTotal}–${spec.maxTotal}`}
        {spec.unit ? ` ${spec.unit}` : ''} across &ge; {spec.minTargets} target(s). Assigned:{' '}
        <strong>
          {status.total} / {spec.maxTotal}
        </strong>
      </div>
      <div className="allocation-list">
        {spec.candidateIds.map((id) => {
          const amount = draft[id] ?? 0;
          const cap = effectiveTargetCap(spec, id) ?? spec.maxTotal;
          return (
            <div key={id} className="allocation-row">
              <span className="allocation-label">{labelFor(id)}</span>
              <div className="allocation-controls">
                <button
                  type="button"
                  className="secondary-btn"
                  disabled={amount <= 0}
                  onClick={() => stepAmount(id, -1)}
                >
                  -
                </button>
                <span className="allocation-value">{amount}</span>
                <button
                  type="button"
                  className="secondary-btn"
                  disabled={amount >= cap || status.total >= spec.maxTotal}
                  onClick={() => stepAmount(id, 1)}
                >
                  +
                </button>
              </div>
            </div>
          );
        })}
      </div>
      {status.reason && <div className="muted">{status.reason}</div>}
      <button
        type="button"
        disabled={!status.valid}
        onClick={() => onSubmit({ kind: 'ALLOCATION', allocations: cleanedAllocations() })}
      >
        Confirm Allocations
      </button>
    </div>
  );
}

function OptionChoiceInput({
  spec,
  onSubmit,
}: {
  spec: OptionChoiceSpec;
  onSubmit: (value: ArgumentValue) => void;
}) {
  const [filter, setFilter] = useState('');
  const [selected, setSelected] = useState<string[]>([]);

  useEffect(() => {
    setFilter('');
    setSelected([]);
  }, [spec]);

  const query = filter.trim().toLowerCase();
  const visible = spec.options.filter(
    (opt) =>
      !query ||
      opt.label.toLowerCase().includes(query) ||
      opt.value.toLowerCase().includes(query),
  );
  const singleSelect = spec.minSelections === 1 && spec.maxSelections === 1;

  const toggleOption = (val: string) => {
    setSelected((prev) => {
      if (prev.includes(val)) {
        return prev.filter((item) => item !== val);
      }
      if (prev.length >= spec.maxSelections) {
        return prev;
      }
      return [...prev, val];
    });
  };

  return (
    <div className="prompt-stack">
      <div className="muted">Choose {spec.domain}</div>
      {spec.options.length > 8 && (
        <input
          type="text"
          value={filter}
          onChange={(e) => setFilter(e.target.value)}
          placeholder={`Filter ${spec.domain.toLowerCase()}...`}
        />
      )}
      <div className="option-scroll button-list">
        {visible.map((opt) => {
          const picked = selected.includes(opt.value);
          return (
            <button
              key={opt.value}
              type="button"
              className={singleSelect || !picked ? 'secondary-btn' : ''}
              onClick={() =>
                singleSelect
                  ? onSubmit({ kind: 'OPTIONS', values: [opt.value] })
                  : toggleOption(opt.value)
              }
            >
              {opt.label}
            </button>
          );
        })}
      </div>
      {!singleSelect && (
        <button
          type="button"
          disabled={selected.length < spec.minSelections || selected.length > spec.maxSelections}
          onClick={() => onSubmit({ kind: 'OPTIONS', values: selected })}
        >
          Confirm ({selected.length})
        </button>
      )}
    </div>
  );
}
