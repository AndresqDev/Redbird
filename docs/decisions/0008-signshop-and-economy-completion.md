# ADR 0008: SignShop y cierre del módulo Economy

- Estado: aceptada, verificada en servidor real 1.7.10 y 1.8.8
- Fecha: 2026-12-24

## Contexto

Tras migrar cuentas y comandos, `economy/SignShopManager.java` era el único resto del paquete legado `economy`. Gestiona tiendas en carteles mediante `SignChangeEvent`, `PlayerInteractEvent` y `BlockBreakEvent`, con caché por ubicación, tareas asíncronas de refresco y dependencias de `ItemUtils`, `ItemBuilder`, `CrowbarHandler`, configuración de plantillas y mensajes.

## Decisión

- `SignShopModule` vive en `modules/economy` como módulo separado con nombre `sign-shop`, para conservar el orden de registro de listeners y de apagado del manager legado.
- Puertos propios: `SignShopSettings` (listas de líneas en vivo), `SignShopMessages` (mensajes en vivo), `SignShopItems` (parseo/nombre/cantidad/eliminación de ítems y Crowbar), `SignShopScheduler`/`Cancellable` (tarea asíncrona a 40 ticks) y `ListenerRegistrar`.
- `SignShopService` replica la lógica legada: snapshot de índices de líneas al arrancar, lecturas en vivo para línea 0 y formato, caché por `Location` consultada antes de leer líneas, material Crowbar, truncado de nombre a `id:data` si supera 15, parseo de cantidad/precio con `replaceAll("[^0-9]","")`, `Math.abs` e `Integer.parseInt`, `Result.DENY`, cancelación/reemplazo de tarea por jugador+Sign, compra y venta con sus validaciones y truncamientos.
- `SignShopListener` conserva las tres anotaciones `ignoreCancelled = true` y prioridades por defecto.
- `Lazarus` sustituye el campo legado por la marca `SignShopModule` en la misma posición (entre `selectionManager` y `staffModeManager`). El apagado usa paradas nombradas: `core.stop("kits")` en la posición legada de Kits, `core.stop("sign-shop")` en la de SignShop y `core.stop()` al final de `disableManagers` para el resto.
- Se elimina `economy/SignShopManager.java`; el paquete legado `economy` desaparece.
- El arnés `RedbirdHarness` incorpora `give`, `sign`, `interact`, `break` y `signlines` para simular tiendas de cartel sobre eventos Bukkit reales en servidores 1.7.10 y 1.8.8.

## Rarezas preservadas

- La caché no se invalida al editar las líneas de un cartel; sólo al romper un cartel (`SIGN_POST`/`WALL_SIGN`).
- La creación acepta `[buy]`/`[sell]` sin distinguir mayúsculas; la interacción exige la línea 0 exacta de la configuración vigente.
- El precio de venta usa `Math.min(cantidad disponible, cantidad del cartel)`, división `float`, cast a `int`; cantidad 0 produce `NaN` casteado a 0 y no elimina ítems.
- La compra comprueba primero slot libre y después saldo, cobra antes de añadir el ítem, ignora sobrantes de `addItem`, actualiza inventario y no hace rollback.
- La venta sólo comprueba `contains(tipo)` y puede pagar 0 por datos distintos; `addBalance` no aplica tope.
- Las tareas de refresco no se cancelan al detener el módulo, igual que el manager legado.

## Verificación

- `mvn test` en la VPS: **223/223** pruebas verdes (38 nuevas de SignShop/adaptadores/módulo). Se usó Mockito para dobles de interfaces Spigot y eventos reales con `spy` donde `getBlock()`/`getPlayer()` son `final`.
- JAR de Redbird probado: `sha256 11af12f61472fcea0bec369651f4cde70d1a1f343e923c4dc8b8d79c24a5d0be`.
- Suite `signshops` (11 escenarios):
  - Dorados del legado en la VPS: 22/22 GOLDEN (Paper 135,7 s; Spigot 113,9 s; total 249,7 s).
  - Control del legado contra dorados: 22/22 PASS (Spigot 114,8 s; total 249,5 s).
  - Redbird contra dorados: 22/22 PASS (Paper 110,8 s; Spigot 113,3 s; total 224,1 s).
- Regresiones con el JAR de Redbird:
  - Economy: 18/18 PASS en 244,1 s (Spigot 113,2 s).
  - Profiles: 12/12 PASS en 198,3 s (Spigot 114,2 s).
  - Kits: 56/56 PASS en 460,5 s (Spigot 249,0 s).

## Límites conocidos

- No hay cliente gráfico: los escenarios verifican estado (saldos, inventarios, líneas de cartel) y eventos; los paquetes `sendSignChange` no se capturan como chat, por lo que los mensajes de compra/venta se cubren en pruebas unitarias.
- El refresco asíncrono de 40 ticks no se compara visualmente.
