# ADR 0007: corte de Economy (cuentas, comandos y puente Vault)

- Estado: aceptada, verificado en servidor real 1.7.10 y 1.8.8
- Fecha: 2026-12-24

## Contexto

`EconomyManager`, los comandos `/balance`, `/pay`, `/economy` y `Economy_Lazarus` estaban acoplados a `Lazarus`, `Config`, `Language` y al manager legado de `userdata`. Con Profiles ya migrado, la economía puede pasar a un módulo que consuma `ProfilesApi` y mantenga el saldo en `Userdata.balance`.

## Decisión

- `modules/economy` es dueño de las reglas de cuentas y comandos de economía:
  - `EconomyApi` y `TransactionResult` en `api`.
  - `EconomyService` con la misma aritmética `int`, orden de validaciones, ausencia de clamp en `add/remove/set`, `changeBalance` para disparar eventos y lectura en vivo de `EconomySettings.maxBalance()`.
  - `BalanceCommand`, `PayCommand` y `EconomyCommand` como `CommandHandler`; checks síncronos de consola/permisos y lógica asíncrona mediante el scheduler inyectado.
  - `EconomyModule` registra los tres comandos con `BukkitCommandRegistrar` y el mismo filtro de comandos deshabilitados.
- Adaptadores en `compat/lazarus`: mensajes en vivo desde `Language` y `Config.MAX_BALANCE` en vivo.
- `Lazarus.economyManager` pasa a `EconomyApi`; las llamadas encadenadas existentes (`SignShopManager`, `DepositCommand`, `WithdrawCommand`, `ClaimManager`) compilan sin cambios. El módulo se arranca con el `Core` existente en una marca dentro de `setupManagers`, antes de los managers siguientes, y se detiene en el apagado general.
- `Economy_Lazarus` (Vault) actualiza únicamente sus tipos a `TransactionResult` y `ProfilesApi`; conserva su lógica directa sobre `Userdata`/`Config` para no alterar truncamientos, respuestas y rarezas de Vault.
- Se eliminan `economy/EconomyManager.java` y `economy/commands/{BalanceCommand,EconomyCommand,PayCommand}.java`. `SignShopManager` permanece como consumidor legado de `getEconomyManager()` y se migrará en un corte posterior.
- Se quitan las tres clases eliminadas de `CommandManager`.

## Rarezas preservadas

- `getBalance`/`setBalance` lanzan NPE si el perfil no existe.
- `deposit/withdraw/transfer` validan en el mismo orden; `transfer` no impide autotransferencia y comprueba saldo origen antes del máximo destino.
- Comandos async; RCON/consola con `ConsoleCommandSender` vs `RemoteConsoleCommandSender` conserva el comportamiento legado.
- `PayCommand` usa `player == target` por identidad; `all` con saldo 0 termina en cantidad inválida; notificaciones sólo a objetivo online.
- `EconomyCommand` usa `Math.abs`, topes `MAX_BALANCE`/0 según acción y muestra uso ante acción desconocida.
- Vault conserva truncamiento `(int)` y devuelve el `double` original en éxitos, `NOT_IMPLEMENTED` para bancos y `UnsupportedOperationException` en `createPlayerAccount`.

## Verificación

- `mvn test` en la VPS: **185/185** pruebas verdes (37 nuevas de Economy; se añadió Mockito 3.12.4 como dependencia exclusiva de pruebas para dobles de interfaces Spigot 1.8 con firmas sintéticas incompatibles con `java.lang.reflect.Proxy`).
- JAR de Redbird probado: `sha256 de0dbb2adecfec2af2ee9d281c445df433adefb1f21c9e16cfe258acf6f82371`.
- Suite `economy` (9 escenarios):
  - Dorados del legado en la VPS: 18/18 GOLDEN (Paper 106,6 s; Spigot 111,3 s; total 217,9 s).
  - Control del legado: 18/18 PASS (total 243,8 s; Spigot 137,3 s).
  - Redbird contra dorados: 18/18 PASS (Paper 131,5 s; Spigot 137,6 s; total 269,0 s). Los tiempos incluyen reintentos por la carrera RCON de Paper/Spigot.
- Regresiones posteriores con el JAR de Redbird:
  - Profiles: 12/12 PASS en 172,3 s (Spigot 88,6 s en la última mitad).
  - Kits: 56/56 PASS en 514,1 s (Spigot 28/28 en 250,8 s).

## Límites conocidos

- `SignShopManager` sigue en el paquete legado como consumidor de `EconomyApi`; los carteles de tienda quedan para su propio corte.
- No hay plugin Vault real en los servidores de prueba; el puente Vault queda cubierto por compilación y lógica preservada, no por escenario de integración.
- `DISABLED_LAZARUS_COMMANDS` con listas YAML no se cubrió en escenarios porque el helper de overrides sólo reemplaza escalares.
