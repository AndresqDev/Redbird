# ADR 0011: corte de Hologram

- Estado: aceptada, verificada en servidor real
- Fecha: 2026-12-24

## Contexto

`HologramManager` mezclaba ARN/CRUD de hologramas, persistencia `holograms/holograms.json`, comandos, listeners de join/quit y del evento de leaderboards, renderizado por paquetes NMS y una tarea asíncrona periódica. La jerarquía `Hologram`/`StaticHologram`/`LeaderboardHologram` se serializaba directamente con el Gson del plugin; `LeaderboardHologramType` y `LeaderboardUpdateEvent` forman parte de la superficie pública usada por los tipos de leaderboard.

## Decisión

- `modules/hologram` contiene API, dominio de tipos de leaderboard, servicio, modelo Bukkit, tarea de render, comandos, listeners y repositorio JSON.
- `HologramApi` expone las operaciones del antiguo manager y `getHolograms()`; `Lazarus.getHologramManager()` pasa a devolver `HologramApi` y `Lazarus.getHologramModule()` expone el módulo.
- Puertos explícitos: `HologramRepository`/`HologramJsonCodec`, `HologramMessages`, `HologramLeaderboards`, `HologramPackets`, `HologramPlayers`, `HologramLocationFormatter`, `HologramScheduler` y `HologramEvents`.
- `LeaderboardHologramType`, `LeaderboardUpdateEvent`, los tipos de leaderboard y las clases de reflexión NMS (`HologramReflection_1_7/1_8`) permanecen en sus paquetes legados; `LegacyHologramLeaderboards` traduce la enumeración y captura sus textos y conjuntos en el momento de inicialización del enum legado, y `LegacyHologramEvents` desacopla el evento público.
- `LegacyHologramJsonCodec` usa el Gson del plugin y `GsonUtils.HOLOGRAMS_TYPE`; el modelo nuevo conserva nombres, orden de campos y modificadores `transient` para producir exactamente el mismo JSON (`id`, `location`, `lines` o `leaderboardType`).
- `HologramService` replica el `enable()` diferido a 20 ticks, la carga/guardado de `holograms.json`, el renderizado asíncrono cada 40 ticks con distancia 48×48 y la rareza del jugador lejano no visto, la edición de líneas, el envío/borrado de paquetes NMS y el refresco asíncrono a viewers.
- Los comandos `/hologram` (`addline`, `create`, `delete`/`remove`, `insertline`, `list`, `removeline`, `teleport`/`tp`, `teleporthere`/`tphere`, `updateline`) viven en `modules/hologram/bukkit/command`, con el mismo orden de comprobaciones, prefijos capturados/en vivo, usos, permisos, `playerOnly`, argumentos crudos, `joinArray`, `Math.abs` y tab completion.
- `HologramModule` se inicia en la posición del antiguo `hologramManager` (antes de los managers de juegos) y se detiene con `core.stop("hologram")` en `disableManagers`; el campo antiguo `hologramCommandExecutor` desaparece.
- Se eliminan `HologramManager`, `Hologram`, `HologramEntry`, `impl/*`, `task/*` y `hologram/command/*`; quedan `hologram/type/LeaderboardHologramType` y `hologram/reflection/*`.

## Rarezas preservadas

- `enable()` se programa con `runTaskLater(..., 20L)` y no captura excepciones: si la carga falla, no se crea la tarea de render ni se registran listeners.
- `GsonUtils.HOLOGRAMS_TYPE` es `List<Hologram>` abstracto sin discriminador: un archivo no vacío falla al deserializar, deja `holograms` en `null` y el siguiente `stop()` no guarda nada; un archivo de 0 bytes y `[]` sí cargan como lista vacía.
- Los hologramas por defecto no se persisten hasta `stop()`; `delete` y el resto de ediciones no guardan.
- El render añade y envía el holograma incluso a un jugador lejano no visto en la primera pasada (el `else if` no comprueba distancia) y en la siguiente pasada lo quita y destruye.
- Las líneas vacías no generan paquetes de spawn/teleport, pero sí participan en el borrado y en el refresco de viewers.
- `insertline` rechaza el índice `entries.size()` (sólo permite `0..size-1`) y desplaza las ubicaciones desde el índice insertado, dejando la línea nueva una posición por debajo de la ubicación original.
- `removeline` recrea todas las entradas con nuevos IDs aleatorios y ubicaciones reiniciadas desde la ubicación del holograma antes de destruir los IDs antiguos y reenviar a los viewers.
- `teleport` de comando interpreta el argumento sin `Math.abs`; `addline`/`insertline`/`updateline`/`removeline` lo interpretan con `Math.abs`; `teleport` sin argumentos muestra el uso de `teleporthere` por un error heredado.
- `list` ordena por ID, usa `StringUtils.getLocationNameWithWorld` y muestra `(World)`/`(Nether)`/`(End)` según los nombres de mundo de `language.yml`.
- `updateLeaderboardHologram` actualiza sólo mensajes desde el final del header, sin añadir ni quitar entradas; el render sólo envía mensajes cuando el flag `update` está activo y luego lo limpia.
- Los cuerpos de header/footer/line format del enum legado quedan capturados en la inicialización del enum; el formato de línea vacía se lee vivo de `Language`.

## Verificación

- `mvn test` en la VPS: **401/401** pruebas verdes (83 nuevas de Hologram; incluye pruebas de modelo, servicio, comandos, almacenamiento, adaptadores legados y arquitectura).
- JAR de Redbird probado: `sha256 21fdd629a127996e773875644a9812f24254e3f29a3e376199a45965316499ec`.
- Suite `hologram` (7 escenarios):
  - Dorados del legado en la VPS: 14/14 GOLDEN. La primera pasada obtuvo 12/14 porque `holo-usage-permissions` agotó el timeout de chat al ser expulsado el bot por `disconnect.spam` con `chatDelayMs: 350`; se subió ese escenario a `chatDelayMs: 800` y se regeneraron sus dos dorados (Paper 34,5 s; Spigot 35,7 s; total 70,2 s). Las trazas de Paper y Spigot son idénticas (`cross-server-diffs: []`).
  - Control del legado contra dorados: 14/14 PASS (Paper 108,2 s; Spigot 114,5 s; total 222,6 s).
  - Redbird contra dorados: 14/14 PASS (Paper 111,7 s; Spigot 112,1 s; total 223,8 s).
- Regresiones previas con el JAR de Loot (`0990f50c...`): SignShops 22/22, Economy 18/18, Profiles 12/12, Kits 56/56 y Schedule 20/20, todas verdes.

## Límites conocidos

- El bot no inspecciona el renderizado visual real de los paquetes NMS ni el resultado gráfico en el cliente; `rbh holo dump` verifica el modelo en memoria (tipo, ID, ubicación, líneas, entradas y tipo de leaderboard) y las pruebas unitarias cubren envío, teleport, destrucción y refresco de paquetes con un puerto falso.
- La carga exitosa de hologramas previamente guardados no existe en el legado por el fallo de deserialización de la clase abstracta; la suite lo fija como bug preservado y las pruebas unitarias cubren la reconstrucción en memoria cuando el repositorio entrega instancias.
- No se cubren clics ni renderizado de entidades, ni el recálculo de leaderboards por eventos de juego completos; la actualización se ejercita mediante el caché real del `LeaderboardHandler` y `rbh holo update`.
