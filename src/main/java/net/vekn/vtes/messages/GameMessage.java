package net.vekn.vtes.messages;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = ChooseGameAction.class, name = "CHOOSE_GAME_ACTION"),
        @JsonSubTypes.Type(value = ProvideGameActionArgument.class, name = "PROVIDE_GAME_ACTION_ARGUMENT"),
})
public interface GameMessage {
}
