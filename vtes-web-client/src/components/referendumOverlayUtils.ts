import type { TFunction } from 'i18next';

import i18n from '../i18n';
import type {
  ClientEntity,
  ClientPlayer,
  ClientReferendum,
  KrcgCard,
} from '../types/protocol';

export interface ReferendumVoterLine {
  key: string;
  label: string;
  playerName: string | null;
  amountLabel: string;
  entityId: string | null;
}

export interface ReferendumSideTally {
  total: number;
  voters: ReferendumVoterLine[];
}

function resolvePlayerDisplayName(
  playerId: string | null | undefined,
  playersById: Record<string, ClientPlayer>,
): string | null {
  if (!playerId) {
    return null;
  }
  const player = playersById[playerId];
  return player?.attributes?.name ?? playerId.slice(0, 8);
}

function resolveEntityLabel(
  entityId: string | null | undefined,
  entitiesById: Record<string, ClientEntity>,
  cardsById: Record<string, KrcgCard>,
): string | null {
  if (!entityId) {
    return null;
  }
  const entity = entitiesById[entityId];
  if (!entity) {
    return null;
  }
  const card = entity.cardId ? cardsById[entity.cardId] : undefined;
  return card?.name ?? entity.cardId ?? entity.type;
}

/**
 * Builds the In Favor / Against vote totals and per-side voter breakdowns for an active
 * referendum overlay.
 */
export function buildReferendumTally(
  referendum: ClientReferendum,
  playersById: Record<string, ClientPlayer>,
  entitiesById: Record<string, ClientEntity>,
  cardsById: Record<string, KrcgCard>,
  t: TFunction = i18n.t,
): { inFavor: ReferendumSideTally; against: ReferendumSideTally } {
  const forVoters: ReferendumVoterLine[] = [];
  const againstVoters: ReferendumVoterLine[] = [];

  (referendum.castVotes ?? []).forEach((vote, idx) => {
    const playerName = resolvePlayerDisplayName(vote.playerId, playersById);
    const targetList = vote.side === 'AGAINST' ? againstVoters : forVoters;
    const key = `vote-${idx}-${vote.kind}-${vote.sourceId}-${vote.side}`;

    if (vote.kind === 'EDGE') {
      targetList.push({
        key,
        label: t('referendumTally.theEdge'),
        playerName,
        amountLabel: '+1',
        entityId: null,
      });
      return;
    }

    if (vote.kind === 'PLAYER') {
      targetList.push({
        key,
        label: playerName ?? t('referendumTally.playerFallback'),
        playerName: null,
        amountLabel: `+${vote.amount}`,
        entityId: null,
      });
      return;
    }

    const sourceLabel =
      resolveEntityLabel(vote.sourceId, entitiesById, cardsById) ?? vote.sourceId.slice(0, 8);
    targetList.push({
      key,
      label: sourceLabel,
      playerName,
      amountLabel: `+${vote.amount}`,
      entityId: entitiesById[vote.sourceId] ? vote.sourceId : null,
    });
  });

  if (referendum.priscusVotesFor > 0) {
    forVoters.push({
      key: 'priscus-block-for',
      label: t('referendumTally.priscusBlock'),
      playerName: null,
      amountLabel: `+${referendum.priscusVotesFor}`,
      entityId: null,
    });
  }
  if (referendum.priscusVotesAgainst > 0) {
    againstVoters.push({
      key: 'priscus-block-against',
      label: t('referendumTally.priscusBlock'),
      playerName: null,
      amountLabel: `+${referendum.priscusVotesAgainst}`,
      entityId: null,
    });
  }

  (referendum.castBallots ?? []).forEach((ballot, idx) => {
    const playerName = resolvePlayerDisplayName(ballot.playerId, playersById);
    const minionLabel =
      resolveEntityLabel(ballot.minionId, entitiesById, cardsById) ?? ballot.minionId.slice(0, 8);
    const targetList = ballot.side === 'AGAINST' ? againstVoters : forVoters;
    targetList.push({
      key: `ballot-${idx}-${ballot.minionId}-${ballot.side}`,
      label: minionLabel,
      playerName,
      amountLabel: t('referendumTally.ballot'),
      entityId: entitiesById[ballot.minionId] ? ballot.minionId : null,
    });
  });

  return {
    inFavor: {
      total: referendum.effectiveVotesFor,
      voters: forVoters,
    },
    against: {
      total: referendum.effectiveVotesAgainst,
      voters: againstVoters,
    },
  };
}
