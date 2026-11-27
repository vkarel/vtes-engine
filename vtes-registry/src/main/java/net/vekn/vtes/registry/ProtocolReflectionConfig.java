package net.vekn.vtes.registry;

import io.quarkus.runtime.annotations.RegisterForReflection;
import net.vekn.vtes.protocol.BackendInstanceRegistration;
import net.vekn.vtes.protocol.ClaimGameRequest;
import net.vekn.vtes.protocol.ErrorResponse;
import net.vekn.vtes.protocol.FrontendInstanceRegistration;
import net.vekn.vtes.protocol.GameRoute;
import net.vekn.vtes.protocol.LeaseRenewalRequest;
import net.vekn.vtes.protocol.PlayerRegistrationRequest;
import net.vekn.vtes.protocol.PlayerRegistrationResponse;
import net.vekn.vtes.protocol.PlayerRoute;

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
