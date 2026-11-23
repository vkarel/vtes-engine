package net.vekn.vtes.client;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;

import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Region;

/**
 * Unified viewer-specific projection for any visible card, minion, or permanent entity.
 *
 * @param id                  entity UUID, must not be null
 * @param type                underlying entity type, must not be null
 * @param region              current region of the entity, must not be null
 * @param controllerId        controlling player UUID (nullable only if unset)
 * @param cardId              static card definition ID (null/omitted for opponent uncontrolled cards)
 * @param attributes          simple attribute map (used for uncontrolled cards; null when no extra attributes apply)
 * @param evaluatedAttributes evaluated attribute map with modifier explanations (used for in-play entities; null otherwise)
 * @param usableGameActions   usable actions anchored on this entity (viewer's controlled minions and uncontrolled cards only; null otherwise)
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ClientEntity(
        UUID id,
        EntityType type,
        Region region,
        UUID controllerId,
        String cardId,
        Map<String, String> attributes,
        Map<String, ClientValue> evaluatedAttributes,
        List<ClientChooseAction> usableGameActions) {

    /**
     * Constructs a {@link ClientEntity}, validating mandatory identity fields and defensively copying collections.
     */
    public ClientEntity {
        Objects.requireNonNull(id, "id is null");
        Objects.requireNonNull(type, "type is null");
        Objects.requireNonNull(region, "region is null");
        attributes = attributes != null
                ? Collections.unmodifiableMap(new LinkedHashMap<>(attributes))
                : null;
        evaluatedAttributes = evaluatedAttributes != null
                ? Collections.unmodifiableMap(new LinkedHashMap<>(evaluatedAttributes))
                : null;
        usableGameActions = usableGameActions != null ? List.copyOf(usableGameActions) : null;
    }
}
