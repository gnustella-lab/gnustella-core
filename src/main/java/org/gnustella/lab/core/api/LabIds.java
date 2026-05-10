package org.gnustella.lab.core.api;

import java.util.Locale;
import java.util.regex.Pattern;

public final class LabIds {
    private static final Pattern PLUGIN_ID_PATTERN = Pattern.compile("[a-z][a-z0-9_.-]{2,63}");
    private static final Pattern CHECK_ID_PATTERN = Pattern.compile("[A-Za-z][A-Za-z0-9_.-]{1,63}");

    private LabIds() {
    }

    public static String requirePluginId(String value) {
        String normalized = requireText(value, "pluginId").toLowerCase(Locale.ROOT);
        if (!PLUGIN_ID_PATTERN.matcher(normalized).matches()) {
            throw new IllegalArgumentException(
                    "pluginId must match " + PLUGIN_ID_PATTERN.pattern() + ": " + value
            );
        }
        return normalized;
    }

    public static String requireCheckId(String value) {
        String normalized = requireText(value, "checkId");
        if (!CHECK_ID_PATTERN.matcher(normalized).matches()) {
            throw new IllegalArgumentException(
                    "checkId must match " + CHECK_ID_PATTERN.pattern() + ": " + value
            );
        }
        return normalized;
    }

    static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value.trim();
    }
}
