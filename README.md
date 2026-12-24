# Redbird

Fork of Lazarus HCF Core under a behavior-preserving architectural refactor.

- Upstream base: `LazarusDevelopment/Lazarus@d82293935ad7c6935b7cb73b8f4f73a00f73c051`
- Frozen legacy tag: `legacy-base`
- Runnable legacy baseline tag: `legacy-runnable`
- Working branch: `refactor/redbird`
- Runtime: Spigot 1.7.10 and 1.8.8, Java 8
- Build: Maven 3.9

## Status

- Phase 0 complete: reproducible legacy build and real-server smoke on 1.7.10 and 1.8.8.
- Phase 1 in progress: command, configuration and persistence inventories complete.
- Phase 3 started: instance-scoped `Core`, pure Kits domain policies and ArchUnit rules.

## Build and tests

```bash
export JAVA_HOME="$HOME/.local/toolchains/jdk8"
export PATH="$JAVA_HOME/bin:$HOME/.local/maven/apache-maven-3.9.9/bin:$PATH"
./scripts/build-baseline.sh
mvn test
```

The reproducible build needs `PEX_JAR` or the local PermissionsEx 1.23.4 path documented in `docs/baseline/environment.md`. Private soft-depend APIs are compile-only stubs under `build-support/stubs` and are never shaded.

## Documentation

- `docs/decisions/0001-refactor-rules.md`: scope, naming, no-comment rule and module rules.
- `docs/decisions/0002-testing-stack.md` and `0003-mockbukkit-spike-result.md`: testing decisions.
- `docs/baseline/`: toolchain, artifacts, compile repairs and verified baseline.
- `docs/inventory/`: commands, configuration keys, persistence formats, events and tasks.
- `docs/systems/`: per-system sheets, starting with `kits.md`.

## Refactor rules

- Structure changes; behavior does not.
- User-facing messages, commands, permissions, events, threads and stored data stay compatible.
- New identifiers are written in English.
- Source code and tests contain no comments; names and tests carry the intent.
- One module owns each piece of state.
- The bootstrap is the only place that knows every module.
- Documentation lives in `docs/`.
