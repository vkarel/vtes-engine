package net.vekn.vtes.client;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Aggregated viewer-scoped interactive prompts describing which non-{@code ChooseGameAction}
 * control messages are currently legal for the viewing Methuselah.
 *
 * @param argumentPrompt   pending {@code ProvideGameActionArgument} prompt, or {@code null}
 * @param actionPrompt     active minion action control prompt, or {@code null}
 * @param referendumPrompt active referendum control prompt, or {@code null}
 * @param combatPrompt     active combat control prompt, or {@code null}
 * @param secretChoice     active or recently revealed concurrent secret-choice modal, or {@code null}
 * @param payCost          active interactive cost-payment prompt, or {@code null}
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ClientPrompts(
        ClientArgumentPrompt argumentPrompt,
        ClientActionPrompt actionPrompt,
        ClientReferendumPrompt referendumPrompt,
        ClientCombatPrompt combatPrompt,
        ClientSecretChoicePrompt secretChoice,
        ClientPayCostPrompt payCost) {

    private static final ClientPrompts EMPTY = new ClientPrompts(null, null, null, null, null, null);

    /**
     * Backwards-compatible constructor without a concurrent secret-choice or pay-cost prompt.
     *
     * @param argumentPrompt   pending {@code ProvideGameActionArgument} prompt, or {@code null}
     * @param actionPrompt     active minion action control prompt, or {@code null}
     * @param referendumPrompt active referendum control prompt, or {@code null}
     * @param combatPrompt     active combat control prompt, or {@code null}
     */
    public ClientPrompts(
            ClientArgumentPrompt argumentPrompt,
            ClientActionPrompt actionPrompt,
            ClientReferendumPrompt referendumPrompt,
            ClientCombatPrompt combatPrompt) {
        this(argumentPrompt, actionPrompt, referendumPrompt, combatPrompt, null, null);
    }

    /**
     * Backwards-compatible constructor without a pay-cost prompt.
     *
     * @param argumentPrompt   pending {@code ProvideGameActionArgument} prompt, or {@code null}
     * @param actionPrompt     active minion action control prompt, or {@code null}
     * @param referendumPrompt active referendum control prompt, or {@code null}
     * @param combatPrompt     active combat control prompt, or {@code null}
     * @param secretChoice     active or recently revealed concurrent secret-choice modal, or {@code null}
     */
    public ClientPrompts(
            ClientArgumentPrompt argumentPrompt,
            ClientActionPrompt actionPrompt,
            ClientReferendumPrompt referendumPrompt,
            ClientCombatPrompt combatPrompt,
            ClientSecretChoicePrompt secretChoice) {
        this(argumentPrompt, actionPrompt, referendumPrompt, combatPrompt, secretChoice, null);
    }

    /**
     * Returns the shared empty {@link ClientPrompts} instance with all prompt slots set to {@code null}.
     *
     * @return shared empty prompts instance
     */
    public static ClientPrompts empty() {
        return EMPTY;
    }

    /**
     * Returns {@code true} if no interactive prompts are active in this container.
     *
     * @return {@code true} when all prompt fields are {@code null}
     */
    @JsonIgnore
    public boolean isEmpty() {
        return argumentPrompt == null
                && actionPrompt == null
                && referendumPrompt == null
                && combatPrompt == null
                && secretChoice == null
                && payCost == null;
    }
}
