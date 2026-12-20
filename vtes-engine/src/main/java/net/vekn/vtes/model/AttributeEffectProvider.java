package net.vekn.vtes.model;

import net.vekn.vtes.effects.AttributeEffect;

import java.util.List;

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
