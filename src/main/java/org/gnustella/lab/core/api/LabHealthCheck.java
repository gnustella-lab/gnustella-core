package org.gnustella.lab.core.api;

/**
 * A lightweight health check contributed by a gnustella-lab plugin.
 */
@FunctionalInterface
public interface LabHealthCheck {
    LabHealthReport check();

    default String id() {
        return getClass().getSimpleName();
    }
}
