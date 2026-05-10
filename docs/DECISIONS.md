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

## Acceptance Criteria

- `mvn clean verify` passes.
- The built JAR includes `plugin.yml` and `config.yml`.
- `/gnustella status` reports at least the core runtime health check.
- The plugin exposes `LabRegistry` through Bukkit `ServicesManager`.
