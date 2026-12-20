package net.vekn.vtes.client;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Minimal action descriptor providing all per-action fields required alongside
 * {@code game.id} and viewer {@code playerId} to construct a
 * {@link net.vekn.vtes.messages.ChooseGameAction} command, enriched with optional
 * presentation metadata (human-readable label, description, required disciplines, and mode level).
 *
 * @param actionId        game action definition identifier, must not be null
 * @param subjectId       subject entity UUID (nullable)
 * @param providerId      provider entity UUID (nullable)
 * @param label           optional human-readable display label (e.g. {@code "Dust Up [ani]"})
 * @param description     optional human-readable summary of what the action does
 * @param disciplines     optional ordered list of required discipline codes (lowercase = inferior, UPPERCASE = superior)
 * @param effectLevel     optional mode level ({@code "inferior"} or {@code "superior"})
 * @param descriptionI18n optional structured localization descriptor for {@code description}
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ClientChooseAction(
        String actionId,
        UUID subjectId,
        UUID providerId,
        String label,
        String description,
        List<String> disciplines,
        String effectLevel,
        ClientLocalizedText descriptionI18n) {

    /**
     * Backward-compatible constructor omitting presentation metadata.
     *
     * @param actionId   game action definition identifier, must not be null
     * @param subjectId  subject entity UUID (nullable)
     * @param providerId provider entity UUID (nullable)
     */
    public ClientChooseAction(String actionId, UUID subjectId, UUID providerId) {
        this(actionId, subjectId, providerId, null, null, null, null, null);
    }

    /**
     * Backward-compatible constructor omitting {@code descriptionI18n}.
     *
     * @param actionId    game action definition identifier, must not be null
     * @param subjectId   subject entity UUID (nullable)
     * @param providerId  provider entity UUID (nullable)
     * @param label       optional human-readable display label
     * @param description optional human-readable summary of what the action does
     * @param disciplines optional ordered list of required discipline codes
     * @param effectLevel optional mode level ({@code "inferior"} or {@code "superior"})
     */
    public ClientChooseAction(
            String actionId,
            UUID subjectId,
            UUID providerId,
            String label,
            String description,
            List<String> disciplines,
            String effectLevel) {
        this(actionId, subjectId, providerId, label, description, disciplines, effectLevel, null);
    }

    /**
     * Constructs a {@link ClientChooseAction}, validating that {@code actionId} is present
     * and normalizing {@code disciplines}.
     */
    public ClientChooseAction {
        Objects.requireNonNull(actionId, "actionId is null");
        disciplines = disciplines != null && !disciplines.isEmpty() ? List.copyOf(disciplines) : null;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof ClientChooseAction other)) {
            return false;
        }
        return Objects.equals(actionId, other.actionId)
                && Objects.equals(subjectId, other.subjectId)
                && Objects.equals(providerId, other.providerId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(actionId, subjectId, providerId);
    }
}
