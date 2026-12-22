package net.vekn.vtes.triggers;

import net.vekn.vtes.enums.Region;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.View;

/**
 * Determines which source-card region and contest states allow a {@link TriggerDefinition} to
 * remain registered on a {@link View}.
 */
public enum TriggerRegistrationScope {
    /**
     * Default VTES rule: active only while the source card is in an uncontested in-play region
     * ({@code view.isInPlay() && !view.isContested()}).
     */
    UNCONTESTED_IN_PLAY,

    /**
     * Active while the source card is in play even when contested (e.g., before-contest enter-play
     * triggers or state invariants such as {@code Lena Rowe} / {@code Hagar Stone}).
     */
    IN_PLAY_INCLUDING_CONTESTED,

    /**
     * Active while the source card is in play (including contested) or in {@link Region#UNCONTROLLED}
     * (e.g., cards that track transitioning from uncontrolled into ready such as {@code Parmenides}
     * and {@code Jack Dawson}).
     */
    IN_PLAY_OR_UNCONTROLLED;

    /**
     * Tests whether {@code source} currently satisfies this registration scope.
     *
     * @param source source entity view, may be null
     * @return {@code true} if the trigger should be registered for {@code source}
     */
    public boolean matches(View source) {
        if (source == null) {
            return false;
        }
        return switch (this) {
            case UNCONTESTED_IN_PLAY -> source.isInPlay()
                    && !source.isAnyContested()
                    && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(source.game(), source);
            case IN_PLAY_INCLUDING_CONTESTED -> source.isInPlay() || source.isAnyContested();
            case IN_PLAY_OR_UNCONTROLLED -> source.isInPlay()
                    || source.isAnyContested()
                    || source.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED;
        };
    }
}
