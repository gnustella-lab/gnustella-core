package org.gnustella.lab.core.api;

import java.util.Objects;

public record LabHealthSnapshot(
        String pluginId,
        String checkId,
        LabHealthReport report
) {
    public LabHealthSnapshot {
        pluginId = LabIds.requirePluginId(pluginId);
        checkId = LabIds.requireCheckId(checkId);
        report = Objects.requireNonNull(report, "report");
    }
}
