# Contributing

GnustellaCore is intentionally small. Contributions should keep the core plugin easy to audit and avoid adding runtime dependencies unless they solve a concrete ecosystem problem.

## Local Checks

```bash
mvn clean verify
```

## Guidelines

- Keep public API classes in `org.gnustella.lab.core.api`.
- Keep Bukkit/Paper implementation details outside the API package.
- Do not add telemetry, obfuscation, or remote calls.
- Document every command, permission, and configuration key.
- Add focused tests for validation, registry behavior, and command-independent logic.
- Write public-facing text in English, including command messages, metadata, docs, release notes, and marketplace copy.
- Update `docs/MODRINTH.md` before any public marketplace release.
