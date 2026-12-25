# ADR 0064: corte de MinecartElevator

- Estado: aceptada, verificada en servidor real
- Fecha: 2026-12-25

## Contexto

`MinecartElevatorHandler` (registrado en `HandlerManager`, `Listener`, sin estado ni API externa) escuchaba `VehicleEnterEvent` y `VehicleExitEvent` con `ignoreCancelled=true`. En `onVehicleEnter`, si `Config.MINECART_ELEVATOR_ENABLED`, el vehículo era `Minecart`, el entrante era `Player`, el jugador estaba agachado (`isSneaking()`) y el bloque en la ubicación del vehículo era `FENCE_GATE`, cancelaba el evento, ajustaba la Y al bloque del vehículo y llamaba a `teleport`. En `onVehicleExit`, con las mismas guardas de enabled/tipos/bloque (sin sneaking), programaba `Tasks.sync` con el mismo `teleport`. `teleport` comprobaba primero `MINECART_ELEVATOR_OWN_CLAIM_ONLY` comparando por identidad la `PlayerFaction` del jugador con la facción del claim destino, enviando `PREFIX + MINECART_ELEVATOR_OWN_CLAIM_ONLY` si no coincidían; luego `MINECART_ELEVATOR_DISABLED_IN_COMBAT` con `CombatTagTimer.isActive(player)`, enviando `PREFIX + MINECART_ELEVATOR_DENY_COMBAT`; después sumaba 1 a la Y y recorría alturas hasta `world.getMaxHeight()` buscando el primer bloque sólido con dos bloques de aire encima y teletransportaba al jugador a la posición resultante más 1 conservando la dirección (`setDirection(player.getLocation().getDirection())`); si no encontraba sitio enviaba `PREFIX + MINECART_ELEVATOR_NO_VALID_LOCATION`.

## Decisión

- `modules/minecartelevator` contiene `MinecartElevatorSettings`, `MinecartElevatorClaims` (`isOwnClaim`), `MinecartElevatorTimers` (`isCombatTagged`), `MinecartElevatorMessages`, `MinecartElevatorScheduler` (`runSync`), `MinecartElevatorService` (`Listener`) y `MinecartElevatorModule`.
- El servicio conserva literalmente guardas, orden de comprobaciones de claim/combate, bucle de búsqueda por altura, condiciones de dos bloques de aire sobre sólido, `setDirection`, mensajes y agendado síncrono en la salida; `start`/`stop` registran y desregistran el listener.
- Adaptadores: `LegacyMinecartElevatorSettings` lee los tres booleanos `Config.MINECART_ELEVATOR_*` en vivo; `LegacyMinecartElevatorClaims` compara por identidad `FactionsManager.getInstance().getPlayerFaction(player) == ClaimManager.getInstance().getFactionAt(location)`; `LegacyMinecartElevatorTimers` consulta `TimerManager.getInstance().getCombatTagTimer().isActive(player)`; `LegacyMinecartElevatorMessages` compone prefijo y textos `Language.MINECART_ELEVATOR_*`; `LegacyMinecartElevatorScheduler` envuelve `Tasks.sync`.
- `MinecartElevatorModule` delega `start`/`stop`. En `Lazarus` se declara `minecartElevatorModule` tras `entityLimiterModule` y antes de `handlerManager`, se construye con adaptadores y `BukkitListenerRegistrar`, y `disableManagers` ejecuta `core.stop("minecartelevator")` tras `entitylimiter`. Se elimina `MinecartElevatorHandler` de `HandlerManager` y se borra la clase legada.

## Rarezas preservadas

- La entrada exige simultáneamente `isSneaking()`, `Minecart`, `Player` y bloque `FENCE_GATE`; la salida no exige agacharse. El evento de entrada se cancela antes de comprobar claim/combate/inicio de búsqueda, por lo que un jugador en combate o fuera de su claim recibe el mensaje de denegación con el evento ya cancelado. En salida el evento no es cancelable y el `teleport` se ejecuta en la siguiente tarea síncrona, por lo que la ubicación inmediata tras el evento aún es la antigua.
- La búsqueda empieza en `vehicleBlockY + 1` y comprueba que el bloque actual sea sólido y los dos superiores (`UP` y `UP*2`) sean `AIR`; teletransporta a `location + 1`. Un bloque sólido en `y+1` con aire en `y+2`/`y+3` lleva al jugador a `y+2` respecto al vehículo; si no hay ningún sólido con dos aires encima hasta `maxHeight`, se envía el mensaje de no ubicación. En el servidor real el valor por defecto de `Language.MINECART_ELEVATOR_NO_VALID_LOCATION` es una cadena vacía, por lo que el mensaje capturado es `""` y se conserva tal cual.
- `OWN_CLAIM_ONLY` compara referencias de facción, no nombres ni claims: jugador sin facción y facción wilderness distinta no coinciden; con el flag desactivado no se consulta claim. `DISABLED_IN_COMBAT` depende de `CombatTagTimer`; en el escenario se activa con `rbh damage Player 1` (daño por entidad) y con el flag desactivado el mismo tag permite entrar.
- El arnés nuevo `rbh vehicle <player> <enter|exit> <x> <y> <z>` crea un `Minecart` real en el bloque indicado, activa `setSneaking(true)` temporalmente para `enter`, dispara el evento real (`VehicleEnterEvent`/`VehicleExitEvent`), restaura el sneaking, elimina el carrito y devuelve `cancelled` y `where`. Permite probar la entrada, la salida síncrona y los rechazos sin teletransporte real del cliente.

## Verificación

- `mvn test` en la VPS: **1836/1836** pruebas verdes (16 nuevas de MinecartElevator sobre las 1820 previas).
- JAR de Redbird probado: `sha256 c12c9e96322168cf40c30373007733cc5724699d99eeae1fcead7747470f90b7`.
- Suite `minecartelevator` (2 escenarios): dorados del legado 4/4 GOLDEN en 33,1 s (Paper 16,1 s, Spigot 17,0 s), con trazas idénticas entre servidores (`cross-server-diffs: []`).
- Control legado en la VPS: 4/4 PASS en 33,1 s (Paper 16,3 s, Spigot 16,8 s).
- Redbird en la VPS: 4/4 PASS en 33,3 s (Paper 16,2 s, Spigot 17,1 s), sin diferencias frente a los dorados.

## Límites conocidos

- Los escenarios reales cubren entrada agachado sobre fence gate con bloque sólido encima y teleport a `y+2`, salida con teleport síncrono diferido, denegación por combat tag activo, flag de combate desactivado con jugador etiquetado, ausencia de ubicación válida y evento ignorado sobre bloque que no es fence gate. Las guardas de enabled desactivado, tipos incorrectos, jugador no agachado, `OWN_CLAIM_ONLY`, adaptadores y dirección se cubren en unitarias con dobles; no se monta un jugador real en el carrito (el arnés dispara el evento con entidades reales) ni se recorre todo `maxHeight` en servidor real.
