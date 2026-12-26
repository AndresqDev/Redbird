# Ficha de sistema: Kits


> Nota de estado (ADR 0088): esta ficha describe el comportamiento heredado con los nombres de clases del baseline (`legacy-base`) como referencia de compatibilidad. Tras los cortes ADR 0004-0088, la implementación vive en `modules/*` con adaptadores en `compat/lazarus`; las fachadas congeladas (`FactionsManager`, `ClaimManager`, `GlassManager`, `SelectionManager`, `TimerManager`, `ScoreboardManager`) siguen disponibles con `attach(...)` sin constructores auto-adjuntos, `TabManager` fue eliminado y `Lazarus` compone los módulos explícitamente.
## Responsabilidad

Entregar kits predefinidos a jugadores, aplicar sus permisos y demoras, y administrar su definición, edición y acceso mediante comandos, carteles e inventario.

## Entradas

- Comando raíz `/kit` (alias `/kits`), ejecutor propio en `kits/commands/KitCommandExecutor.java`. No aparece en `CommandManager`; se autorregistra como `SubCommandExecutor`.
- Subcomandos: `create`, `delay`, `edit`, `give`, `list`, `remove`.
- Comando de jugador sin subcomando: `/kit <nombre>`.
- Listeners en `KitsManager`: `InventoryClickEvent`, `PlayerJoinEvent`, `SignChangeEvent`, `PlayerInteractEvent` (prioridad `LOW`, `ignoreCancelled`), `BlockBreakEvent`.
- Tarea diferida: entrega del kit de primer ingreso 5 ticks después de `PlayerJoinEvent`.

## Estado en memoria y persistido

- Memoria: lista de `KitData`, overrides de formato de cartel, mapa de jugadores editando (`UUID -> nombre de kit`) y caché de carteles (`Location -> KitData`).
- Persistido: `plugins/Lazarus/kits.yml` con secciones por nombre de kit: `type`, `delay`, `contents`, `armor`. Contenidos y armadura son `ItemStack[]` serializados con `BukkitObjectOutputStream` y Base64.
- Estado del jugador: demoras y kits de un solo uso en `Userdata.kitDelays` (`Map<String, Long>`), persistido dentro de `userdata`. Valor `-1` significa usado para siempre; valor futuro es marca de tiempo en milisegundos.
- Configuración: `config.yml` claves `KITS.FIRST_JOIN_KIT_ENABLED`, `KITS.FIRST_JOIN_KIT`, `KITS.KIT_SIGN_FORMAT`, `KITS.KIT_SIGN_FORMAT_OVERRIDES`; `Config.KITMAP_MODE_ENABLED`.
- Mensajes: constantes `Language.KITS_*` y `KIT_PREFIX`.

## Depende de

- `UserdataManager` para permisos de demora y `kitDelays`.
- `ClaimManager.getFactionAt(player).isSafezone()` para kits `KITMAP`.
- `StaffModeManager.isInStaffMode(player)` para denegar interacción con carteles.
- `Config`, `Language`, `Tasks`, `InventoryUtils`, `ItemBuilder`, `PlayerUtils`, `Color`, `StringUtils`.
- `Lazarus.getInstance().getKitsManager()` desde el ejecutor y subcomandos.
- `ConfigFile("kits.yml")` para persistencia YAML.

## Lo usan

- Comandos `kit` y subcomandos propios.
- No hay otros módulos que consulten Kits; la dependencia es hacia otros sistemas.

## Invariantes

1. El permiso de un kit cargado o creado es `lazarus.kit.` seguido del nombre exacto.
2. Un operador puede usar cualquier kit; un no operador nunca puede usar `SPECIAL`.
3. Para no operadores, `KITMAP` depende solo de `Config.KITMAP_MODE_ENABLED`, no de permisos por kit; `NORMAL` requiere `lazarus.kit.<nombre>` o `lazarus.kit.*`.
4. Una demora `0` y el permiso `lazarus.kits.delay.bypass` anulan cualquier bloqueo.
5. Un valor almacenado `-1` bloquea siempre; un valor futuro bloquea mientras `ahora < valor`; el instante exacto ya no bloquea.
6. Aplicar una demora `d` guarda `ahora + d * 1000`; si `d == -1`, guarda `-1`.
7. `giveKit` aplica la demora antes de modificar el inventario y entrega el kit aunque el inventario esté lleno (los sobrantes caen al suelo o se avisa inventario lleno).
8. `giveKitWithCommand` no comprueba permiso, demora ni zona segura; solo entrega y avisa.
9. Un kit `NORMAL` agrega contenido a la inventario del jugador; `KITMAP` y `SPECIAL` reemplazan contenidos y armadura.
10. El inventario del editor ocupa 54 slots: 0-35 contenido, 36-44 y 49-51 placeholders, 45-48 armadura, 52 cerrar, 53 guardar.
11. Al deshabilitar, `kits.yml` se guarda completo antes de limpiar memoria.
12. La interacción con cartel solo surte efecto si las cuatro líneas coinciden con el formato configurado o su override.

## Errores conocidos y rarezas observadas

No se corrigen durante la refactorización. Cada una debe quedar fijada por una prueba de caracterización antes de migrar.

- `KitCreateCommand` comprueba duplicados con `getKit(args[1])` y no con el nombre `args[0]`; el tipo se lee de `args[1]` en mayúsculas.
- Los kits creados, editados o con nueva demora no se guardan en disco hasta el apagado; `removeKit` sí guarda de inmediato.
- `removeKit` no invalida `kitSignCache`, `editingKits` ni demoras de jugadores.
- Cerrar el editor con el botón o cerrar la ventana no elimina la entrada de `editingKits`; solo guardar o deshabilitar lo hace.
- Un clic fuera del inventario durante la edición no se cancela.
- Al guardar un kit `KITMAP` o `SPECIAL` se toman los ítems crudos del inventario; en `NORMAL` se aplica `InventoryUtils.getRealItems`.
- El cargador ignora silenciosamente kits con `type` inválido; un tipo ausente provoca `NullPointerException` en `KitType.fromName(null)`.
- `KIT_SIGN_FORMAT_OVERRIDES` debe existir en `config.yml`; si falta, `loadKitFormats` lanza `NullPointerException`.
- `KitType.fromName` distingue mayúsculas; los comandos convierten a mayúsculas, la carga de YAML no.

## Riesgo

Medio. No toca economía ni combate directamente, pero modifica inventarios, persiste ítems serializados y comparte estado del jugador con `userdata`. Es representativo para el corte vertical porque cruza comandos, listeners, tareas, configuración, YAML y otros módulos.

## Forma de verificación

- Pruebas unitarias de `KitType`, `KitAccessPolicy` y `KitCooldownPolicy`.
- Pruebas de contrato y trazas doradas del legado para comandos, mensajes, permisos, demoras, inventarios y carteles.
- Ida y vuelta de `kits.yml` preservando Base64 y campos exactos.
- Pruebas en servidor real 1.7.10 y 1.8.8 para comandos de jugador, edición de inventario y entrega de ítems.
- Pruebas de apagado y reinicio para confirmar qué cambios sobreviven.
