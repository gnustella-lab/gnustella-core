package org.gnustella.lab.core.api;

public record LabPluginDescriptor(
        String id,
        String name,
        String version,
        String description
) {
    public LabPluginDescriptor {
        id = LabIds.requirePluginId(id);
        name = LabIds.requireText(name, "name");
        version = LabIds.requireText(version, "version");
        description = description == null ? "" : description.trim();
    }
}
