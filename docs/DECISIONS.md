# GnustellaCore Decision Record

## Decision

Build `GnustellaCore` as the first ecosystem plugin.

## MVP Scope

- Paper plugin descriptor and Maven build.
- `/gnustella` command with `about`, `plugins`, `status`, and `reload`.
- Configurable ecosystem identity.
- Shared `LabRegistry` service for future plugins.
- Health-check API and internal core runtime check.
- Initial README, changelog, license, contribution guide, and CI.

## Main Risks

- Paper `26.x` requires Java 25, which narrows server compatibility.
- Folia compatibility is not verified yet.
- The first public API must stay small to avoid locking future plugins into the wrong abstraction.

## Ecosystem Integration Opportunities

- Future plugins can register descriptors and health checks with `LabRegistry`.
- A future admin dashboard can aggregate health snapshots from all lab plugins.
- A future shared permissions module can use this plugin as the ecosystem anchor.

## Modrinth Summary

Core registry and diagnostics for gnustella-lab Paper plugins.

## User-Facing Description Draft

GnustellaCore is the foundation plugin for the gnustella-lab ecosystem. It gives server administrators a small Paper plugin that exposes ecosystem identity, health diagnostics, and a shared registry for future lab plugins.

Use it when you want gnustella-lab plugins to discover each other through a common service instead of each plugin inventing its own bootstrap layer. The MVP is intentionally conservative: no gameplay mechanics, no database, no telemetry, no external runtime dependencies, and no background schedulers.

## English-Language Consistency Notes

- Public documentation, plugin metadata, command output, configuration comments, release notes, and marketplace copy are written in English.
- The preferred brand form is `GnustellaCore` for the plugin and `gnustella-lab` for the ecosystem.
- Compatibility claims should stay narrow: Paper API `26.1.2` is verified by build and local server startup; Folia and Bukkit/Spigot compatibility are not claimed.

## Acceptance Criteria

- `mvn clean verify` passes.
- The built JAR includes `plugin.yml` and `config.yml`.
- `/gnustella status` reports at least the core runtime health check.
- The plugin exposes `LabRegistry` through Bukkit `ServicesManager`.
