# ADR 0009: corte de Schedule

- Estado: aceptada, verificada en servidor real
- Fecha: 2026-12-24

## Contexto

El planificador de eventos combinaba manager, tarea asíncrona, comandos, persistencia JSON y acceso estático a Koth/Conquest/DTC/EnderDragon, tab y `Lazarus`. Sus eventos públicos (`ScheduleCreateEvent`, `ScheduleDeleteEvent`, `ScheduleClearEvent`) y el payload `ScheduleData` forman parte de la superficie externa.

## Decisión

- `modules/schedule` contiene API, dominio puro de calendario/texto, almacenamiento JSON, servicio, tarea, comandos y módulo.
- `ScheduleApi` expone `removeScheduleByName(String)` para Koth y `getNextEventSchedule()` con `ScheduledEvent`. `KothManager.deleteKoth` y `NextKothModule` consumen la API nueva.
- Los eventos públicos y `ScheduleData` permanecen en `games/schedule`; `LegacyScheduleEvents` construye copias `ScheduleData` y dispara los eventos desde `compat`.
- Puertos: `ScheduleSettings` (zona horaria, formato de fecha, cantidad de listado y DTC breaks en vivo), `ScheduleMessages` (Language en vivo), `ScheduleEvents`, `ScheduledEventStarter`, `ScheduleScheduler`, `ScheduleLog`.
- `JsonScheduleRepository` conserva `games/schedule.json` con Gson equivalente (incluido `LocalDateTime` reflexivo), lectura/escritura tipo `FileUtils` y formato de campos `id,name,timeString,time`.
- `ScheduleModule` se arranca con `Core` en la marca del antiguo `scheduleManager` (después de Loot) y se detiene con `core.stop("schedule")` en la posición legada de `disableGameManagers`. El `core.stop()` final se movió al final del flujo de apagado para respetar el orden de todos los módulos.
- Se eliminan `ScheduleManager`, `ScheduleTask`, `NextEventSchedule` y los comandos legados; se conservan `ScheduleData` y los tres eventos públicos.

## Rarezas preservadas

- `createSchedule` no guarda de inmediato; los offsets avanzan fechas pasadas con `plusDays(7)` y reordenan la lista en memoria.
- `removeScheduleByName` compara nombres con `equals` sensible a mayúsculas mientras la búsqueda de KOTH es `equalsIgnoreCase`; los IDs se renumeran al borrar.
- `next` usa IDs posicionales y `list`/`delete` usan el ID del schedule.
- La tarea corre asíncrona cada 20 ticks, sólo actúa con `second == 0`, comprueba sólo día de semana/hora/minuto, puede perder o duplicar disparos en el mismo segundo y hace `sync` al iniciar eventos.
- El arranque de evento actualiza la siguiente programación antes de despachar, salta comprobaciones de “ya activo” y registra el mensaje exacto de máximo de KOTH.
- `clearSchedule` guarda, cancela la tarea, dispara el evento y difunde a `lazarus.staff`.

## Verificación

- `mvn test` en la VPS: **277/277** pruebas verdes (54 nuevas de Schedule).
- JAR de Redbird probado: `sha256 8d9c3a32eef7dfc9822100dbdd07f61d31542f4b3cc89edaeb7300451088d295`.
- Suite `schedule` (10 escenarios):
  - Dorados del legado en la VPS: 20/20 GOLDEN (Paper 150,4 s; Spigot 105,6 s; total 256,0 s).
  - Control del legado contra dorados: 20/20 PASS (Spigot 106,5 s; total 232,6 s).
  - Redbird contra dorados: 20/20 PASS (Paper 100,4 s; Spigot 105,9 s; total 206,2 s).
- Regresiones con el JAR de Redbird:
  - Economy: 18/18 PASS en 243,0 s.
  - Profiles: 12/12 PASS en 199,4 s.
  - Kits: 56/56 PASS en 459,9 s.
  - SignShops: 21/22 en la primera pasada; el único fallo fue `rcon did not become ready` de Paper 1.8.8 (carrera de arranque, no diferencia de traza). El escenario `signshop-create-invalid` pasó aislado en 8,7 s y se amplió el reintento de arranque RCON de 3 a 6 intentos. La repetición completa limpia posterior dio 22/22 PASS en 250,6 s, confirmando que era una carrera de arranque.

## Límites conocidos

- El disparo real de la tarea en el segundo 0 y la limpieza de schedules al eliminar un KOTH no se cubren en escenarios de servidor; quedan cubiertos por pruebas unitarias con reloj fijo y puertos falsos.
- `list` y `next` normalizan hora actual y duración restante; el resto de formato, IDs, nombres y prefijos se compara literalmente.
- `schedule.json` sigue dependiendo de la serialización reflexiva de `LocalDateTime` en Java 8, igual que el legado.
