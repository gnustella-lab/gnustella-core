package org.gnustella.lab.core.api;

import java.util.Map;
import java.util.Objects;

public record LabHealthReport(
        LabHealthStatus status,
        String summary,
        Map<String, String> details
) {
    public LabHealthReport {
        status = Objects.requireNonNull(status, "status");
        summary = requireText(summary, "summary");
        details = Map.copyOf(details == null ? Map.of() : details);
    }

    public static LabHealthReport ok(String summary) {
        return new LabHealthReport(LabHealthStatus.OK, summary, Map.of());
    }

    public static LabHealthReport ok(String summary, Map<String, String> details) {
        return new LabHealthReport(LabHealthStatus.OK, summary, details);
    }

    public static LabHealthReport warning(String summary, Map<String, String> details) {
        return new LabHealthReport(LabHealthStatus.WARNING, summary, details);
    }

    public static LabHealthReport error(String summary, Map<String, String> details) {
        return new LabHealthReport(LabHealthStatus.ERROR, summary, details);
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value.trim();
    }
}
