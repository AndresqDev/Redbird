# ADR 0005: ciclo de vida por etapas y frontera de Profiles

- Estado: aceptada, implementación en curso
- Fecha: 2026-12-24

## Contexto

`Core` nació con un único `start()` que arrancaba todos los módulos registrados. Kits se inicia en `setupManagers`, pero el próximo corte, Profiles, debe iniciarse antes en `setupDatastore`, en la misma posición en la que el legado creaba `UserdataManager`. Además, el apagado legado guarda primero los perfiles y más tarde Kits, en dos puntos distintos de `onDisable`.

El modelo `Userdata` es usado directamente por 41 archivos legados y mutado por economía, deathban, kits, combate y decenas de comandos. Moverlo de paquete o reemplazar su API en este paso obligaría a migrar casi todo el plugin a la vez.

## Decisiones

1. `Core` permite registrar y arrancar módulos por etapas:
   - `register(Module)` acepta módulos mientras el núcleo no esté detenido y rechaza duplicados.
   - `start()` arranca la cola pendiente y puede repetirse tras registrar más módulos.
   - `stop(String)` detiene y quita un módulo activo concreto.
   - `stop()` detiene los módulos restantes en orden inverso, vacía pendientes y sella el núcleo.
   - Un fallo de arranque detiene todos los activos, vacía pendientes y sella el núcleo antes de relanzar el error.
2. `Lazarus` crea un único `Core` al inicio de `onEnable`. Profiles se registra y arranca dentro de `setupDatastore`; Kits se registra y arranca en su marca de `setupManagers`. En el apagado se llama `core.stop("profiles")` en el punto legado de `userdataManager.disable()` y `core.stop()` en el punto legado de Kits.
3. Profiles pasa a ser dueño de las sesiones de jugador y de la persistencia JSON/Mongo. `UserdataManager` y `MongoUserdataManager` desaparecen.
4. `Userdata`, `Settings` y los eventos de usuario permanecen en `me.qiooip.lazarus.userdata` como API congelada durante este corte. Los módulos pueden importar únicamente `Userdata` y `Settings`; los eventos se publican mediante un puerto implementado en `compat`.
5. La API nueva `ProfilesApi` replica los métodos públicos que usan los consumidores legados (`getUserdata`, `saveUserdata`, `deleteAllUserdata`) para que las llamadas encadenadas a `Lazarus.getUserdataManager()` sigan compilando sin cambios masivos.
6. La construcción de `Userdata` nuevos, la publicación de `PlayerUsernameChangeEvent`, los mensajes de fallo de carga, el log de borrado, Gson y el planificador asíncrono se inyectan como puertos y se implementan en `compat/lazarus`.
7. Los repositorios JSON y Mongo viven en `modules/profiles/storage`; el codec JSON delega en el Gson del plugin mediante un puerto para conservar el formato exacto.

## Consecuencias

- El orden de arranque y apagado de Profiles y Kits coincide con el legado.
- Un fallo de arranque en una etapa posterior también detiene y guarda los módulos de etapas anteriores; es una mejora del camino de error, no del camino normal.
- La migración de consumidores a una API de perfiles más rica y la salida de `Userdata` del paquete legado quedan para cortes posteriores.
- Las pruebas de arquitectura permiten la dependencia de módulos hacia `Userdata`/`Settings`, pero siguen prohibiendo `userdata.event`, `compat` y el resto de paquetes legados.
