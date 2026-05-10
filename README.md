# GnustellaCore

GnustellaCore is the first plugin in the gnustella-lab ecosystem. It provides a small, auditable foundation for future plugins: ecosystem identity, a shared Bukkit service registry, health checks, and administrator commands.

## Decision

Build the core first. The MVP avoids gameplay mechanics, storage, schedulers, telemetry, and external runtime dependencies. Future plugins can depend on this plugin to discover other lab plugins and publish health information.

## Requirements

- Java 25
- Maven 3.9+
- Paper API `26.1.2`

Compatibility with Folia or Bukkit/Spigot is not claimed yet. The MVP does not schedule tasks, but it is currently built and verified against Paper APIs only.

## Build

```bash
mvn clean verify
```

The plugin JAR is generated at:

```text
target/gnustella-core-0.1.0-SNAPSHOT.jar
```

## Install

1. Stop the Paper server.
2. Copy the JAR into the server `plugins/` directory.
3. Start the server.
4. Edit `plugins/GnustellaCore/config.yml` if needed.
5. Run `/gnustella status`.

## Commands

| Command | Permission | Description |
| --- | --- | --- |
| `/gnustella` | `gnustella.core.command` | Shows available subcommands. |
| `/gnustella about` | `gnustella.core.command` | Shows ecosystem and plugin version. |
| `/gnustella plugins` | `gnustella.core.command` | Lists registered gnustella-lab plugins. |
| `/gnustella status` | `gnustella.core.status` | Shows health-check results. |
| `/gnustella reload` | `gnustella.core.reload` | Reloads `config.yml`. |

## Configuration

```yaml
ecosystem:
  id: gnustella-lab
  display-name: Gnustella Lab

diagnostics:
  show-platform-details: true
```

## Integration API

Other lab plugins can discover the registry through Bukkit services:

```java
RegisteredServiceProvider<LabRegistry> provider =
    Bukkit.getServicesManager().getRegistration(LabRegistry.class);

if (provider != null) {
    LabRegistry registry = provider.getProvider();
    registry.registerPlugin(new LabPluginDescriptor(
        "example-plugin",
        "ExamplePlugin",
        "1.0.0",
        "Example gnustella-lab plugin"
    ));
}
```

Plugins can also listen for `LabRegistryReadyEvent` during startup.

## Marketplace Copy

Modrinth-ready summary and description drafts are maintained in [`docs/MODRINTH.md`](docs/MODRINTH.md). Keep public listing copy aligned with the verified compatibility notes in this README.

## Language Policy

All public-facing project text should be written in English: documentation, plugin metadata, command messages, comments intended for maintainers, release notes, and marketplace copy. See [`docs/ENGLISH.md`](docs/ENGLISH.md) for the current consistency pass.

## Public Message

GnustellaCore is the foundation plugin for gnustella-lab: a small Paper plugin that gives the ecosystem a shared identity, status command, and integration registry for future open source server tools.
