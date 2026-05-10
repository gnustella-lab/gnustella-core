package org.gnustella.lab.core.internal;

import org.bukkit.configuration.file.FileConfiguration;
import org.gnustella.lab.core.api.LabIds;

public record LabSettings(
        String ecosystemId,
        String displayName,
        boolean showPlatformDetails
) {
    private static final String DEFAULT_ECOSYSTEM_ID = "gnustella-lab";
    private static final String DEFAULT_DISPLAY_NAME = "Gnustella Lab";

    public static LabSettings from(FileConfiguration config) {
        return fromValues(
                config.getString("ecosystem.id"),
                config.getString("ecosystem.display-name"),
                config.getBoolean("diagnostics.show-platform-details", true)
        );
    }

    public static LabSettings fromValues(String ecosystemId, String displayName, boolean showPlatformDetails) {
        String safeEcosystemId = normalizePluginId(ecosystemId, DEFAULT_ECOSYSTEM_ID);
        String safeDisplayName = displayName == null || displayName.isBlank()
                ? DEFAULT_DISPLAY_NAME
                : displayName.trim();
        return new LabSettings(safeEcosystemId, safeDisplayName, showPlatformDetails);
    }

    private static String normalizePluginId(String value, String fallback) {
        try {
            return LabIds.requirePluginId(value == null ? fallback : value);
        } catch (IllegalArgumentException ignored) {
            return fallback;
        }
    }
}
