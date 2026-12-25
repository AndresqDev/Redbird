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
- Phase 1 complete: command, event, task, configuration, persistence and per-system inventories.
- Phase 3 complete: instance-scoped `Core`, Kits module skeleton and ArchUnit boundary rules.
- Phase 4 complete: Kits migrated end to end. 28 differential scenarios pass on both Paper 1.8.8 and PaperSpigot 1.7.10 (56/56, no trace differences).
- Profiles cut complete: sessions and JSON/Mongo persistence moved to `modules/profiles` behind `Core`; `Userdata` remains frozen as compatibility API.
- Economy cut complete: accounts, `/balance`/`/pay`/`/economy`, the Vault bridge and sign shops now live in `modules/economy` (`EconomyModule` + `SignShopModule`); the legacy `economy` package is gone. 185+ tests green; economy 18/18 and sign shops 22/22 scenarios pass on both servers.
- Schedule cut complete: scheduler, task, commands, JSON persistence and Kits/API adapters moved to `modules/schedule`; public schedule event classes remain in place. 277 unit/architecture tests green; 10 schedule scenarios pass on both servers (20/20), and the legacy control is 20/20.
- Loot cut complete: loot management, commands, inventory listeners and JSON persistence moved to `modules/loot`; `LootData` remains frozen as compatibility API. 318 unit/architecture tests green; 8 loot scenarios pass on both servers (16/16), and the legacy control is 16/16.
- Hologram cut complete: static/leaderboard holograms, rendering task, commands, JSON persistence, NMS packet adapters and leaderboard event bridge moved to `modules/hologram`; legacy public leaderboard enum and NMS reflection helpers remain in place. 401 unit/architecture tests green; 7 hologram scenarios pass on both servers (14/14), and the legacy control is 14/14.
- Staff cut complete: staff mode, vanish, staff commands, inventory preview and restrictions moved to `modules/staff`; the public `StaffModeToggleEvent` remains frozen. 467 unit/architecture tests green; 5 staff scenarios pass on both servers (10/10), and the legacy control is 10/10.
- Deathban cut complete: deathban/lives commands, login confirmation flow, ban-time rules, JSON persistence and legacy adapters moved to `modules/deathban`; the `Deathban` model and `PlayerDeathbanEvent` remain frozen. 524 unit/architecture tests green; 6 deathban scenarios pass on both servers (12/12), and the legacy control is 12/12.
- DTC cut complete: DTC core lifecycle, break rewards, JSON persistence, commands and legacy adapters moved to `modules/dtc`; the `DtcData` model and DTC events remain frozen. 572 unit/architecture tests green; 3 DTC scenarios pass on both servers (6/6), and the legacy control is 6/6.
- KillTheKing cut complete: king lifecycle, drop/food restrictions, kill rewards, commands and legacy adapters moved to `modules/king`; the `KingKilledEvent` remains frozen. 605 unit/architecture tests green; 3 king scenarios pass on both servers (6/6), and the legacy control is 6/6.
- Mountain cut complete: mountain manager, respawn task, commands, JSON persistence and legacy adapters moved to `modules/mountain`; the `MountainData`/`MountainType` models and the shared `Cuboid` remain frozen. 646 unit/architecture tests green; 2 mountain scenarios pass on both servers (4/4), and the legacy control is 4/4.
- Inventory restore cut complete: inventory restore manager, preview listener, command, per-UUID JSON persistence and legacy adapters moved to `modules/restore`; the JSON adapter is now `LegacyRestoreTypeAdapter`. 686 unit/architecture tests green; 4 restore scenarios pass on both servers (8/8), and the legacy control is 8/8.
- KoTH cut complete: koth manager, capzone lifecycle, capped-sign listener, commands, JSON persistence and legacy adapters moved to `modules/koth`; the `KothData`/`RunningKoth`/`Capzone` models and public koth events remain frozen. 751 unit/architecture tests green; 4 koth scenarios pass on both servers (8/8), and the legacy control is 8/8.
- Conquest cut complete: conquest manager, running capzone lifecycle, capped-sign listener, commands, JSON persistence and legacy adapters moved to `modules/conquest`; the `ConquestData`/`RunningConquest`/`ZoneType` models and public conquest events remain frozen. 801 unit/architecture tests green; 4 conquest scenarios pass on both servers (8/8), and the legacy control is 8/8.
- EnderDragon cut complete: dragon manager, death/reward handling, capped listener hooks, commands, NMS factory and legacy adapters moved to `modules/dragon`; the `EnderDragon` interface and NMS entity classes remain frozen. 854 unit/architecture tests green; 4 dragon scenarios pass on both servers (8/8), and the legacy control is 8/8.
- Leaderboard cut complete: leaderboard handler, cache persistence, events, commands, tab fallback and legacy adapters moved to `modules/leaderboard`; the cache/entry/type/event models and `LeaderboardHologramType` remain frozen. 911 unit/architecture tests green; 3 leaderboard scenarios pass on both servers (6/6), the legacy control is 6/6 and the hologram regression is 14/14.
- Stats cut complete: stats handler, command, inventory templates/click cancellation and legacy adapters moved to `modules/stats`. 966 unit/architecture tests green (30 new Stats, 25 new Warps); 2 stats scenarios pass on both servers (4/4), legacy control 4/4 and Redbird 4/4.
- Warps cut complete: warp handler, commands, utilities persistence, tab completion and legacy adapters moved to `modules/warps`. 2 warps scenarios pass on both servers (4/4), legacy control 4/4 and Redbird 4/4; verification complete.
- Notes cut complete: notes handler, command, tab completion and legacy adapters moved to `modules/notes`. 990 unit/architecture tests green (24 new Notes); 2 notes scenarios pass on both servers (4/4), legacy control 4/4 and Redbird 4/4; verification complete.
- Freeze cut complete: freeze handler, commands (`/freeze`/`/ss`, `/freezeall`/`/ssall`), tab completion and legacy adapters moved to `modules/freeze`. 1025 unit/architecture tests green (35 new Freeze); 2 freeze scenarios pass on both servers (4/4), legacy control 4/4 and Redbird 4/4; verification complete.
- StaffChat cut complete: staff chat handler, command, tab completion and legacy adapters moved to `modules/staffchat`. 1049 unit/architecture tests green (24 new StaffChat); 2 staffchat scenarios pass on both servers (4/4), legacy control 4/4 and Redbird 4/4; verification complete.
- ChatControl cut complete: chat control handler, command, tab completion, cooldown/format/server ports and legacy adapters moved to `modules/chatcontrol`. 1081 unit/architecture tests green (32 new ChatControl); 2 chatcontrol scenarios pass on both servers (4/4), legacy control 4/4 and Redbird 4/4; verification complete.
- BlockedCommands cut complete: blocked commands listener and legacy adapters moved to `modules/blockedcommands`. 1095 unit/architecture tests green (14 new BlockedCommands); 2 blockedcommands scenarios pass on both servers (4/4), legacy control 4/4 and Redbird 4/4; verification complete.
- Filter cut complete: filter handler, command, tab completion, formatter port and legacy adapters moved to `modules/filter`. 1119 unit/architecture tests green (24 new Filter); 2 filter scenarios pass on both servers (4/4), legacy control 4/4 and Redbird 4/4; verification complete.
- Messaging cut complete: messaging handler, message/reply/socialspy/toggle commands, tab completion, prefix/server/vanish/formatter ports and legacy adapters moved to `modules/messaging`. 1149 unit/architecture tests green (30 new Messaging); 2 messaging scenarios pass on both servers (4/4), legacy control 4/4 and Redbird 4/4; verification complete.
- Settings cut complete: settings handler, toggle commands, tab completion, config/inventory/server ports and legacy adapters moved to `modules/settings`. 1172 unit/architecture tests green (23 new Settings); 2 settings scenarios pass on both servers (4/4), legacy control 4/4 and Redbird 4/4; verification complete (profiles regression 12/12).
- FoundOre cut complete: found ore handler and legacy adapters moved to `modules/foundore`, preserving Filter -> FoundOre -> Freeze listener order. 1185 unit/architecture tests green (13 new FoundOre); 2 foundore scenarios pass on both servers (4/4), legacy control 4/4 and Redbird 4/4; verification complete.
- Bottle cut complete: bottle handler, `/bottle`/`/fillbottle` commands, tab completion and legacy adapters moved to `modules/bottle` (preserving Bottle -> Filter -> FoundOre -> Freeze order). 1209 unit/architecture tests green (24 new Bottle); 2 bottle scenarios pass on both servers (4/4), legacy control 4/4 and Redbird 4/4; verification complete.
- Inventory cut complete: inventory handler, `/invsee` command, tab completion, fill-bottle/cobble/invsee handling and legacy adapters moved to `modules/inventory` (preserving Freeze -> Inventory order; Bottle filling now delegates through `InventoryApi`). 1233 unit/architecture tests green (24 new Inventory); 2 inventory scenarios pass on both servers (4/4), legacy control 4/4 and Redbird 4/4; verification complete.
- Border cut complete: border handler, teleports/block/bucket/portal/move/creature checks and legacy adapters moved to `modules/border`. 1248 unit/architecture tests green (15 new Border); 2 border scenarios pass on both servers (4/4), legacy control 4/4 and Redbird 4/4; verification complete.
- Logout cut complete: logout handler, `/logout` command, tab completion, timer/server ports and legacy adapters moved to `modules/logout`. 1273 unit/architecture tests green (25 new Logout); 2 logout scenarios pass on both servers (4/4), legacy control 4/4 and Redbird 4/4; verification complete.
- DisabledBlocks cut complete: disabled block placement handler and legacy adapters moved to `modules/disabledblocks`. 1288 unit/architecture tests green (15 new DisabledBlocks); 2 disabledblocks scenarios pass on both servers (4/4), legacy control 4/4 and Redbird 4/4; verification complete.
- Disenchant cut complete: disenchant handler and legacy adapters moved to `modules/disenchant`. 1303 unit/architecture tests green (15 new Disenchant); 2 disenchant scenarios pass on both servers (4/4), legacy control 4/4 and Redbird 4/4; verification complete.
- ExpAmplifier cut complete: experience amplifier handler and legacy settings adapter moved to `modules/expamplifier`. 1316 unit/architecture tests green (13 new ExpAmplifier); 2 expamplifier scenarios pass on both servers (4/4), legacy control 4/4 and Redbird 4/4; verification complete.
- GoldenApple cut complete: golden apple handler, `/goldenapple`/`/gapple` command, tab completion, timer/formatter/server ports and legacy adapters moved to `modules/goldenapple`. 1345 unit/architecture tests green (29 new GoldenApple); 2 goldenapple scenarios pass on both servers (4/4), legacy control 4/4 and Redbird 4/4; verification complete.
- NetherPortalTrap cut complete: nether portal trap handler, scheduler/messages ports and legacy adapters moved to `modules/netherportaltrap`. 1359 unit/architecture tests green (14 new NetherPortalTrap); 2 netherportaltrap scenarios pass on both servers (4/4), legacy control 4/4 and Redbird 4/4; verification complete.
- Recipes cut complete: custom chain armor and glistering melon recipe handlers, recipe/updater ports and legacy adapters moved to `modules/recipes`. 1373 unit/architecture tests green (14 new Recipes); 2 recipes scenarios pass on both servers (4/4), legacy control 4/4 and Redbird 4/4; verification complete.
- CobwebRemover cut complete: cobweb remover handler, scheduler/clock/settings ports and legacy adapters moved to `modules/cobwebremover`. 1394 unit/architecture tests green (21 new CobwebRemover); 2 cobwebremover scenarios pass on both servers (4/4), legacy control 4/4 and Redbird 4/4; verification complete.
- Purge cut complete: purge handler, `/purge` command, tab completion, timer/formatter/parser/broadcast/server ports and legacy adapters moved to `modules/purge`. 1418 unit/architecture tests green (24 new Purge); 2 purge scenarios pass on both servers (4/4), legacy control 4/4 and Redbird 4/4; verification complete.
- Reclaim cut complete: reclaim handler, `/reclaim` command, tab completion, rank/dispatcher/chat-prefix/broadcast/server ports and legacy adapters moved to `modules/reclaim`. 1437 unit/architecture tests green (19 new Reclaim); 2 reclaim scenarios pass on both servers (4/4), legacy control 4/4 and Redbird 4/4; verification complete.
- AutoSmelt cut complete: auto smelt handler, random/items/drops/statistics/experience/sotw ports and legacy adapters moved to `modules/autosmelt`. 1457 unit/architecture tests green (20 new AutoSmelt); 2 autosmelt scenarios pass on both servers (4/4), legacy control 4/4 and Redbird 4/4; verification complete.
- Salvage cut complete: salvage handler, `/salvage` command, tab completion, items/recipes/drops/random/messages/server ports and legacy adapters moved to `modules/salvage`. 1479 unit/architecture tests green (22 new Salvage); 2 salvage scenarios pass on both servers (4/4), legacy control 4/4 and Redbird 4/4; verification complete.
- Mapkit cut complete: mapkit handler, `/mapkit` command, tab completion, settings/storage/codec/inventory-factory/messages/server ports and legacy adapters moved to `modules/mapkit`. 1512 unit/architecture tests green (33 new Mapkit); 2 mapkit scenarios pass on both servers (4/4), legacy control 4/4 and Redbird 4/4; verification complete.
- DeathSign cut complete: death sign handler, settings/items/clock/date-formatter ports and legacy adapters moved to `modules/deathsign`. 1532 unit/architecture tests green (20 new DeathSign); 2 deathsign scenarios pass on both servers (4/4), legacy control 4/4 and Redbird 4/4; verification complete.
- SignElevator cut complete: sign elevator handler, settings/messages/claims/combat ports and legacy adapters moved to `modules/signelevator`. 1554 unit/architecture tests green (22 new SignElevator); 2 signelevator scenarios pass on both servers (4/4), legacy control 4/4 and Redbird 4/4; verification complete.
- RankRevive cut complete: rank revive handler, `/rankrevive` command, tab completion, ranks/messages/timers/deathbans/broadcasts/server ports and legacy adapters moved to `modules/rankrevive`. 1581 unit/architecture tests green (27 new RankRevive); 2 rankrevive scenarios pass on both servers (4/4), legacy control 4/4 and Redbird 4/4; verification complete.
- HeadDrop cut complete: head drop handler, settings/items/drops/messages ports and legacy adapters moved to `modules/headdrop`. 1598 unit/architecture tests green (17 new HeadDrop); 2 headdrop scenarios pass on both servers (4/4), legacy control 4/4 and Redbird 4/4; verification complete.
- Stattrak cut complete: stattrak handler, settings/clock/date-formatter ports and legacy adapters moved to `modules/stattrak`. 1617 unit/architecture tests green (19 new Stattrak); 2 stattrak scenarios pass on both servers (4/4), legacy control 4/4 and Redbird 4/4; verification complete.
- Crowbar cut complete: crowbar handler, `/crowbar` command, settings/items/claims/messages/server ports and legacy adapters moved to `modules/crowbar`. 1652 unit/architecture tests green (35 new Crowbar); 2 crowbar scenarios pass on both servers (4/4), legacy control 4/4 and Redbird 4/4; verification complete.
- Killstreak cut complete: killstreak handler, settings/rewards/profiles/commands/broadcasts/messages ports and legacy adapters moved to `modules/killstreak`. 1671 unit/architecture tests green (19 new Killstreak); 2 killstreak scenarios pass on both servers (4/4), legacy control 4/4 and Redbird 4/4; verification complete.
- CombatTag cut complete: combat tag handler, settings/timers/attackers/clock/messages ports and legacy adapters moved to `modules/combattag`. 1686 unit/architecture tests green (15 new CombatTag); 2 combattag scenarios pass on both servers (4/4), legacy control 4/4 and Redbird 4/4; verification complete.
- SpawnTeleport cut complete: spawn teleport handler, `/spawn` command, settings/profiles/timers/messages ports and legacy adapters moved to `modules/spawnteleport`. 1711 unit/architecture tests green (25 new SpawnTeleport); 4 spawnteleport scenarios pass on both servers (8/8), legacy control 8/8 and Redbird 8/8; verification complete.
- EndPortal cut complete: end portal handler, `/endportal` command, selection/messages ports and legacy adapters moved to `modules/endportal`. 1729 unit/architecture tests green (18 new EndPortal); 2 endportal scenarios pass on both servers (4/4), legacy control 4/4 and Redbird 4/4; verification complete.
- Reboot cut complete: reboot handler, `/reboot` command, messages/time/scheduler/broadcasts/server ports and legacy adapters moved to `modules/reboot`. 1753 unit/architecture tests green (24 new Reboot); 2 reboot scenarios pass on both servers (4/4), legacy control 4/4 and Redbird 4/4; verification complete.
- PotionLimiter cut complete: potion limiter handler, limits/messages/potions/scheduler ports and legacy adapters moved to `modules/potionlimiter`. 1772 unit/architecture tests green (19 new PotionLimiter); 2 potionlimiter scenarios pass on both servers (4/4), legacy control 4/4 and Redbird 4/4; verification complete.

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
- `docs/decisions/0004-kits-vertical-slice.md` to `0060-potionlimiter-vertical-slice.md`: vertical slice decisions (Kits, Profiles, Economy/SignShop, Schedule, Loot, Hologram, Staff, Deathban, DTC, KillTheKing, Mountain, Inventory Restore, KoTH, Conquest, EnderDragon, Leaderboard, Stats, Warps, Notes, Freeze, StaffChat, ChatControl, BlockedCommands, Filter, Messaging, Settings, FoundOre, Bottle, Inventory, Border, Logout, DisabledBlocks, Disenchant, ExpAmplifier, GoldenApple, NetherPortalTrap, Recipes, CobwebRemover, Purge, Reclaim, AutoSmelt, Salvage, Mapkit, DeathSign, SignElevator, RankRevive, HeadDrop, Stattrak, Crowbar, Killstreak, CombatTag, SpawnTeleport, EndPortal, Reboot and PotionLimiter) with real-server evidence.
- `docs/inventory/`: commands, configuration keys, persistence formats, events and tasks.
- `docs/systems/`: system sheets for kits, factions, claims, profiles, timers, economy and games.
- `docs/testing/`: real-server harness, differential scenario suites (Kits, Profiles, Economy, SignShops, Schedule, Loot, Hologram, Staff, Deathban, DTC, KillTheKing, Mountain, Inventory Restore, KoTH, Conquest, EnderDragon, Leaderboard, Stats, Warps, Notes, Freeze, StaffChat, ChatControl, BlockedCommands, Filter, Messaging, Settings, FoundOre, Bottle, Inventory, Border, Logout, DisabledBlocks, Disenchant, ExpAmplifier, GoldenApple, NetherPortalTrap, Recipes, CobwebRemover, Purge, Reclaim, AutoSmelt, Salvage, Mapkit, DeathSign, SignElevator, RankRevive, HeadDrop, Stattrak, Crowbar, Killstreak, CombatTag, SpawnTeleport, EndPortal, Reboot, PotionLimiter) and Oracle VPS workflow.

## Refactor rules

- Structure changes; behavior does not.
- User-facing messages, commands, permissions, events, threads and stored data stay compatible.
- New identifiers are written in English.
- Source code and tests contain no comments; names and tests carry the intent.
- One module owns each piece of state.
- The bootstrap is the only place that knows every module.
- Documentation lives in `docs/`.
