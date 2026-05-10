package org.gnustella.lab.core;

import io.papermc.paper.plugin.configuration.PluginMeta;
import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;
import org.gnustella.lab.core.api.LabPluginDescriptor;
import org.gnustella.lab.core.api.LabRegistry;
import org.gnustella.lab.core.api.LabRegistryReadyEvent;
import org.gnustella.lab.core.internal.CoreHealthCheck;
import org.gnustella.lab.core.internal.GnustellaCommand;
import org.gnustella.lab.core.internal.LabRegistryImpl;
import org.gnustella.lab.core.internal.LabSettings;

public final class GnustellaCorePlugin extends JavaPlugin {
    private LabRegistryImpl registry;
    private LabSettings settings;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        reloadLabSettings();

        PluginMeta meta = getPluginMeta();
        LabPluginDescriptor descriptor = new LabPluginDescriptor(
                "gnustella-core",
                meta.getName(),
                meta.getVersion(),
                meta.getDescription()
        );
        registry = new LabRegistryImpl(descriptor);
        registry.registerHealthCheck(descriptor.id(), new CoreHealthCheck(registry, this::settings));

        Bukkit.getServicesManager().register(LabRegistry.class, registry, this, ServicePriority.Normal);

        if (!registerCommand()) {
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }

        Bukkit.getPluginManager().callEvent(new LabRegistryReadyEvent(registry));
        getLogger().info(settings.displayName() + " core enabled.");
    }

    @Override
    public void onDisable() {
        if (registry != null) {
            Bukkit.getServicesManager().unregister(LabRegistry.class, registry);
        }
        getLogger().info("GnustellaCore disabled.");
    }

    public LabSettings settings() {
        return settings;
    }

    public LabRegistry registry() {
        return registry;
    }

    public void reloadLabSettings() {
        reloadConfig();
        settings = LabSettings.from(getConfig());
    }

    private boolean registerCommand() {
        PluginCommand command = getCommand("gnustella");
        if (command == null) {
            getLogger().severe("Command 'gnustella' is missing from plugin.yml.");
            return false;
        }

        GnustellaCommand executor = new GnustellaCommand(this, registry);
        command.setExecutor(executor);
        command.setTabCompleter(executor);
        return true;
    }
}
