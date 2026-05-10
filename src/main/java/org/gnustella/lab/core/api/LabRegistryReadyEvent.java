package org.gnustella.lab.core.api;

import java.util.Objects;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public final class LabRegistryReadyEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();

    private final LabRegistry registry;

    public LabRegistryReadyEvent(LabRegistry registry) {
        this.registry = Objects.requireNonNull(registry, "registry");
    }

    public LabRegistry registry() {
        return registry;
    }

    public LabRegistry getRegistry() {
        return registry;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
