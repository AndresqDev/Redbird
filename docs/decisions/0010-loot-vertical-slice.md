# ADR 0010: corte de Loot

- Estado: aceptada, verificada en servidor real
- Fecha: 2026-12-24

## Contexto

`LootManager` y sus comandos mezclaban CRUD de recompensas, persistencia `games/loot.json` con `LootTypeAdapter`, listeners de inventario, apertura de GUI y valores por defecto. `LootData` es usado como payload por eventos de Conquest, `KothData`, listeners de DTC/EnderDragon, `LootTypeAdapter` y las clases NMS del dragón.

## Decisión

- `modules/loot` contiene API, módulo, servicio, comandos, listeners y repositorio JSON.
- `LootData` permanece congelado en `games/loot` como modelo/API pública para eventos, NMS y consumidores de juego; `handleRewards` sigue en el modelo legado.
- `LootApi` expone `createLoot`, `removeLoot` y `getLootByName` devolviendo `LootData`; `Lazarus.getLootManager()` pasa a devolver `LootApi` y los consumidores existentes compilan sin cambios.
- Persistencia: `JsonLootRepository` conserva lectura/escritura tipo `FileUtils`; `LegacyLootJsonCodec` delega en el Gson del plugin con `GsonUtils.LOOT_TYPE`, preservando el formato y el enlace con Koth de `LootTypeAdapter`. Se guarda al detener y también de inmediato en `removeLoot`.
- `LootService` replica creación de inventario y loot por defecto, valores por defecto Conquest/DTC/EnderDragon en memoria, ordenación de lista, edición por UUID, click/close de inventario y filtrado de ítems reales; los mensajes/configuración se leen en vivo mediante adaptadores.
- Comandos `/loot` (`clear`, `edit`, `list`, `setamount`, `view`) replican permisos, playerOnly, ejecución async de `list`, prefijos, argumentos crudos en mensajes, `Math.abs`, IDs y textos.
- `LootModule` se arranca en la marca del antiguo `lootManager` (antes de Schedule) y se detiene con `core.stop("loot")` en la posición legada de `disableGameManagers`; `core.stop("schedule")` continúa después.
- Se eliminan `LootManager` y `games/loot/commands/*`; se conserva `LootData` y se ajusta ArchUnit para permitir sólo `games.loot.LootData` y seguir prohibiendo el resto de `games`.

## Rarezas preservadas

- Los loots por defecto se crean en memoria si faltan y no se persisten hasta `stop()`.
- `clear` y `setamount` no guardan de inmediato; `edit` y el cierre de inventario actualizan ítems en memoria.
- `list` ordena por nombre con `Comparator.comparing(LootData::getName)`, muestra `itemcount` como longitud de `items` y usa `LOOT_DEFAULT_REWARD_AMOUNT` cuando `amount == -1`.
- `setamount` aplica `Math.abs` pero muestra el argumento original en el mensaje; `-5` guarda 5 y muestra `-5`.
- `editingLoot` admite duplicados, no se limpia si el nombre de inventario no coincide y sólo se elimina en `onInventoryClose`.
- `onInventoryClick` ignora clics de jugadores en edición y cancela clics en inventarios de loot ajenos; sólo comprueba `instanceof Player` y nombre de inventario.

## Verificación

- `mvn test` en la VPS: **318/318** pruebas verdes (41 nuevas de Loot; Mockito para interfaces Bukkit y Gson real en la prueba del códec).
- JAR de Redbird probado: `sha256 0990f50c9a6023d701cecbbee7f0d3571169f7ea6848a37570608081815e2468`.
- Suite `loot` (8 escenarios):
  - Dorados del legado en la VPS: 16/16 GOLDEN (Paper 123,3 s; Spigot 127,5 s; total 250,8 s). Durante la generación, Spigot expulsó al bot por `disconnect.spam` en `loot-usage-permissions`; se añadió `chatDelayMs` configurable por escenario (350 ms en los escenarios largos) y la regeneración completa pasó.
  - Control del legado contra dorados: 16/16 PASS (Spigot 101,7 s; total 275,0 s).
  - Redbird contra dorados: 16/16 PASS (Paper 97,2 s; Spigot 103,0 s; total 200,2 s).
- Regresiones con el JAR de Loot (`0990f50c...`): SignShops 22/22 PASS en 250,6 s; Economy 18/18 PASS en 267,1 s; Profiles 12/12 PASS en 173,5 s; Kits 56/56 PASS en 510,2 s; Schedule 20/20 PASS en 345,6 s. La pasada limpia de SignShops confirmó la carrera RCON de la pasada anterior y quedó verde con los seis reintentos.

## Límites conocidos

- El bot no inspecciona GUIs ni simula clics/cierre de inventario: `edit` y `view` se cubren como smoke y la lógica de inventario queda en pruebas unitarias.
- La entrega de recompensas a través de eventos de Koth/Conquest/DTC/EnderDragon y `removeLoot` desde la eliminación de KOTH no se ejecutan en la suite; `handleRewards` permanece en el modelo congelado.
- `loot.json` sigue usando el `LootTypeAdapter` legado, incluida la creación de inventarios Bukkit al deserializar.
