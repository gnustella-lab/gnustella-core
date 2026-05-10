package org.gnustella.lab.core.internal;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;
import org.bukkit.Bukkit;
import org.gnustella.lab.core.api.LabHealthCheck;
import org.gnustella.lab.core.api.LabHealthReport;
import org.gnustella.lab.core.api.LabRegistry;

public final class CoreHealthCheck implements LabHealthCheck {
    private final LabRegistry registry;
    private final Supplier<LabSettings> settings;

    public CoreHealthCheck(LabRegistry registry, Supplier<LabSettings> settings) {
        this.registry = registry;
        this.settings = settings;
    }

    @Override
    public String id() {
        return "core-runtime";
    }

    @Override
    public LabHealthReport check() {
        LabSettings currentSettings = settings.get();
        Map<String, String> details = new LinkedHashMap<>();
        details.put("ecosystem.id", currentSettings.ecosystemId());
        details.put("registered.plugins", Integer.toString(registry.plugins().size()));
        details.put("java.version", System.getProperty("java.version", "unknown"));
        if (currentSettings.showPlatformDetails()) {
            details.put("server.name", Bukkit.getName());
            details.put("server.version", Bukkit.getVersion());
        }
        return LabHealthReport.ok("Core runtime is online", details);
    }
}
