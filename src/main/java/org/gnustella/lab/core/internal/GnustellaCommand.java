package org.gnustella.lab.core.internal;

import java.util.Collection;
import java.util.List;
import java.util.Locale;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.gnustella.lab.core.GnustellaCorePlugin;
import org.gnustella.lab.core.api.LabHealthSnapshot;
import org.gnustella.lab.core.api.LabHealthStatus;
import org.gnustella.lab.core.api.LabPluginDescriptor;
import org.gnustella.lab.core.api.LabRegistry;

public final class GnustellaCommand implements CommandExecutor, TabCompleter {
    private static final String BASE_PERMISSION = "gnustella.core.command";
    private static final String STATUS_PERMISSION = "gnustella.core.status";
    private static final String RELOAD_PERMISSION = "gnustella.core.reload";
    private static final List<String> SUBCOMMANDS = List.of("about", "plugins", "status", "reload");

    private final GnustellaCorePlugin plugin;
    private final LabRegistry registry;

    public GnustellaCommand(GnustellaCorePlugin plugin, LabRegistry registry) {
        this.plugin = plugin;
        this.registry = registry;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission(BASE_PERMISSION)) {
            deny(sender);
            return true;
        }

        String subcommand = args.length == 0 ? "help" : args[0].toLowerCase(Locale.ROOT);
        switch (subcommand) {
            case "about" -> about(sender);
            case "plugins" -> plugins(sender);
            case "status" -> status(sender);
            case "reload" -> reload(sender);
            default -> help(sender, label);
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length != 1 || !sender.hasPermission(BASE_PERMISSION)) {
            return List.of();
        }
        String prefix = args[0].toLowerCase(Locale.ROOT);
        return SUBCOMMANDS.stream()
                .filter(subcommand -> subcommand.startsWith(prefix))
                .filter(subcommand -> canUse(sender, subcommand))
                .toList();
    }

    private void help(CommandSender sender, String label) {
        title(sender, plugin.settings().displayName());
        line(sender, "/" + label + " about", "Version and ecosystem identity.");
        line(sender, "/" + label + " plugins", "Registered lab plugins.");
        if (sender.hasPermission(STATUS_PERMISSION)) {
            line(sender, "/" + label + " status", "Health diagnostics.");
        }
        if (sender.hasPermission(RELOAD_PERMISSION)) {
            line(sender, "/" + label + " reload", "Reload configuration.");
        }
    }

    private void about(CommandSender sender) {
        LabPluginDescriptor core = registry.corePlugin();
        title(sender, core.name());
        line(sender, "Version", core.version());
        line(sender, "Ecosystem", plugin.settings().ecosystemId());
        line(sender, "Description", core.description());
    }

    private void plugins(CommandSender sender) {
        Collection<LabPluginDescriptor> plugins = registry.plugins();
        title(sender, "Registered plugins (" + plugins.size() + ")");
        for (LabPluginDescriptor descriptor : plugins) {
            line(sender, descriptor.id(), descriptor.name() + " " + descriptor.version());
        }
    }

    private void status(CommandSender sender) {
        if (!sender.hasPermission(STATUS_PERMISSION)) {
            deny(sender);
            return;
        }

        Collection<LabHealthSnapshot> snapshots = registry.healthSnapshots();
        title(sender, "Health checks (" + snapshots.size() + ")");
        if (snapshots.isEmpty()) {
            muted(sender, "No health checks registered.");
            return;
        }

        for (LabHealthSnapshot snapshot : snapshots) {
            NamedTextColor color = statusColor(snapshot.report().status());
            sender.sendMessage(Component.text("[", NamedTextColor.DARK_GRAY)
                    .append(Component.text(snapshot.report().status().name(), color))
                    .append(Component.text("] ", NamedTextColor.DARK_GRAY))
                    .append(Component.text(snapshot.pluginId() + "/" + snapshot.checkId(), NamedTextColor.AQUA))
                    .append(Component.text(" - ", NamedTextColor.DARK_GRAY))
                    .append(Component.text(snapshot.report().summary(), NamedTextColor.GRAY)));
            snapshot.report().details().forEach((key, value) -> muted(sender, "  " + key + ": " + value));
        }
    }

    private void reload(CommandSender sender) {
        if (!sender.hasPermission(RELOAD_PERMISSION)) {
            deny(sender);
            return;
        }

        plugin.reloadLabSettings();
        sender.sendMessage(Component.text("GnustellaCore configuration reloaded.", NamedTextColor.GREEN));
    }

    private boolean canUse(CommandSender sender, String subcommand) {
        return switch (subcommand) {
            case "status" -> sender.hasPermission(STATUS_PERMISSION);
            case "reload" -> sender.hasPermission(RELOAD_PERMISSION);
            default -> true;
        };
    }

    private NamedTextColor statusColor(LabHealthStatus status) {
        return switch (status) {
            case OK -> NamedTextColor.GREEN;
            case WARNING -> NamedTextColor.YELLOW;
            case ERROR -> NamedTextColor.RED;
        };
    }

    private void title(CommandSender sender, String text) {
        sender.sendMessage(Component.text(text, NamedTextColor.GOLD));
    }

    private void line(CommandSender sender, String key, String value) {
        sender.sendMessage(Component.text(key, NamedTextColor.AQUA)
                .append(Component.text(": ", NamedTextColor.DARK_GRAY))
                .append(Component.text(value, NamedTextColor.GRAY)));
    }

    private void muted(CommandSender sender, String text) {
        sender.sendMessage(Component.text(text, NamedTextColor.DARK_GRAY));
    }

    private void deny(CommandSender sender) {
        sender.sendMessage(Component.text("You do not have permission to use this command.", NamedTextColor.RED));
    }
}
