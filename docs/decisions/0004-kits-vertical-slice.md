# ADR 0004: corte vertical de Kits

- Estado: aceptada, verificada en servidor real 1.7.10 y 1.8.8
- Fecha: 2026-12-24

## Contexto

Kits es el primer sistema migrado completo. Cruza comandos, subcomandos, listeners, tareas diferidas, configuración con recarga, mensajes, persistencia YAML con ítems serializados en Base64, estado de jugadores en `userdata` y consultas a otros sistemas.

## Decisión

- `modules/kits` contiene el módulo, su API, dominio puro, capa Bukkit y almacenamiento.
- `KitsModule` implementa `Module` y se inicia/detiene mediante una instancia de `Core` propiedad de `Lazarus`.
- El bootstrap sustituye la construcción por reflexión de `KitsManager` por una marca explícita en la misma posición de campos, preservando el orden de registro de listeners y el orden de fallo de arranque.
- `KitsModule` se detiene en el mismo punto donde se llamaba a `KitsManager.disable()`.
- Los adaptadores temporales viven en `compat/lazarus` y conectan mensajes, configuración, demoras de jugador, territorio y modo staff con los managers legados. Los módulos no dependen de `compat`.
- La API de otros módulos se limita a `PlayerKitDelays`, `TerritoryQuery`, `StaffModeQuery` y `KitsApi`.
- `KillTheKingManager` usa `KitsApi.applyKit(player, "King")`, que conserva la aplicación directa sin permisos, demora, zona segura ni mensajes.
- Se elimina el paquete legado `me.qiooip.lazarus.kits` una vez que deja de estar referenciado. No queda ningún adaptador que devuelva `null` ni una segunda copia de la lógica de Kits.
- El registro de comandos usa `BukkitCommandRegistrar` con prefijo `lazarus`, filtro de comandos deshabilitados y el mismo comportamiento de ejecución, permisos y autocompletado que el ejecutor legado.
- La persistencia conserva `kits.yml`, sus cuatro claves por kit, el formato Base64 de `BukkitObjectOutputStream`, la carga única del YAML y el guardado inmediato solo en `remove` y el guardado completo en `stop`.

## Rarezas preservadas

Todas las rarezas enumeradas en `docs/systems/kits.md` se mantienen, incluidas:

- comprobación de duplicado en `create` sobre el argumento de tipo;
- creación, edición y cambio de demora solo en memoria hasta el guardado completo;
- `remove` guarda solo sobre la configuración cargada al arrancar y no invalida cachés ni demoras;
- `editingKits` no se limpia al cerrar el editor;
- guardado crudo para `KITMAP`/`SPECIAL` y filtrado de aire para `NORMAL`;
- formatos de cartel con snapshot al arrancar y prefijos de subcomandos con snapshot;
- permisos, mayúsculas, orden de comprobaciones y textos exactos;
- `parseSeconds` con sus casos límite.

## Verificación

- `mvn test`: 98 pruebas verdes, incluidas las de dominio, repositorio, comandos, módulo y arquitectura.
- Reglas ArchUnit: `core` no depende de módulos/plataforma/Bukkit; dominios de módulos sin Bukkit; módulos sin `compat` ni paquetes legados; plataforma sin módulos, `compat` ni legados; paquetes nuevos sin campos estáticos mutables ni Lombok.
- El JAR shades solo Gson y MongoDB; no incluye Bukkit, NMS, stubs, el paquete legado `kits` ni `compat` de más allá de las clases propias del plugin.
- Golden master del legado: 56 trazas (28 por servidor) generadas con `Lazarus-1.4.6-baseline.jar` (`bd6e48c9...`) y dos pasadas consecutivas de comparación en verde (`56/56 PASS`) sobre el legado.
- Comparación diferencial en la VPS Oracle con el JAR de Redbird construido desde la fuente de este corte (`sha256 8a596dabc6cb70c5a3e06089b48a2da4c89ba76b231140d6664835ccb0bf55a2`):
  - Paper 1.8.8: 28/28 PASS, 287,4 s.
  - PaperSpigot 1.7.10: 28/28 PASS, 224,7 s.
  - Total: 56/56 PASS, 512,0 s, sin diferencias de traza.
- La pasada final usó puertos libres únicos por escenario, `server-ip=127.0.0.1` y reintento acotado ante la carrera de arranque RCON de Paper 1.8.8. El escenario `kit-persistence-userdata-restart` tardó 39,4 s por un reintento de arranque; el resto se mantuvo entre 5,9 y 14,4 s.
- Detalle del arnés, normalizador y matriz de escenarios en `docs/testing/scenario-runner.md`; ejecución pesada en `docs/testing/oracle-vps.md`.
- Límite conocido de este corte: los escenarios cubren comandos, permisos, cooldowns, listas, kitmap, primer ingreso, persistencia, tab completion e inventarios por RCON; la edición GUI, carteles y eventos de bloque/entidad quedan pendientes de escenarios específicos.
