package net.vekn.vtes.model;

import java.util.List;

import net.vekn.vtes.effects.AttributeEffect;

/**
 * Provider interface for retrieving the list of attribute effects modifying an object.
 */
public interface AttributeEffectProvider {
    /**
     * Returns the list of attribute effects that apply to this provider.
     *
     * @return list of attribute effects
     */
    List<AttributeEffect> attributeEffects();
}
