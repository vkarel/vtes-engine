/**
 * Serialization mode emitted by {@code vtes-engine}'s {@code ClientStateSerializer}.
 */
export type ClientSerializationMode = 'ALL' | 'DIRTY';

export type EntityType =
  | 'GAME'
  | 'PLAYER'
  | 'MINION'
  | 'CARD'
  | 'GAME_ACTION'
  | 'ACTION'
  | 'ACTION_EFFECT'
  | 'REFERENDUM'
  | 'COMBAT'
  | 'COMBAT_EFFECT'
  | 'TRACE';

export type Region =
  | 'LIBRARY'
  | 'ASH_HEAP'
  | 'HAND'
  | 'CRYPT'
  | 'UNCONTROLLED'
  | 'READY'
  | 'TORPOR'
  | 'INCAPACITATED'
  | 'IN_PLAY'
  | 'CONTESTED'
  | 'AS_IS_PLAYED'
  | 'REMOVED'
  | 'REMOVED_FROM_GAME'
  | 'GAME';

export interface ClientValue {
  value: string;
  explanations?: string[] | null;
}

export interface ClientLocalizedText {
  key?: string | null;
  params?: Record<string, string | number | boolean | ClientLocalizedText> | null;
  parts?: ClientLocalizedText[] | null;
  separator?: string | null;
  fallback?: string | null;
}

export interface ClientChooseAction {
  actionId: string;
  subjectId?: string | null;
  providerId?: string | null;
  label?: string | null;
  description?: string | null;
  disciplines?: string[] | null;
  effectLevel?: string | null;
  descriptionI18n?: ClientLocalizedText | null;
}

export interface ClientGame {
  id: string;
  activePlayerId?: string | null;
  impulsePlayerId?: string | null;
  attributes: Record<string, string>;
}

export interface ClientPlayer {
  id: string;
  attributes: Record<string, string>;
  evaluatedAttributes?: Record<string, ClientValue> | null;
  cryptCount: number;
  libraryCount: number;
  handCount: number;
  possibleGameActions?: ClientChooseAction[] | null;
}

export interface ClientEntity {
  id: string;
  type: EntityType;
  region: Region;
  controllerId?: string | null;
  cardId?: string | null;
  attributes?: Record<string, string> | null;
  evaluatedAttributes?: Record<string, ClientValue> | null;
  usableGameActions?: ClientChooseAction[] | null;
}

export type OptionDomain = 'CLAN' | 'DISCIPLINE' | 'SECT' | 'CARD_TYPE' | 'CUSTOM';

export interface OptionItem {
  value: string;
  label: string;
}

export interface NumberRangeSpec {
  kind: 'NUMBER_RANGE';
  min: number;
  max: number;
  step: number;
  unit?: string | null;
  splitTotal?: number | null;
  leftLabel?: string | null;
  rightLabel?: string | null;
}

export interface EntityChoiceSpec {
  kind: 'ENTITY_CHOICE';
  entityTypes: EntityType[];
  regions?: Region[] | null;
  candidateIds: string[];
  minSelections: number;
  maxSelections: number;
  targetActionLabel?: string | null;
  targetActionLabelI18n?: ClientLocalizedText | null;
}

export interface AllocationSpec {
  kind: 'ALLOCATION';
  targetEntityTypes: EntityType[];
  candidateIds: string[];
  minTotal: number;
  maxTotal: number;
  minTargets: number;
  maxTargets?: number | null;
  minPerTarget: number;
  maxPerTarget?: number | null;
  perTargetMax?: Record<string, number> | null;
  unit?: string | null;
}

export interface OptionChoiceSpec {
  kind: 'OPTION_CHOICE';
  domain: OptionDomain;
  options: OptionItem[];
  minSelections: number;
  maxSelections: number;
  preselected?: string[] | null;
}

export type ArgumentPromptSpec =
  | NumberRangeSpec
  | EntityChoiceSpec
  | AllocationSpec
  | OptionChoiceSpec;

export type ArgumentValue =
  | { kind: 'NUMBER'; value: number }
  | { kind: 'ENTITIES'; entityIds: string[] }
  | { kind: 'ALLOCATION'; allocations: Record<string, number> }
  | { kind: 'OPTIONS'; values: string[] };

export interface ClientArgumentPrompt {
  gameActionId: string;
  gameActionDefinitionId: string;
  actionName?: string | null;
  actionDescription?: string | null;
  disciplines?: string[] | null;
  sourceCardId?: string | null;
  argumentName: string;
  argumentDescription?: string | null;
  remainingArgumentNames: string[];
  spec?: ArgumentPromptSpec | null;
  actionDescriptionI18n?: ClientLocalizedText | null;
  cancellable?: boolean | null;
}

export interface ClientActionPrompt {
  actionId: string;
  state: string;
  canPassImpulse: boolean;
  canDeclineBlocks: boolean;
  canCeaseBlock: boolean;
  canDeclareBlocked: boolean;
  eligibleBlockerIds: string[];
}

export interface ClientReferendumPrompt {
  referendumId: string;
  state: string;
  canPassImpulse: boolean;
  canBurnEdge: boolean;
  availablePlayerVotes: number;
  availableMinionVotes: Array<{
    sourceId: string;
    availableVotes: number;
  }>;
  availableBallotMinionIds: string[];
}

export interface ClientStrikeOption {
  kind: string;
  strikeDefinitionId?: string | null;
  weaponCardId?: string | null;
  sourceCardId?: string | null;
  firstStrike: boolean;
  allowedRanges: string[];
  damage?: number | null;
}

export interface ClientManeuverOption {
  sourceId: string;
  grantId: string;
  targetRange: 'CLOSE' | 'LONG' | string;
  mandatory: boolean;
  usage: string;
}

export interface ClientPreventionOption {
  sourceId: string;
  grantId: string;
  maxAmount: number;
  targetPacketIds: number[];
  allowedTypes: string[];
  allowedSources: string[];
  usage: string;
}

export interface ClientPressOption {
  sourceId: string;
  grantId: string;
  direction: 'CONTINUE' | 'END' | 'EITHER' | string;
  mandatory: boolean;
  usage: string;
}

export interface ClientDeclaredStrike {
  kind: string;
  weaponCardId?: string | null;
  sourceCardId?: string | null;
  strikeDefinitionId?: string | null;
  firstStrike: boolean;
  continueActionAfterCombat: boolean;
}

export interface ClientDamagePacket {
  packetId: number;
  targetMinionId: string;
  sourceKind: string;
  sourceEntityId: string;
  sourceCardId?: string | null;
  damageType: string;
  initialAmount: number;
  preventedAmount: number;
  remaining: number;
}

export interface ClientCombatEffect {
  id: string;
  definitionId: string;
  duration: string;
  index: number;
  usesRemaining: number;
  subjectId?: string | null;
  sourceCardId?: string | null;
  cardId?: string | null;
  effectLevel?: string | null;
  disciplines?: string[] | null;
  targetMinionId?: string | null;
  amount?: number | null;
}

export interface ClientCombatLogEntry {
  round: number;
  step: string;
  kind: string;
  actorMinionId?: string | null;
  message: string;
}

export interface ClientCombat {
  id: string;
  parentActionId?: string | null;
  actingMinionId: string;
  defendingMinionId: string;
  actingPlayerId: string;
  defendingPlayerId: string;
  round: number;
  step: string;
  range: string;
  strikePass: number;
  impulsePlayerId?: string | null;
  consecutivePasses: number;
  pressContinues: boolean;
  combatEndedByStrike: boolean;
  continueActionAfterCombat: boolean;
  actingStrength: number;
  defendingStrength: number;
  actingAdditionalStrikes: number;
  defendingAdditionalStrikes: number;
  actingDodged: boolean;
  defendingDodged: boolean;
  lastManeuverMinionId?: string | null;
  lastPressMinionId?: string | null;
  actingDeclaredStrike?: ClientDeclaredStrike | null;
  defendingDeclaredStrike?: ClientDeclaredStrike | null;
  pendingDamagePackets?: ClientDamagePacket[];
  pendingRegionChanges?: Array<Record<string, unknown>>;
  effects?: ClientCombatEffect[];
  combatLog?: ClientCombatLogEntry[];
}

export interface ClientCombatPrompt {
  combatId: string;
  step: string;
  minionId: string;
  canPassImpulse: boolean;
  mandatoryManeuverRequired: boolean;
  mandatoryPressRequired: boolean;
  maneuverOptions: ClientManeuverOption[];
  strikeOptions: ClientStrikeOption[];
  preventionOptions: ClientPreventionOption[];
  pressOptions: ClientPressOption[];
  strikeCommitted?: boolean;
}

export interface ClientSecretChoicePlayerStatus {
  playerId: string;
  playerName: string;
  ready: boolean;
  revealedChoice?: number | null;
  poolDelta?: number | null;
}

export interface ClientSecretChoicePrompt {
  choiceId: string;
  gameActionId?: string | null;
  cardId: string;
  title: string;
  min: number;
  max: number;
  myChoice?: number | null;
  revealed: boolean;
  players: ClientSecretChoicePlayerStatus[];
}

export interface ClientPayCostPrompt {
  gameActionId: string;
  payingPlayerId: string;
  sourceCardId?: string | null;
  sourceCardName?: string | null;
  remainingBlood: number;
  remainingPool: number;
  canPayRemaining: boolean;
}

export interface ClientPrompts {
  argumentPrompt?: ClientArgumentPrompt | null;
  actionPrompt?: ClientActionPrompt | null;
  referendumPrompt?: ClientReferendumPrompt | null;
  combatPrompt?: ClientCombatPrompt | null;
  secretChoice?: ClientSecretChoicePrompt | null;
  payCost?: ClientPayCostPrompt | null;
}

export type GameActionType =
  | 'MASTER'
  | 'ACTION'
  | 'MODIFIER'
  | 'REACTION'
  | 'COMBAT'
  | 'REFERENDUM'
  | 'PAY_COST'
  | 'EVENT'
  | 'USE';

export interface ClientGameAction {
  id: string;
  gameActionId: string;
  actionType: GameActionType;
  state: string;
  controllerId: string;
  subjectId?: string | null;
  providerId?: string | null;
  parentId?: string | null;
  currentArgumentName?: string | null;
  remainingArgumentNames?: string[] | null;
  arguments?: Record<string, string> | null;
  effectLevel?: string | null;
  disciplines?: string[] | null;
}

export interface ClientActionEffect {
  id: string;
  actionEffectDefinitionId: string;
  effectKind: GameActionType;
  cardId?: string | null;
  sourceCardId?: string | null;
  subjectId?: string | null;
  effectPlayerId?: string | null;
  effectLevel?: string | null;
  disciplines?: string[] | null;
  blockAttempt: number;
  index: number;
  limitedBleed: boolean;
  arguments?: Record<string, string> | null;
}

export interface ClientAction {
  id: string;
  actionDefinitionId: string;
  actionKind: string;
  state: string;
  outcome?: string | null;
  actingMinionId: string;
  actingPlayerId: string;
  cardId?: string | null;
  sourceCardId?: string | null;
  effectLevel?: string | null;
  disciplines?: string[] | null;
  directed: boolean;
  targetPlayerId?: string | null;
  targetMinionId?: string | null;
  targetCardId?: string | null;
  blockingMinionId?: string | null;
  currentBlockingPlayerId?: string | null;
  blockAttempt: number;
  blockingOrder: string[];
  declinedBlockPlayerIds: string[];
  attemptedBlockerIds: string[];
  impulsePlayerId?: string | null;
  consecutivePasses: number;
  stealth: number;
  intercept: number;
  bleedAmount: number;
  bleedAmountExplanations?: string[] | null;
  huntAmount: number;
  arguments?: Record<string, string> | null;
  effects: ClientActionEffect[];
}

export interface ClientActionLogEntry {
  id: string;
  parentId?: string | null;
  sequence: number;
  round: number;
  phase: string;
  actionType: GameActionType;
  gameActionId: string;
  label: string;
  cardId?: string | null;
  playerId: string;
  playerName: string;
  minionId?: string | null;
  minionName?: string | null;
  detail?: string | null;
  cancelled: boolean;
}

export interface ClientCastVote {
  kind: 'MINION' | 'PLAYER' | 'EDGE' | string;
  sourceId: string;
  playerId: string;
  side: 'FOR' | 'AGAINST' | string;
  amount: number;
}

export interface ClientCastBallot {
  minionId: string;
  playerId: string;
  side: 'FOR' | 'AGAINST' | string;
}

export interface ClientReferendum {
  id: string;
  referendumDefinitionId: string;
  state: string;
  outcome?: string | null;
  callingPlayerId: string;
  callingMinionId?: string | null;
  actionId?: string | null;
  cardId?: string | null;
  sourceCardId?: string | null;
  targetPlayerId?: string | null;
  targetMinionId?: string | null;
  impulsePlayerId?: string | null;
  consecutivePasses: number;
  castVotesFor: number;
  castVotesAgainst: number;
  priscusVotesFor: number;
  priscusVotesAgainst: number;
  effectiveVotesFor: number;
  effectiveVotesAgainst: number;
  ballotsFor: number;
  ballotsAgainst: number;
  passedBy: number;
  edgeBurned: boolean;
  abstainingMinionIds?: string[];
  arguments?: Record<string, string> | null;
  castVotes?: ClientCastVote[];
  castBallots?: ClientCastBallot[];
  forcedVoteReasons?: Record<string, string> | null;
}

export interface ClientGameUpdate {
  mode: ClientSerializationMode;
  game?: ClientGame | null;
  players?: ClientPlayer[] | null;
  entities?: ClientEntity[] | null;
  removedEntityIds?: string[] | null;
  gameAction?: ClientGameAction | null;
  action?: ClientAction | null;
  referendum?: ClientReferendum | null;
  combat?: ClientCombat | null;
  prompts?: ClientPrompts | null;
  actionLog?: ClientActionLogEntry[] | null;
  gameActionStack?: ClientGameAction[] | null;
  contextUpdated?: boolean | null;
}

export interface GameStateMessage {
  type: 'GAME_STATE';
  gameId: string;
  playerId?: string | null;
  sequence: number;
  state: ClientGameUpdate;
}

export const WsFrameTypes = {
  SUBSCRIBE_GAME: 'SUBSCRIBE_GAME',
  UNSUBSCRIBE_GAME: 'UNSUBSCRIBE_GAME',
  PING: 'PING',
  PONG: 'PONG',
  ERROR: 'ERROR',
} as const;

export interface PongFrame {
  type: typeof WsFrameTypes.PONG;
  timestamp: number;
}

export interface ErrorFrame {
  type: typeof WsFrameTypes.ERROR;
  code: string;
  message: string;
  gameId?: string | null;
}

export type ServerWsFrame = GameStateMessage | PongFrame | ErrorFrame;

export interface ChooseGameActionCommand {
  type: 'CHOOSE_GAME_ACTION';
  gameId: string;
  playerId: string;
  actionId: string;
  subjectId?: string | null;
  providerId?: string | null;
  correlationId?: string;
}

export interface ProvideGameActionArgumentCommand {
  type: 'PROVIDE_GAME_ACTION_ARGUMENT';
  gameId: string;
  playerId: string;
  gameActionId?: string | null;
  argumentName: string;
  value?: string;
  argumentValue?: ArgumentValue;
  correlationId?: string;
}

export interface PassImpulseCommand {
  type: 'PASS_ACTION_IMPULSE' | 'PASS_REFERENDUM_IMPULSE' | 'PASS_COMBAT_IMPULSE';
  gameId: string;
  playerId: string;
  correlationId?: string;
}

export interface ChooseStrikeCommand {
  type: 'CHOOSE_STRIKE';
  gameId: string;
  playerId: string;
  kind: string;
  weaponCardId?: string | null;
  sourceCardId?: string | null;
  strikeDefinitionId?: string | null;
  firstStrike?: boolean;
  continueActionAfterCombat?: boolean;
  correlationId?: string;
}

export interface DeclareManeuverCommand {
  type: 'DECLARE_MANEUVER';
  gameId: string;
  playerId: string;
  sourceId: string;
  grantId: string;
  targetRange: string;
  correlationId?: string;
}

export interface PreventDamageCommand {
  type: 'PREVENT_DAMAGE';
  gameId: string;
  playerId: string;
  sourceId: string;
  grantId: string;
  packetId: number;
  amount: number;
  correlationId?: string;
}

export interface DeclarePressCommand {
  type: 'DECLARE_PRESS';
  gameId: string;
  playerId: string;
  sourceId: string;
  grantId: string;
  direction: 'CONTINUE' | 'END';
  correlationId?: string;
}

export interface CancelGameActionCommand {
  type: 'CANCEL_GAME_ACTION';
  gameId: string;
  playerId: string;
  gameActionId?: string | null;
  correlationId?: string;
}

export interface SendChatMessageCommand {
  type: 'SEND_CHAT_MESSAGE';
  gameId: string;
  playerId: string;
  message: string;
  correlationId?: string;
}

export type OutboundGameplayCommand =
  | ChooseGameActionCommand
  | ProvideGameActionArgumentCommand
  | CancelGameActionCommand
  | SendChatMessageCommand
  | PassImpulseCommand
  | ChooseStrikeCommand
  | DeclareManeuverCommand
  | PreventDamageCommand
  | DeclarePressCommand
  | (Record<string, unknown> & {
      type: string;
      gameId: string;
      playerId?: string;
      correlationId?: string;
    });

export interface SubscribeGameFrame {
  type: typeof WsFrameTypes.SUBSCRIBE_GAME;
  gameId: string;
  asSpectator?: boolean;
  correlationId?: string;
}

export interface UnsubscribeGameFrame {
  type: typeof WsFrameTypes.UNSUBSCRIBE_GAME;
  gameId: string;
  correlationId?: string;
}

export interface PingFrame {
  type: typeof WsFrameTypes.PING;
  timestamp: number;
  correlationId?: string;
}

export type ClientWsFrame =
  | SubscribeGameFrame
  | UnsubscribeGameFrame
  | PingFrame
  | OutboundGameplayCommand;

export interface RawKrcgCardPrint {
  url?: string;
}

export interface KrcgCardI18nEntry {
  name?: string;
  cardText?: string;
  url?: string;
}

/**
 * Raw card shape returned by {@code https://static.krcg.org/data/vtes.json} (KRCG v5 and legacy v4).
 */
export interface RawKrcgCard {
  id: number | string;
  printed_name?: string;
  name?: string;
  _name?: string;
  name_variants?: string[];
  suffix?: string;
  kind?: string;
  url?: string;
  prints?: RawKrcgCardPrint[];
  types?: string[];
  clan?: string;
  clans?: string[];
  clan_requirement?: string | string[];
  capacity?: number;
  text?: string;
  card_text?: string;
  disciplines?: string[];
  discipline_requirement?:
    | string
    | string[]
    | { type?: string; disciplines?: string[] }
    | null;
  group?: string;
  title?: string | null;
  advanced?: boolean;
  cost?: string | number | null;
  implemented?: boolean;
  _i18n?: Record<string, { name?: string; text?: string; card_text?: string; url?: string }>;
}

export interface KrcgCard {
  id: string;
  name: string;
  printedName?: string;
  suffix?: string;
  kind?: string;
  url: string;
  types: string[];
  clans?: string[];
  capacity?: number;
  cardText?: string;
  disciplines?: string[];
  group?: string;
  title?: string;
  advanced?: boolean;
  cost?: string;
  searchAliases?: string[];
  implemented?: boolean;
  i18n?: Record<string, KrcgCardI18nEntry>;
}

export type LobbyStatus = 'OPEN' | 'STARTED';

export type GameMode = 'NORMAL' | 'TWO_PLAYER';

export type DeckValidatorType = 'STANDARD' | 'TEACHING' | 'TWO_PLAYER';

export interface LobbySeatState {
  playerExternalId?: string | null;
  name: string;
  host: boolean;
  deckUrl?: string | null;
  deckName?: string | null;
  deckAuthor?: string | null;
  cryptCount: number;
  libraryCount: number;
  ready: boolean;
}

export interface LobbyState {
  gameId: string;
  gameName?: string | null;
  status: LobbyStatus;
  hostExternalId?: string | null;
  gameMode: GameMode;
  deckValidator: DeckValidatorType;
  maxPlayers: number;
  backendInstanceId: string;
  backendBaseUrl?: string | null;
  leaseEpoch: number;
  seats: LobbySeatState[];
  canStart: boolean;
}

export interface CreateLobbyPayload {
  gameId?: string;
  gameName?: string;
  hostExternalId: string;
  hostName: string;
  hostDeckUrl?: string;
  gameMode?: GameMode;
  deckValidator?: DeckValidatorType;
}

export interface JoinLobbyPayload {
  gameId: string;
  playerExternalId: string;
  name: string;
  deckUrl?: string;
}

export interface SelectLobbyDeckPayload {
  gameId: string;
  playerExternalId: string;
  deckUrl: string;
}

export interface StartLobbyPayload {
  gameId: string;
  hostExternalId: string;
}

export interface PreconstructedDeckSummary {
  id: string;
  setCode: string;
  setName: string;
  name: string;
  vdbUrl: string;
  cryptCount: number;
  libraryCount: number;
}

export interface ApiErrorResponse {
  code: string;
  message: string;
  gameId?: string | null;
}

export interface ScenarioCardPayload {
  cardId: string;
  region: string;
  attributes?: Record<string, string>;
  clientId?: string;
  attachedToClientId?: string;
}

export type PreconCatalogFilter = DeckValidatorType | 'ALL';

export interface ScenarioPlayerPayload {
  playerExternalId: string;
  name: string;
  attributes?: Record<string, string>;
  cards: ScenarioCardPayload[];
  preconstructedDeckId?: string;
  dealStartingCards?: boolean;
}

export interface CreateScenarioPayload {
  gameId?: string;
  phase: string;
  activePlayerIndex: number;
  round: number;
  gameAttributes?: Record<string, string>;
  players: ScenarioPlayerPayload[];
}

export interface CreateGameResponse {
  gameId: string;
  backendInstanceId: string;
  backendBaseUrl: string;
  leaseEpoch: number;
}

export interface ScenarioSeatIdentity {
  name: string;
  playerExternalId: string;
}

export interface AuthProvidersResponse {
  passwordEnabled: boolean;
  guestPlayEnabled: boolean;
  guestDevEnabled: boolean;
  oauthProviders: string[];
}

export interface PlayerProfile {
  playerId: string;
  username?: string | null;
  displayName: string;
  email?: string | null;
  linkedProviders: string[];
  guest?: boolean;
}

export interface RegisterAccountPayload {
  username: string;
  password: string;
  displayName?: string;
  email?: string;
}

export interface LoginAccountPayload {
  username: string;
  password: string;
}

export interface GuestLoginPayload {
  displayName: string;
}

export interface GameParticipant {
  playerId: string;
  playerName: string;
  seatIndex: number;
  ousted: boolean;
}

export interface ActiveGameSummary {
  gameId: string;
  gameName?: string | null;
  status: string;
  round: number;
  phase?: string | null;
  updatedAtEpochMs: number;
  participants: GameParticipant[];
}

export type PresenceStatus = 'LOBBY' | 'IN_GAME';

export interface OnlinePlayer {
  playerId: string;
  displayName: string;
  guest: boolean;
  status: PresenceStatus;
  lastSeenEpochMs: number;
}

export interface LobbyChatMessage {
  id: number;
  senderId: string;
  senderName: string;
  text: string;
  sentAtEpochMs: number;
}

export interface LobbyCommunityState {
  onlinePlayers: OnlinePlayer[];
  messages: LobbyChatMessage[];
}
