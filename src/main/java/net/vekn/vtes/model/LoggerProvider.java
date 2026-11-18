package net.vekn.vtes.model;

import java.util.logging.Logger;

/**
 * Provider interface for objects that expose a {@link Logger} instance.
 */
public interface LoggerProvider {
    /**
     * Returns the logger associated with this provider.
     *
     * @return the logger instance
     */
    Logger logger();
}
