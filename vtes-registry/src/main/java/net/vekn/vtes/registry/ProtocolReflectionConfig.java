package net.vekn.vtes.registry;

import io.quarkus.runtime.annotations.RegisterForReflection;
import net.vekn.vtes.protocol.*;

/**
 * Registers shared {@code vtes-protocol} wire records for Jackson reflection in GraalVM native
 * image builds of {@code vtes-registry}.
 */
@RegisterForReflection(targets = {
        BackendInstanceRegistration.class,
        FrontendInstanceRegistration.class,
        PlayerRegistrationRequest.class,
        PlayerRoute.class,
        PlayerRegistrationResponse.class,
        ClaimGameRequest.class,
        GameRoute.class,
        LeaseRenewalRequest.class,
        ErrorResponse.class
})
public final class ProtocolReflectionConfig {
    private ProtocolReflectionConfig() {
    }
}
