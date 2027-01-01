import { useEffect, useRef, useState, type FormEvent } from 'react';
import { useTranslation } from 'react-i18next';

import { useAppDispatch, useAppSelector } from '../store';
import {
  clearCommunityError,
  fetchCommunityState,
  sendCommunityChat,
  sendCommunityHeartbeat,
} from '../store/communitySlice';
import { DismissibleAlert } from './DismissibleAlert';

const COMMUNITY_POLL_INTERVAL_MS = 3_000;

function formatTime(epochMs: number): string {
  const date = new Date(epochMs);
  const hours = String(date.getHours()).padStart(2, '0');
  const minutes = String(date.getMinutes()).padStart(2, '0');
  return `${hours}:${minutes}`;
}

/**
 * Displays currently online players (with Online / In Game / Guest badges) alongside a shared
 * lobby chat feed on the Games screen.
 */
export function LobbyChatPanel() {
  const { t } = useTranslation();
  const dispatch = useAppDispatch();
  const authUser = useAppSelector((state) => state.auth.user);
  const { onlinePlayers, messages, sending, error } = useAppSelector((state) => state.community);

  const [draft, setDraft] = useState('');
  const feedRef = useRef<HTMLDivElement | null>(null);
  const stickToBottomRef = useRef(true);

  useEffect(() => {
    const sync = () => {
      if (authUser) {
        void dispatch(sendCommunityHeartbeat({ status: 'LOBBY' }));
      } else {
        void dispatch(fetchCommunityState());
      }
    };
    sync();
    const timer = globalThis.setInterval(sync, COMMUNITY_POLL_INTERVAL_MS);
    return () => globalThis.clearInterval(timer);
  }, [authUser, dispatch]);

  useEffect(() => {
    const el = feedRef.current;
    if (el && stickToBottomRef.current) {
      el.scrollTop = el.scrollHeight;
    }
  }, [messages.length]);

  const handleFeedScroll = () => {
    const el = feedRef.current;
    if (!el) {
      return;
    }
    const distanceFromBottom = el.scrollHeight - el.scrollTop - el.clientHeight;
    stickToBottomRef.current = distanceFromBottom < 32;
  };

  const handleSend = async (event: FormEvent) => {
    event.preventDefault();
    const trimmed = draft.trim();
    if (!authUser || !trimmed || sending) {
      return;
    }
    const result = await dispatch(sendCommunityChat({ text: trimmed }));
    if (sendCommunityChat.fulfilled.match(result)) {
      setDraft('');
      stickToBottomRef.current = true;
    }
  };

  return (
    <section className="lobby-card community-panel" aria-label={t('community.title')}>
      <div className="community-layout">
        <div className="online-players-pane">
          <div className="lobby-header">
            <h3>{t('community.onlinePlayers', { count: onlinePlayers.length })}</h3>
          </div>
          {onlinePlayers.length === 0 ? (
            <p className="muted">{t('community.noOnlinePlayers')}</p>
          ) : (
            <ul className="online-players-list">
              {onlinePlayers.map((player) => {
                const isMe = authUser?.playerId === player.playerId;
                return (
                  <li key={player.playerId} className="online-player-row">
                    <span
                      className={`online-dot${player.status === 'IN_GAME' ? ' is-in-game' : ''}`}
                      aria-hidden="true"
                    />
                    <span className="online-player-name">{player.displayName}</span>
                    {isMe && <span className="pill pill-connecting">{t('lobby.badgeYou')}</span>}
                    {player.guest && (
                      <span className="pill pill-waiting">{t('auth.guestBadge')}</span>
                    )}
                    {player.status === 'IN_GAME' && (
                      <span className="pill pill-ready">{t('community.inGameBadge')}</span>
                    )}
                  </li>
                );
              })}
            </ul>
          )}
        </div>

        <div className="lobby-chat-pane">
          <div className="lobby-header">
            <h3>{t('community.chatTitle')}</h3>
          </div>

          {error && (
            <DismissibleAlert
              message={error}
              actionLabel={t('lobby.dismiss')}
              onAction={() => dispatch(clearCommunityError())}
            />
          )}

          <div
            className="lobby-chat-feed"
            ref={feedRef}
            onScroll={handleFeedScroll}
            role="log"
            aria-live="polite"
          >
            {messages.length === 0 ? (
              <p className="muted">{t('community.noMessages')}</p>
            ) : (
              messages.map((msg) => (
                <div key={msg.id} className="lobby-chat-msg">
                  <span className="lobby-chat-time">{formatTime(msg.sentAtEpochMs)}</span>
                  <strong className="lobby-chat-author">{msg.senderName}:</strong>{' '}
                  <span className="lobby-chat-text">{msg.text}</span>
                </div>
              ))
            )}
          </div>

          {authUser ? (
            <form className="lobby-chat-form" onSubmit={(e) => void handleSend(e)}>
              <input
                type="text"
                maxLength={500}
                value={draft}
                onChange={(e) => setDraft(e.target.value)}
                placeholder={t('community.messagePlaceholder')}
                aria-label={t('community.messagePlaceholder')}
              />
              <button type="submit" disabled={sending || !draft.trim()}>
                {sending ? t('community.sending') : t('community.send')}
              </button>
            </form>
          ) : (
            <div className="muted">{t('community.signInToChat')}</div>
          )}
        </div>
      </div>
    </section>
  );
}
