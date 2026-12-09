import { useEffect, useState, type FormEvent } from 'react';
import { useTranslation } from 'react-i18next';

import {
  translateActionDescription,
  translateArgumentLabel,
  translateEntityType,
  translateGameAction,
  translateOptionDomain,
  translateOptionLabel,
  translateUnit,
} from '../i18n';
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
  computeNumberRangeSplit,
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
  const { t } = useTranslation();
  const dispatch = useAppDispatch();
  const playersById = useAppSelector((state) => state.game.playersById);
  const entitiesById = useAppSelector((state) => state.game.entitiesById);
  const selectedEntityId = useAppSelector((state) => state.game.selectedEntityId);
  const cardsById = useAppSelector((state) => state.cards.cardsById);
  const sourceCard = useAppSelector((state) => selectCardById(state, prompt.sourceCardId));

  const submitValue = (value: ArgumentValue) => {
    dispatch(sendGameMessage(buildProvideArgumentCommand(gameId, playerId, prompt, value)));
  };

  const handleCancelAction = () => {
    dispatch(
      sendGameMessage({
        type: 'CANCEL_GAME_ACTION',
        gameId,
        playerId,
        gameActionId: prompt.gameActionId,
      }),
    );
  };

  const actionLabel =
    prompt.actionName && prompt.actionName.trim().length > 0
      ? translateGameAction(t, prompt.gameActionDefinitionId, prompt.actionName)
      : sourceCard?.name ?? translateGameAction(t, prompt.gameActionDefinitionId, prompt.actionName);
  const argLabel =
    prompt.argumentDescription && prompt.argumentDescription.trim().length > 0
      ? prompt.argumentDescription
      : translateArgumentLabel(t, prompt.gameActionDefinitionId, prompt.argumentName);
  const actionDescription = translateActionDescription(
    t,
    prompt.actionDescriptionI18n,
    prompt.actionDescription,
  );
  const title = `${actionLabel}: ${argLabel}`;

  return (
    <div className="prompt-card">
      <div className="prompt-header">
        <div>
          <div className="prompt-title">{title}</div>
          {actionDescription && (
            <div className="muted" style={{ fontSize: '0.85em', marginTop: 2 }}>
              {actionDescription}
            </div>
          )}
        </div>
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

      {prompt.cancellable && (
        <div className="prompt-actions" style={{ marginTop: 8 }}>
          <button type="button" className="btn-secondary" onClick={handleCancelAction}>
            {t('argumentPrompt.cancelAction')}
          </button>
        </div>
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
  const { t } = useTranslation();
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
        placeholder={
          selectedEntityId
            ? t('argumentPrompt.valueSelected', { id: selectedEntityId })
            : t('argumentPrompt.enterValue')
        }
      />
      {selectedEntityId && (
        <button type="button" className="secondary-btn" onClick={() => setText(selectedEntityId)}>
          {t('argumentPrompt.useSelected')}
        </button>
      )}
      <button type="submit">{t('argumentPrompt.submit')}</button>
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
  const { t } = useTranslation();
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
  const split = computeNumberRangeSplit(spec, value);
  if (split) {
    const leftUnit = translateUnit(t, split.leftLabel) ?? split.leftLabel;
    const rightUnit = translateUnit(t, split.rightLabel) ?? split.rightLabel;
    const rightBoundLabel = split.capped ? `${spec.max}/${split.total}` : String(split.total);
    return (
      <form
        className="prompt-stack"
        onSubmit={(e) => {
          e.preventDefault();
          if (valid) {
            onSubmit({ kind: 'NUMBER', value: split.value });
          }
        }}
      >
        <div className="split-slider-summary">
          <span className={split.leftCount > 0 ? 'split-slider-pill is-active' : 'split-slider-pill'}>
            {split.leftCount} {leftUnit}
          </span>
          <span className={split.rightCount > 0 ? 'split-slider-pill is-active' : 'split-slider-pill'}>
            {split.rightCount} {rightUnit}
          </span>
        </div>
        <div className="split-slider-row">
          <button
            type="button"
            className="secondary-btn split-slider-endpoint"
            onClick={() => setValue(spec.min)}
          >
            {leftUnit} ({spec.min})
          </button>
          <input
            type="range"
            className="split-slider-input"
            min={spec.min}
            max={spec.max}
            step={spec.step}
            value={split.value}
            disabled={spec.min === spec.max}
            aria-label={`${leftUnit} (${spec.min}) - ${rightUnit} (${rightBoundLabel})`}
            onChange={(e) => setValue(Number.parseInt(e.target.value, 10))}
          />
          <button
            type="button"
            className="secondary-btn split-slider-endpoint"
            disabled={spec.min === spec.max}
            onClick={() => setValue(spec.max)}
          >
            {rightUnit} ({rightBoundLabel})
          </button>
        </div>
        <button type="submit" disabled={!valid}>
          {t('argumentPrompt.confirmSplit', {
            leftCount: split.leftCount,
            leftLabel: leftUnit,
            rightCount: split.rightCount,
            rightLabel: rightUnit,
          })}
        </button>
      </form>
    );
  }

  const translatedUnit = translateUnit(t, spec.unit);
  const unitSuffix = translatedUnit ? ` ${translatedUnit}` : '';

  return (
    <div className="prompt-stack">
      <div className="muted">
        {t('argumentPrompt.chooseRange', {
          range: `${spec.min}–${spec.max}`,
          unit: unitSuffix,
        })}
      </div>
      {quickValues.length > 0 && (
        <div className="button-list">
          {quickValues.map((n) => (
            <button key={n} type="button" onClick={() => onSubmit({ kind: 'NUMBER', value: n })}>
              {n}
              {unitSuffix}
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
            {t('argumentPrompt.submit')}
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
  const { t } = useTranslation();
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

  const countLabel =
    spec.minSelections === spec.maxSelections
      ? String(spec.minSelections)
      : `${spec.minSelections}–${spec.maxSelections}`;
  const typeLabels = spec.entityTypes.map((type) => translateEntityType(t, type)).join(' / ');

  return (
    <div className="prompt-stack">
      <div className="muted">
        {t('argumentPrompt.selectTarget', { count: countLabel, types: typeLabels })}
      </div>
      {spec.candidateIds.length === 0 ? (
        <div className="prompt-stack">
          <div className="muted">{t('argumentPrompt.noEligibleTargets')}</div>
          {spec.minSelections === 0 && (
            <button
              type="button"
              onClick={() => onSubmit({ kind: 'ENTITIES', entityIds: [] })}
            >
              {t('argumentPrompt.confirmCount', { count: 0 })}
            </button>
          )}
        </div>
      ) : singleSelect ? (
        <div className="prompt-stack">
          {candidateSelected && (
            <button
              type="button"
              onClick={() => onSubmit({ kind: 'ENTITIES', entityIds: [candidateSelected] })}
            >
              {t('argumentPrompt.confirmTableSelection', { label: labelFor(candidateSelected) })}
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
            {t('argumentPrompt.confirmCount', { count: selectedIds.length })}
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
  const { t } = useTranslation();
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

  const translatedUnit = translateUnit(t, spec.unit);
  const unitSuffix = translatedUnit ? ` ${translatedUnit}` : '';

  return (
    <div className="prompt-stack">
      <div className="muted">
        {t('argumentPrompt.allocateHeader', {
          total: spec.minTotal === spec.maxTotal ? String(spec.maxTotal) : `${spec.minTotal}–${spec.maxTotal}`,
          unit: unitSuffix,
          minTargets: spec.minTargets,
        })}{' '}
        {t('argumentPrompt.assigned')}{' '}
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
        {t('argumentPrompt.confirmAllocations')}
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
  const { t } = useTranslation();
  const [filter, setFilter] = useState('');
  const [selected, setSelected] = useState<string[]>(() => spec.preselected ?? []);

  useEffect(() => {
    setFilter('');
    setSelected(spec.preselected ?? []);
  }, [spec]);

  const query = filter.trim().toLowerCase();
  const visible = spec.options.filter((opt) => {
    const localizedLabel = translateOptionLabel(t, spec.domain, opt.value, opt.label);
    return (
      !query ||
      localizedLabel.toLowerCase().includes(query) ||
      opt.label.toLowerCase().includes(query) ||
      opt.value.toLowerCase().includes(query)
    );
  });
  const hasPreselected = Boolean(spec.preselected && spec.preselected.length > 0);
  const singleSelect = spec.minSelections === 1 && spec.maxSelections === 1 && !hasPreselected;
  const domainLabel = translateOptionDomain(t, spec.domain);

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
      <div className="muted">{t('argumentPrompt.chooseDomain', { domain: domainLabel })}</div>
      {spec.options.length > 8 && (
        <input
          type="text"
          value={filter}
          onChange={(e) => setFilter(e.target.value)}
          placeholder={t('argumentPrompt.filterDomain', { domain: domainLabel.toLowerCase() })}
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
              {translateOptionLabel(t, spec.domain, opt.value, opt.label)}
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
          {t('argumentPrompt.confirmCount', { count: selected.length })}
        </button>
      )}
    </div>
  );
}
