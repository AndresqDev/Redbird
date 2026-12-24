# Redbird

Fork of Lazarus HCF Core under a behavior-preserving architectural refactor.

- Upstream base: `LazarusDevelopment/Lazarus@d82293935ad7c6935b7cb73b8f4f73a00f73c051`
- Frozen legacy tag: `legacy-base`
- Working branch: `refactor/redbird`
- Runtime: Spigot 1.7.10 and 1.8.8, Java 8
- Build: Maven 3.9

## Status

Phase 0: baseline toolchain, frozen legacy oracle and reproducible build.

## Refactor rules

- Structure changes; behavior does not.
- User-facing messages, commands, permissions, events, threads and stored data stay compatible.
- New identifiers are written in English.
- Source code and tests contain no comments; names and tests carry the intent.
- One module owns each piece of state.
- The bootstrap is the only place that knows every module.
- Documentation lives in `docs/`.
