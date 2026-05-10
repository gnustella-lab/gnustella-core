package org.gnustella.lab.core.api;

import java.util.Collection;
import java.util.Optional;

public interface LabRegistry {
    LabPluginDescriptor corePlugin();

    boolean registerPlugin(LabPluginDescriptor descriptor);

    boolean unregisterPlugin(String pluginId);

    Optional<LabPluginDescriptor> plugin(String pluginId);

    Collection<LabPluginDescriptor> plugins();

    boolean registerHealthCheck(String pluginId, LabHealthCheck check);

    Collection<LabHealthSnapshot> healthSnapshots();
}
