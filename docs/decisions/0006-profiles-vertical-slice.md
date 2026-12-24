# ADR 0006: corte vertical de Profiles

- Estado: aceptada, verificada en servidor real 1.7.10 y 1.8.8
- Fecha: 2026-12-24

## Contexto

`UserdataManager` y `MongoUserdataManager` mezclaban sesiones, carga/guardado asíncrono, listeners de login/salida, persistencia JSON/Mongo y reset masivo. `Userdata` es usado directamente por 41 archivos legados, por lo que cambiar su paquete o su API en este corte obligaría a migrar casi todo el plugin.

## Decisión

- `modules/profiles` es dueño de las sesiones en memoria y de la persistencia JSON/Mongo. Se eliminan `UserdataManager` y `MongoUserdataManager`.
- `Userdata`, `Settings` y los eventos de usuario permanecen en `me.qiooip.lazarus.userdata` como API congelada. Los módulos sólo pueden importar `Userdata` y `Settings`; los eventos se publican mediante `ProfileEvents` implementado en `compat`.
- `ProfilesApi` expone los mismos métodos que usaban los consumidores legados (`getUserdata`, `saveUserdata`, `deleteAllUserdata`); `Lazarus.getUserdataManager()` devuelve `ProfilesApi` para que las llamadas encadenadas existentes sigan compilando.
- Puertos inyectados: `ProfileStore`, `ProfileFactory`, `ProfileEvents`, `ProfileMessages`, `ProfileLog`, `ProfileJsonCodec` y `Supplier<Collection<? extends Player>>` para online. Los adaptadores viven en `compat/lazarus`.
- `JsonProfileStore` replica la lectura/escritura de `FileUtils` y distingue `MISSING`, `UNREADABLE` y `READ`. El codec JSON usa el Gson del plugin mediante `LegacyProfileJsonCodec`.
- `MongoProfileStore` y `MongoProfileMapper` conservan colección, orden de campos, `_id` UUID, upsert con `replaceOne`, `drop()`, defaults de listas/mapa y fallos por primitivos ausentes.
- `SettingsCodec` replica la serialización de 8 bits de `StringUtils`.
- `ProfilesModule` se inicia en `setupDatastore`, en la posición legada de `UserdataManager`, usando el `Core` por etapas. Se detiene con `core.stop("profiles")` en el punto legado de `userdataManager.disable()`. Kits continúa arrancándose y deteniéndose en sus posiciones originales.

## Rarezas preservadas

- Eventos disparados por el constructor de `Userdata` al crear perfiles nuevos y al recrear jugadores online tras `deleteAllUserdata`.
- `PlayerUsernameChangeEvent` sólo en carga de login de un perfil existente con nombre distinto; no se guarda de inmediato.
- `MISSING` crea perfil nuevo; `UNREADABLE` (archivo vacío o ilegible) no agrega entrada y el prelogin rechaza con `USERDATA_FAILED_TO_LOAD`; JSON `null` conserva el NPE legado.
- `getUserdata(OfflinePlayer)` carga y cachea sin disparar evento de nombre; devuelve `null` si no existe.
- `saveUserdata(uuid, remove)` escribe y luego quita de la caché; `saveUserdata(Userdata)` no toca la caché.
- Purga de `kitDelays` al salir con `delay != -1 && delay < now`; guardado asíncrono con `remove=true` y la misma carrera de rejoin.
- `disable()` guarda todo con `remove=false` de forma síncrona y limpia el mapa.
- `deleteAllUserdata()` borra el directorio JSON de forma no recursiva o hace `drop()` en Mongo, limpia la caché, recrea online con `new Userdata` y registra el conteo.
- Listeners: prelogin `LOWEST`, salida `MONITOR`.

## Verificación

- `mvn test` en la VPS: **148/148** pruebas verdes, incluidas 45 nuevas de Profiles y 9 reglas ArchUnit.
- JAR de Redbird probado: `sha256 d5e29f8b8bd3d4e0941d1d1dc9d88fa475b780a742caea0877475aa3542e0de3`, construido en la VPS desde el corte de producción.
- Suite `profiles` (6 escenarios):
  - Dorados del legado en la VPS: 12/12 GOLDEN (Paper 83,4 s; Spigot 88,2 s).
  - Control del legado contra dorados: 12/12 PASS (Paper 109,6 s; Spigot 88,7 s; total 198,3 s). El primer escenario de Paper incluyó un reintento por la carrera RCON de Paper 1.8.8.
  - Redbird contra dorados: 12/12 PASS (Paper 84,6 s; Spigot 88,5 s; total 173,2 s).
- Regresión completa de Kits con Profiles migrado: 56/56 PASS (Paper 28/28 en 211,7 s; Spigot 28/28 en 224,2 s; total 435,9 s).
- Sin procesos de escenarios ni servidores de prueba abiertos al terminar.

## Límites conocidos

- `/settings` y `/stats` abren inventarios GUI que el bot no inspecciona; quedan fuera de la suite y se cubren por comandos toggle/lectura.
- Mongo se verificó con pruebas unitarias del mapeador y del store (sin instancia Mongo real en la VPS).
- Las carreras de rejoin/guardado y de colecciones mutables de `Userdata` se preservan; corregirlas es un cambio de comportamiento separado.
- La migración de consumidores a una API de perfiles más rica y el traslado de `Userdata` fuera de `me.qiooip.lazarus.userdata` quedan para cortes posteriores.
