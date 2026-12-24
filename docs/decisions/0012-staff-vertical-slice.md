# ADR 0012: corte de Staff

- Estado: aceptada
- Fecha: 2026-12-24

## Contexto

`StaffModeManager` y `VanishManager` concentraban estado en memoria (modo staff, inventario/armadura/gamemode guardados, ítems de staff por `STAFF_MODE_ITEMS`, vanidos, ocultación de staff, bypass de construcción), listeners Bukkit, comandos (`staffmode`, `vanish`, `hidestaff`, `inventoryinspect`, `randomteleport`), integración con `ScoreboardManager`, capzones de Koth/Conquest, `Messages`, `NmsUtils`, `ItemUtils`/`ItemBuilder` y el evento público `StaffModeToggleEvent`.

## Decisión

- `modules/staff` contiene las APIs `StaffModeApi`/`VanishApi`, el dominio `StaffItemType`, los servicios `StaffModeService` y `VanishService`, sus listeners y los comandos de staff; `StaffModule` implementa ambas APIs y conserva el nombre de módulo `staff`.
- `Lazarus.getStaffModeManager()` pasa a devolver `StaffModeApi` y `Lazarus.getVanishManager()` `VanishApi`; `Lazarus.getStaffModule()` expone el módulo. `LegacyStaffModeQuery` sigue compilando para Kits.
- Puertos explícitos: `StaffSettings`, `StaffMessages`, `StaffPlayers`, `StaffBroadcasts`, `StaffCapzones`, `StaffTabRelations`, `StaffTargetStats`, `StaffAttackers`, `StaffEvents`, `StaffScheduler` y `StaffClickableBlocks`.
- `StaffModeService` replica el guardado/restauración de inventario, armadura y gamemode, la carga de ítems de `STAFF_MODE_ITEMS` (con `LegacyStaffSettings` usando `ItemUtils.parseItem`/`ItemBuilder` en compat), la selección de ítem `VANISH_ON`/`VANISH_OFF` según `VanishApi`, el comando y reemplazo de ítems en interacción aire/entidad, la vista previa de inventario (`Inventory preview`), `inventoryInspect`, `randomTeleport`, el toggle de capzones y `updateTabRelations`.
- `VanishService` replica el ocultado/mostrado de jugadores según `lazarus.vanish`, `spigot().setCollidesWithEntities`, los broadcasts de staff, `hideStaff`, `toggleVanishBuild`, la vista silenciosa de cofres, el bloqueo de ítems arrojadizos y todos los listeners de daño/objetivo/bloques/buckets/pickup/drop/inventario.
- Los comandos `staffmode`, `vanish`, `hidestaff`, `inventoryinspect` y `randomteleport` se registran desde el módulo con los mismos nombres, aliases, permisos, reglas `playerOnly`, usos y broadcasts; `ListCommand` permanece en legacy y consume `VanishApi`.
- `LegacyStaffMessages` lee `Language` en vivo; `LegacyStaffSettings` lee `Config` en vivo y construye ítems con el mismo orden de secciones y omisión de materiales inválidos; `LegacyStaffEvents` dispara el evento público `StaffModeToggleEvent` que queda congelado en `staffmode.event`.
- `StaffModule` se arranca en la posición de los antiguos `staffModeManager`/`vanishManager` y se detiene con `core.stop("staff")` en `disableManagers`; el orden relativo de listeners (staff antes que vanish) se conserva.
- Se eliminan `StaffModeManager`, `VanishManager`, `commands/staff/StaffModeCommand`, `VanishCommand`, `HideStaffCommand`, `InventoryInspectCommand` y `RandomTeleportCommand`; se conserva `StaffModeToggleEvent` y se actualiza `commands/ListCommand` a `VanishApi`.

## Rarezas preservadas

- El enable de staff mode guarda el inventario, limpia contenido/armadura y pone `GameMode.CREATIVE`; el disable restaura y dispara `StaffModeToggleEvent` incluso al apagar el plugin; `disable` de `StaffModeService` recorre los jugadores en modo staff y luego limpia los mapas (sin quitar antes las claves).
- El enable de vanish oculta el jugador a los online sin permiso `lazarus.vanish`, desactiva colisiones y, salvo en `onJoin`, emite el broadcast sin el propio jugador; el disable muestra a quienes no podían verlo y reactiva colisiones.
- El toggle de vanish/staff actualiza capzones de Koth y Conquest con `!inStaffMode`/`!vanished`; staff mode además actualiza relaciones de tab.
- `onJoin` dispara primero el handler de staff mode (registrado antes) y luego el de vanish: con ambas opciones activas, un jugador op queda en staff mode con el ítem `VANISH_ON` aunque quede vanido inmediatamente después.
- Las restricciones de bloqueo de vanish con `build` desactivado; el bypass de construcción no exime de bloquear buckets, pickup, drop, daño ni interacción con ítems/cofres.
- Los cofres de jugadores vanidos (sin agacharse) se abren en un inventario `Silent View` cancelando el evento y enviando `VANISH_CHEST_MESSAGE` sin prefijo; los bloques clicables de `NmsUtils` se deniegan con prefijo.
- `previewInventory` rellena 36-44 y 49 con el placeholder rojo, 45-48 con armadura, 50/51 con salud/hambre, 52 con la calavera y lore de playtime/efectos (doble formato de nivel heredado) y 53 con `&cClose Preview`; el clic en ese ítem programa `closeInventory` síncrono.
- Los ítems de staff con comando se ejecutan con `player.chat("/" + comando.replace("<player>", ...))` y se reemplazan por su `REPLACEMENT_ITEM`; los comandos con `fireOnEntityInteract` sólo se disparan al hacer clic derecho sobre jugadores. En el servidor real, el reemplazo escribe la ranura pero no refresca el ítem sostenido en el mismo tick: el segundo uso del par `VANISH_ON`/`VANISH_OFF` vuelve a evaluar el ítem inicial, alterna vanish y deja de nuevo `VANISH_OFF` en la ranura (fijado por `staff-mode-lifecycle`).
- `randomTeleport` exige más de un jugador online y elige al azar hasta obtener uno distinto; `hidestaff` sólo oculta a los jugadores actualmente vanidos sin comprobar que estén online.

## Verificación

- `mvn test` en la VPS: **467/467** pruebas verdes (66 nuevas de Staff; incluye servicios, eventos, comandos, adaptadores legados y arquitectura).
- JAR de Redbird probado: `sha256 5bb08da808f0301553719ce2ad9f01e743c9fe958208314c854c3230869cc94b`.
- Suite `staff` (5 escenarios, 10 dorados): dorados del legado 10/10 GOLDEN, con trazas idénticas entre Paper 1.8.8 y Spigot 1.7.10 (`cross-server-diffs: []`).
- Control legado en la VPS: 10/10 PASS en 225,8 s (Paper 97,1 s, Spigot 128,7 s).
- Redbird en la VPS con el JAR anterior: 10/10 PASS en 275,6 s (Paper 97,2 s, Spigot 178,3 s), sin diferencias frente a los dorados.

## Límites conocidos

- El bot de `minecraft-protocol` no renderiza inventarios ni clics de GUI; la vista previa y el `Silent View` se verifican en servidor con `rbh openinv` para título/tamaño/ítems visibles, y los clics/cierre quedan en pruebas unitarias con eventos reales.
- No se cubren paquetes visuales de invisibilidad/colisiones ni capzones activos de Koth/Conquest en escenarios reales (sí se verifican llamadas de puerto en pruebas unitarias); `StaffModeToggleEvent` y `LunarClientManager` se cubren en pruebas unitarias del adaptador de eventos, sin cliente Lunar real.
- Las interacciones con ítems de staff se ejercitan con el primer par `VANISH_ON`/`VANISH_OFF` y comando `vanish`; `INV_INSPECT`/`FREEZE` sobre entidades quedan cubiertos en pruebas unitarias.
