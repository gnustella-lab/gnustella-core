package org.gnustella.lab.core.internal;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import org.gnustella.lab.core.api.LabHealthCheck;
import org.gnustella.lab.core.api.LabHealthReport;
import org.gnustella.lab.core.api.LabHealthSnapshot;
import org.gnustella.lab.core.api.LabIds;
import org.gnustella.lab.core.api.LabPluginDescriptor;
import org.gnustella.lab.core.api.LabRegistry;

public final class LabRegistryImpl implements LabRegistry {
    private final LabPluginDescriptor corePlugin;
    private final Map<String, LabPluginDescriptor> plugins = new LinkedHashMap<>();
    private final Map<String, Map<String, LabHealthCheck>> healthChecks = new LinkedHashMap<>();

    public LabRegistryImpl(LabPluginDescriptor corePlugin) {
        this.corePlugin = Objects.requireNonNull(corePlugin, "corePlugin");
        plugins.put(corePlugin.id(), corePlugin);
    }

    @Override
    public LabPluginDescriptor corePlugin() {
        return corePlugin;
    }

    @Override
    public synchronized boolean registerPlugin(LabPluginDescriptor descriptor) {
        Objects.requireNonNull(descriptor, "descriptor");
        if (plugins.containsKey(descriptor.id())) {
            return false;
        }
        plugins.put(descriptor.id(), descriptor);
        return true;
    }

    @Override
    public synchronized boolean unregisterPlugin(String pluginId) {
        String normalized = LabIds.requirePluginId(pluginId);
        if (corePlugin.id().equals(normalized)) {
            return false;
        }
        healthChecks.remove(normalized);
        return plugins.remove(normalized) != null;
    }

    @Override
    public synchronized Optional<LabPluginDescriptor> plugin(String pluginId) {
        return Optional.ofNullable(plugins.get(LabIds.requirePluginId(pluginId)));
    }

    @Override
    public synchronized Collection<LabPluginDescriptor> plugins() {
        return List.copyOf(plugins.values());
    }

    @Override
    public synchronized boolean registerHealthCheck(String pluginId, LabHealthCheck check) {
        String normalized = LabIds.requirePluginId(pluginId);
        Objects.requireNonNull(check, "check");
        if (!plugins.containsKey(normalized)) {
            return false;
        }

        String checkId = LabIds.requireCheckId(check.id());
        Map<String, LabHealthCheck> pluginChecks = healthChecks.computeIfAbsent(
                normalized,
                ignored -> new LinkedHashMap<>()
        );
        if (pluginChecks.containsKey(checkId)) {
            return false;
        }
        pluginChecks.put(checkId, check);
        return true;
    }

    @Override
    public Collection<LabHealthSnapshot> healthSnapshots() {
        List<OwnedHealthCheck> checks = healthChecksSnapshot();
        return checks.stream()
                .map(this::evaluate)
                .sorted(Comparator
                        .comparing(LabHealthSnapshot::pluginId)
                        .thenComparing(LabHealthSnapshot::checkId))
                .toList();
    }

    private synchronized List<OwnedHealthCheck> healthChecksSnapshot() {
        List<OwnedHealthCheck> snapshot = new ArrayList<>();
        for (Map.Entry<String, Map<String, LabHealthCheck>> pluginEntry : healthChecks.entrySet()) {
            for (Map.Entry<String, LabHealthCheck> checkEntry : pluginEntry.getValue().entrySet()) {
                snapshot.add(new OwnedHealthCheck(pluginEntry.getKey(), checkEntry.getKey(), checkEntry.getValue()));
            }
        }
        return snapshot;
    }

    private LabHealthSnapshot evaluate(OwnedHealthCheck ownedCheck) {
        try {
            LabHealthReport report = Objects.requireNonNull(
                    ownedCheck.check().check(),
                    "health check returned null"
            );
            return new LabHealthSnapshot(ownedCheck.pluginId(), ownedCheck.checkId(), report);
        } catch (RuntimeException exception) {
            Map<String, String> details = Map.of(
                    "exception", exception.getClass().getName(),
                    "message", Optional.ofNullable(exception.getMessage()).orElse("")
            );
            return new LabHealthSnapshot(
                    ownedCheck.pluginId(),
                    ownedCheck.checkId(),
                    LabHealthReport.error("Health check failed", details)
            );
        }
    }

    private record OwnedHealthCheck(String pluginId, String checkId, LabHealthCheck check) {
    }
}
