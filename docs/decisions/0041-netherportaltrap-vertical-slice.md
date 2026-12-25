# ADR 0041: corte de NetherPortalTrap

- Estado: aceptada, verificada en servidor real
- Fecha: 2026-12-25

## Contexto

`NetherPortalTrapHandler` (en `handlers/portal`, registrado por `HandlerManager`) tenía un listener `@EventHandler(ignoreCancelled = true)` de prioridad normal sobre `PlayerInteractEvent`. `isInPortal(Player)` exigía que el bloque de `player.getLocation()` y el de `player.getEyeLocation()` fueran `Material.PORTAL`. El listener retornaba si no estaba en portal, si la acción no era `RIGHT_CLICK_BLOCK` o si el bloque cliqueado no era `Material.PORTAL`. Recorría los desplazamientos `x`, `y`, `z` de `-1` a `1` (con `x` externo, `y` medio, `z` interno), y para cada bloque relativo de tipo `PORTAL` marcaba `sendMessage = true` y programaba `Tasks.sync(() -> event.getPlayer().sendBlockChange(newBlock.getLocation(), Material.AIR, (byte) 0))`. Al terminar, si `sendMessage`, enviaba `Language.PREFIX + Language.NETHER_PORTAL_TRAP_FIX` una sola vez. No cancelaba el evento, no modificaba el mundo del servidor (sólo enviaba cambios de bloque al cliente) y no tenía estado, comandos, configuración ni persistencia.

## Decisión

- `modules/netherportaltrap` contiene `NetherPortalTrapScheduler` (`sync(Runnable)`), `NetherPortalTrapMessage` (`NETHER_PORTAL_TRAP_FIX`), `NetherPortalTrapMessages`, `NetherPortalTrapService` (implementa `Listener`) y `NetherPortalTrapModule`.
- `NetherPortalTrapService` conserva la condición de portal en pies y ojos, las guardas de acción/bloque, el orden exacto de los tres bucles, la programación diferida de `sendBlockChange(Location, Material.AIR, (byte) 0)` por bloque de portal, el aviso único tras el bucle y el registro/desregistro único del listener con tolerancia a fallos.
- Adaptadores: `LegacyNetherPortalTrapScheduler` delega en `Tasks.sync(task::run)`; `LegacyNetherPortalTrapMessages` lee en vivo `Language.PREFIX` y `Language.NETHER_PORTAL_TRAP_FIX`.
- `NetherPortalTrapModule` arranca y detiene el servicio; no registra comandos. `Lazarus` declara `netherPortalTrapModule` después de `goldenAppleModule` y antes de `handlerManager`, lo construye en `startNetherPortalTrapModule()` con los adaptadores y `BukkitListenerRegistrar`, y ejecuta `core.stop("netherportaltrap")` tras `goldenapple`. Se elimina `NetherPortalTrapHandler` de `HandlerManager` y se borra la clase legada.
- El arnés añade un sexto argumento opcional `raw` a `rbh setblock <x> <y> <z> <material> raw` que usa `setTypeIdAndData(material.getId(), (byte) 0, false)` (compatible con 1.7 y 1.8) para sembrar bloques `PORTAL` sin actualizaciones de física que los eliminen; sin el argumento, `rbh setblock` conserva su comportamiento previo.

## Rarezas preservadas

- El jugador debe estar dentro de portal tanto en pies como en ojos; si sólo uno de los dos bloques es `PORTAL`, se ignora. La acción debe ser clic derecho sobre bloque y el bloque cliqueado debe ser `PORTAL`.
- El bucle incluye `(0,0,0)`, por lo que un clic válido sobre portal siempre programa al menos un cambio de bloque y envía exactamente un mensaje; los bloques circundantes de portal también se procesan, en orden de bucle, y los que no son portal se omiten. No se cancela el evento ni se cambia el bloque real del servidor: sólo se envían paquetes de cambio de bloque al cliente mediante el programador.
- `ignoreCancelled = true` omite eventos ya cancelados; la prioridad es `NORMAL`. El mensaje se lee en vivo en cada interacción.

## Verificación

- `mvn test` en la VPS: **1359/1359** pruebas verdes (14 nuevas de NetherPortalTrap sobre las 1345 previas).
- JAR de Redbird probado: `sha256 0aab9cfaac9d6328a64cb3b6a06a1ee261b9d09cc998c828c242b4b64f6be5ba`.
- Suite `netherportaltrap` (2 escenarios): dorados del legado 4/4 GOLDEN en 35,9 s (Paper 17,5 s, Spigot 18,4 s), con trazas idénticas entre servidores (`cross-server-diffs: []`).
- Control legado en la VPS: 4/4 PASS en 36,6 s (Paper 17,5 s, Spigot 19,1 s).
- Redbird en la VPS: 4/4 PASS en 36,4 s (Paper 18,0 s, Spigot 18,4 s), sin diferencias frente a los dorados. Los escenarios confirman el mensaje sólo con clic derecho sobre portal dentro de portal (pies y ojos), clic izquierdo y exterior ignorados, y portal sólo en pies o sólo en ojos ignorado.

## Límites conocidos

- Los escenarios reales usan `rbh setblock ... raw` para sembrar `PORTAL` en pies, ojos y lateral, y cubren interacción derecha dentro del portal con mensaje, clic izquierdo ignorado, clic derecho fuera del portal, y portal sólo en pies o sólo en ojos; los cambios de bloque enviados al cliente, su material/dato y orden, la ejecución diferida mediante el programador, las lecturas en vivo y las anotaciones se cubren en unitarias (el runner no inspecciona paquetes `block_change` del bot). No hay comandos, configuración ni persistencia que cubrir. El primer intento con `rbh setblock` normal eliminó los bloques `PORTAL` por física en ambos servidores y el modo `raw` con `setType(Material, boolean)` falló en Spigot 1.7 por `NoSuchMethodError`; se corrigió usando `setTypeIdAndData` y se regeneró el dorado.
