# ADR 0076: corte de chat global y prefijos de rango

- Estado: aceptada, verificada en servidor real
- Fecha: 2026-12-26
- Base: `2c5c75b`

## Contexto

`ChatHandler` (en `handlers/chat`, registrado por `HandlerManager`) era un `Handler` con `Listener` y estado estático `instance`. `ChatHandler.setup()` se ejecutaba en `Lazarus.beforeInit()` antes de cargar `Config`/`Language` y elegía una única instancia entre 18 proveedores de rangos en este orden exacto por `PluginManager.isPluginEnabled`: `AquaCore` (`Chat_AquaCore`), `AtomAPI` (`Chat_Atom`), `Chronium` (`Chat_Chronium`), `CoreAPI` (`Chat_Basic`), `Core` (`Chat_Core`), `GroupManager` (`Chat_GroupManager`), `HestiaCore` (`Chat_HestiaCore`), `LuckPerms` (`Chat_LuckPerms`), `mCore` (`Chat_mCore`), `MizuAPI` (`Chat_Mizu`), `NCore` (`Chat_NCore`), `PermissionsEx` (`Chat_PermissionsEx`), `PowerfulPerms` (`Chat_PowerfulPerms`), `Spark` (`Chat_Spark`), `UltraPermissions` (`Chat_UltraPermissions`), `Zoom` (`Chat_Zoom`), `Zoot` (`Chat_Zoot`), `zPermissions` (`Chat_zPermissions`), con `ChatHandler` base como fallback de todos los métodos vacíos. Los 18 proveedores extendían `ChatHandler` y leían APIs externas; algunos constructores (`GroupManager`, `LuckPerms`, `PowerfulPerms`, `zPermissions`) consultaban Bukkit al construirse.

El listener `onAsyncPlayerChat` (`@EventHandler(ignoreCancelled = true, priority =MONITOR)`) retornaba sin efectos si `Config.CHAT_FORMAT_ENABLED` era falso; si no, cancelaba el evento, resolvía la facción con `FactionsManager.getPlayerFaction`, calculaba `displayName` (con `Config.CHAT_FORMAT_USE_PLAYER_DISPLAY_NAME` o `Color.translate(tag + prefix + nameColor + nombre + suffix)`), `chatColor = Color.translate(instance.getChatColor(player))` y `message = hasPermission("lazarus.chat.color") ? Color.translate(mensaje) : mensaje`; enviaba el formato a consola y a cada destinatario, saltando privados/ignorados según `(player != recipient && !player.hasPermission("lazarus.staff") && !userdata.getSettings().isPublicChat()) || userdata.isIgnoring(player)`.

`LffCommand` (`commands/LffCommand.java`, permiso `lazarus.lff`, sólo jugadores, sin alias ni `tabComplete` propio) comprobaba facción (`ALREADY_IN_FACTION`), cooldown `"LFF"` (`COOLDOWN` con `<seconds>` = `getTimeLeft`), insertaba el prefijo crudo en cada línea de `Language.LFF_COMMAND_MESSAGE` (`<player>`, `<rankPrefix>`) mediante `Messages.sendMessage`, y activaba el cooldown con `Config.LFF_COMMAND_COOLDOWN` y `PREFIX + LFF_COMMAND_COOLDOWN_EXPIRED`.

`ScoreboardUpdaterImpl` en la base `2c5c75b` sólo consulta `getStaffChatHandler()`; no referencia `ChatHandler` y no requiere cambios.

## Decisión

- `modules/chat` contiene:
  - API/puertos propios: `ChatApi`, `ChatRanks` (`rankName`, `tag`, `prefix`, `nameColor`, `suffix`, `chatColor`), `ChatSettings`, `ChatMessages`/`ChatMessage`, `ChatColors`, `ChatFactions`/`ChatFaction`, `ChatProfiles`/`ChatProfile`, `ChatServer`, `ChatBroadcasts`, `ChatTimers`/`ChatCooldown`.
  - `ChatService` (implementa `ChatApi` y `Listener`): conserva el listener, formato, ramas de visibilidad/staff/ignore, consola, permiso de color y la lógica del comando LFF con los mismos cortocircuitos y orden de llamadas. `start()`/`stop()` registran/desregistran el listener una sola vez y toleran paradas repetidas y fallos de registro.
  - `LffCommandHandler`: replica las precondiciones de `BaseCommand` (`ConsoleCommandSender` antes del permiso, permiso `lazarus.lff` antes del cast a `Player`, `ClassCastException` para emisores no consola/no jugador con permiso) e ignora argumentos; `tabComplete` devuelve `null` para que `DynamicBukkitCommand` use el comportamiento base de `BukkitCommand`, igual que el `LffCommand` legado.
  - `ChatModule` (`name() = "chat"`): inicia el servicio, registra el comando `lff` sin alias mediante `CommandRegistrar`, delega `ChatApi` y detiene el servicio.
  - `EmptyChatRanks`: fallback de los seis métodos vacíos.
- `integration/Chat_*.java` se migran de herencia de `ChatHandler` a implementación directa de `ChatRanks`, preservando literalmente las consultas y valores por defecto de cada API externa (incluidos `null`/`""` y las excepciones de `LuckPerms`).
- `compat/lazarus`: `LegacyChatSettings`, `LegacyChatMessages`, `LegacyChatColors`, `LegacyChatFactions`, `LegacyChatProfiles`, `LegacyChatServer`, `LegacyChatBroadcasts`, `LegacyChatTimers` y `LegacyChatRanks` traducen a `Config`, `Language`, `Color`, `FactionsManager`, `Lazarus.getUserdataManager()`, `Bukkit`, `Messages`, `TimerManager` y los 18 proveedores. Todos leen los valores legados en vivo y no tienen estado estático mutable.
  - `LegacyChatRanks` expone `defaultProviders()` con el `LinkedHashMap` ordenado de los 18 nombres y proveedores; selecciona el primero habilitado deteniendo las consultas y la construcción de los restantes, o `EmptyChatRanks` si ninguno lo está.
  - `LegacyChatProfiles` envuelve el `Userdata` obtenido por destinatario en un perfil perezoso para conservar el NPE legado y el orden de acceso (`getSettings().isPublicChat()`, `isIgnoring`).
  - `LegacyChatFactions` devuelve `null` o una referencia a `PlayerFaction.getName(CommandSender)`; los adaptadores de prefijo `LegacyMessagingPrefix`, `LegacyReclaimChatPrefix` y `LegacyDynamicChat` reciben `ChatApi` por constructor y devuelven `Color.translate(chat.prefix(player))`.
- En esta rama se mantienen temporalmente `ChatHandler` y `LffCommand` para no romper los archivos compartidos (`Lazarus`, `HandlerManager`, `CommandManager`) ni los tests existentes de otros módulos: `ChatHandler` es un puente que construye un `ChatService` con los adaptadores reales, conserva `instance`/`getInstance()`/`setup()` y los seis métodos de rango, y delega `onAsyncPlayerChat`; `LffCommand` delega en `ChatService.performLffCommand`. Los adaptadores de prefijo conservan un constructor sin argumentos transitorio que lee `ChatHandler.getInstance()` para los tests legados. El cableado definitivo y el borrado se detallan en "Integración requerida".

## Rarezas preservadas

- **Selección de proveedores**: el orden de los 18 nombres y el cortocircuito son los del `if/else if` legado; cada nombre se consulta con `PluginManager.isPluginEnabled` como máximo una vez hasta encontrar el primero verdadero y los proveedores posteriores no se consultan ni se construyen. Si ninguno está habilitado se devuelven `""` en los seis métodos sin tocar proveedores. `LegacyChatRanks` delega los seis métodos (`rankName` existe aunque el formato no lo use). Los constructores que consultan Bukkit (`GroupManager`, `LuckPerms`, `PowerfulPerms`, `zPermissions`) se ejecutan al seleccionarse, como en `ChatHandler.setup()`.
- **Proveedores**: `Chat_AquaCore` usa `PlayerData.getChatColor()` dos veces si no es nulo y cae a `getHighestRank().getChatColor()` si lo es; `Chat_LuckPerms` lanza `IllegalArgumentException` con los mensajes exactos de usuario/contexto ausentes y trunca a `""` prefijo/sufijo nulos; `Chat_mCore` conserva sus ternarios anidados y llamadas repetidas; `Chat_Mizu` conserva `rankName` repetido; `Chat_GroupManager`, `Chat_PowerfulPerms`, `Chat_zPermissions`, `Chat_Basic`, `Chat_HestiaCore`, `Chat_Zoom`, `Chat_Zoot`, `Chat_NCore` conservan sus búsquedas y fallbacks nulos; los métodos no sobrescritos en el legado devuelven `""`.
- **Formato y evento**: si `CHAT_FORMAT_ENABLED` es falso el listener no cancela, no consulta facción, rangos, perfiles ni consola. Si es verdadero cancela y llama una vez a `getPlayerFaction`; con `USE_PLAYER_DISPLAY_NAME` verdadero usa `player.getDisplayName()` sin leer `tag/prefix/nameColor/suffix` (sí lee `chatColor`); con falso concatena `tag + prefix + nameColor + player.getName() + suffix` en ese orden y traduce una vez con `Color.translate`. El color de chat se traduce con `Color.translate`; el formato `CHAT_FORMAT`/`CHAT_FORMAT_WITH_FACTION` ya viene traducido de `Config` y no se traduce dentro del servicio. El mensaje sólo se traduce con permiso `lazarus.chat.color`; sin permiso los códigos `&` quedan literales. `Bukkit.getConsoleSender()` se consulta dos veces (receptor y argumento de `getChatMessage`) preservando el orden de evaluación legado.
- **Facción y consola**: sin facción se usa `CHAT_FORMAT.replace("<displayName>", displayName) + chatColor + message`; con facción `CHAT_FORMAT_WITH_FACTION.replace("<faction>", faction.name(recipient)).replace("<displayName>", displayName) + chatColor + message`, de modo que el nombre/color de relación se calcula por destinatario (incluido el `ConsoleCommandSender`, que recibe color de enemigo) antes de reemplazar `displayName`.
- **Destinatarios**: se obtiene un perfil por destinatario en el orden de `event.getRecipients()`; la condición exacta es `(player != recipient && !player.hasPermission("lazarus.staff") && !profile.isPublicChat()) || profile.isIgnoring(player)`. Un destinatario igual al emisor no consulta `isPublicChat`; un emisor con `lazarus.staff` salta la comprobación de visibilidad pero no la de ignorados; un ignorado se salta siempre; el mensaje propio se entrega si el emisor está en destinatarios y no se ignora a sí mismo. La ausencia de perfil o de `Userdata` produce el mismo NPE y en el mismo punto lógico que el legado.
- **LFF**: el orden de precondiciones es consola → permiso → cast a `Player` → facción → adquisición única del cooldown → `isActive("LFF")` → prefijo crudo sin traducir → transmisión de líneas en orden (`<player>` y después `<rankPrefix>`) → activación del cooldown con `<seconds>` de `getTimeLeft("LFF")` en la rama activa y `PREFIX + COOLDOWN_EXPIRED` al activar. `lffCommandMessage()` se recorre sin prefijo ni traducción adicional; el prefijo crudo no se traduce en la línea. Los adaptadores leen `Config.LFF_COMMAND_COOLDOWN` y `Language` en vivo. `LegacyChatTimers.cooldown()` pide `TimerManager.getInstance().getCooldownTimer()` una vez por comando y reutiliza el mismo objeto en `isActive`, `getTimeLeft` y `activate`, igual que el legado.
- **Ciclo de vida**: el servicio solo registra el listener en `start()` (idempotente) y lo desregistra en `stop()` (idempotente); un fallo de `register` no deja estado registrado. El módulo registra `lff` tras iniciar el servicio; si el registro falla, `Core` detiene el módulo y desregistra el listener. `stop()` no borra estado (el servicio es sin estado).

## Integración requerida

La integración se aplicó en `65f65b4` y se conserva aquí como referencia exacta.

Los parches siguientes son los únicos cambios en archivos compartidos necesarios para activar el módulo y borrar las clases legadas.

1. **`src/main/java/me/qiooip/lazarus/Lazarus.java`**
   - Añadir imports:
     ```java
     import me.qiooip.lazarus.modules.chat.ChatModule;
     import me.qiooip.lazarus.modules.chat.api.ChatApi;
     ```
     y los adaptadores nuevos (`LegacyChatBroadcasts`, `LegacyChatColors`, `LegacyChatFactions`, `LegacyChatMessages`, `LegacyChatProfiles`, `LegacyChatRanks`, `LegacyChatServer`, `LegacyChatSettings`, `LegacyChatTimers`).
   - Eliminar `import me.qiooip.lazarus.handlers.chat.ChatHandler;` y la línea `ChatHandler.setup();` de `beforeInit()`.
   - Declarar los campos justo después de `private ChatControlModule chatControlModule;` (antes de `BlockedCommandsModule` y, por tanto, antes de `ReclaimModule`, `HandlerManager`, `DynamicModule` y `MessagingModule`):
     ```java
     private ChatApi chatHandler;
     private ChatModule chatModule;
     ```
     El orden garantiza que `getChatHandler()`/`getChatModule()` existan cuando `setupManagers()` recorre los campos y arranca los módulos consumidores. El `@Getter` de clase genera `getChatHandler()` (`ChatApi`) y `getChatModule()` (`ChatModule`).
   - Añadir la rama en `setupManagers()` inmediatamente después de la de `ChatControlModule`:
     ```java
     if(field.getType() == ChatModule.class) {
         this.startChatModule();
         continue;
     }
     ```
   - Añadir el método:
     ```java
     private void startChatModule() {
         ChatModule module = new ChatModule(
             new LegacyChatSettings(),
             new LegacyChatMessages(),
             new LegacyChatRanks(),
             new LegacyChatColors(),
             new LegacyChatFactions(),
             new LegacyChatProfiles(),
             new LegacyChatServer(),
             new LegacyChatBroadcasts(),
             new LegacyChatTimers(),
             new BukkitListenerRegistrar(this),
             new BukkitCommandRegistrar(NmsUtils.getInstance().getCommandMap(),
                 () -> Config.DISABLED_LAZARUS_COMMANDS));

         this.core.register(module);
         this.core.start();
         this.chatModule = module;
         this.chatHandler = module;
     }
     ```
   - En `disableManagers()`, añadir `this.core.stop("chat");` inmediatamente después de `this.core.stop("chatcontrol");` (o en el mismo bloque de parada de listeners de chat). Mantener `handlerManager.disable()` si se conserva el manager vacío.
   - Cambiar las construcciones de adaptadores dependientes de chat:
     - `startDynamicModule`: `new LegacyDynamicChat(this.chatHandler)`.
     - `startMessagingModule`: `new LegacyMessagingPrefix(this.chatHandler)`.
     - `startReclaimModule`: `new LegacyReclaimChatPrefix(this.chatHandler)`.
   - `ScoreboardUpdaterImpl` no cambia.

2. **`src/main/java/me/qiooip/lazarus/handlers/manager/HandlerManager.java`**
   - Eliminar `import me.qiooip.lazarus.handlers.chat.ChatHandler;` y `this.handlers.add(new ChatHandler());`. El manager queda con la lista vacía (registro/log de 0 handlers) sin más cambios; alternativa posterior: borrar el manager y su campo/instanciación en `Lazarus`, junto con el bucle de `setupHandlers()`.

3. **`src/main/java/me/qiooip/lazarus/commands/manager/CommandManager.java`**
   - Eliminar `this.commands.add(new LffCommand());`. El módulo registra `lff` mediante `BukkitCommandRegistrar` con el nombre y el permiso equivalentes; el import wildcard `commands.*` deja de resolver `LffCommand` cuando se borra el archivo.

4. **Borrado y limpieza de legado**
   - Borrar `src/main/java/me/qiooip/lazarus/handlers/chat/ChatHandler.java` y `src/main/java/me/qiooip/lazarus/commands/LffCommand.java`. Conservar `src/main/java/me/qiooip/lazarus/integration/Chat_*.java` (ahora implementan `ChatRanks`).
   - Quitar de `compat/lazarus/LegacyMessagingPrefix.java`, `LegacyReclaimChatPrefix.java` y `LegacyDynamicChat.java` el import de `ChatHandler` y el constructor sin argumentos transitorio; el cuerpo queda `return Color.translate(this.chat.prefix(player));` (o `rankPrefix`) con el constructor `ChatApi` inyectado.
   - Actualizar los tests fuera del alcance de este corte que aún tocan `ChatHandler`:
     - `src/test/java/me/qiooip/lazarus/modules/messaging/compat/LegacyMessagingPrefixTest.java`: sustituir la reflexión sobre `ChatHandler.instance` por un `ChatApi` (fake o mock) con `prefix(player)` devolviendo `&c[Rank] &7` y construir `new LegacyMessagingPrefix(api)`.
     - `src/test/java/me/qiooip/lazarus/modules/reclaim/compat/LegacyReclaimChatPrefixTest.java`: igual con `new LegacyReclaimChatPrefix(api)` y `rankPrefix`.
     - `src/test/java/me/qiooip/lazarus/modules/dynamic/compat/LegacyDynamicAdaptersTest.java`: en la sección de chat, usar `ChatApi` y `new LegacyDynamicChat(api)` en lugar de la reflexión sobre `ChatHandler`.
   - Test opcional de arranque en `modules/chat/ChatModuleTest` tras aplicar el parche: afirmar que `Lazarus` declara `chatHandler` (`ChatApi`) y `chatModule` (`ChatModule`) después de `chatControlModule` y antes de `reclaimModule`, y que `ChatHandler`/`LffCommand` ya no existen con `ClassNotFoundException`. No se incluyó en esta rama porque `Lazarus` está fuera del alcance y el árbol debe compilar antes del cableado.

## Verificación

- `mvn -B package` en la VPS: **2151/2151** pruebas verdes (2100 previas + 51 nuevas): 15 de `ChatServiceTest`, 6 de `LffCommandHandlerTest`, 6 de `ChatModuleTest`, 8 de `LegacyChatAdaptersTest`, 9 de `LegacyChatProvidersTest` y 7 de `LegacyChatRanksTest`.
- JAR de esta rama: `sha256 92c686c0175f5aa7f43d573b391c4aacfa96af5bab8ef1c0383ba1114ede58ad` (`/tmp/rb-chat/target/Lazarus.jar`; la rama aún conserva los puentes legados `ChatHandler`/`LffCommand` que delegan en el nuevo `ChatService`).
- JAR legado congelado: `sha256 bd6e48c9722989191051fb248b6278748e9f72658a04e474da7fce782a090039`.
- Suite `chat` (2 escenarios): dorados del legado 4/4 GOLDEN en 55,5 s (Paper 24,6 s: 14,2 s + 10,4 s; Spigot 30,9 s: 13,4 s + 17,5 s).
- Control legado sin `--write-golden`: 4/4 PASS en 56,6 s (Paper 31,1 s, Spigot 25,4 s).
- Control de esta rama con `/tmp/rb-chat/target/Lazarus.jar`: 4/4 PASS en 57,6 s (Paper 28,2 s, Spigot 29,4 s), sin diferencias frente a los dorados. Aunque el cableado de `Lazarus` aún no está aplicado, el puente `ChatHandler`/`LffCommand` ejecuta el nuevo `ChatService` en los escenarios reales.
- Integración aplicada en `65f65b4`: `Lazarus` arranca `ChatModule` tras `ChatControlModule`, para `chat` tras `chatcontrol`, inyecta `ChatApi` en Messaging/Reclaim/Dynamic, `HandlerManager` queda vacío y se borran `ChatHandler`/`LffCommand`; los tests legados de prefijos se actualizan a `ChatApi`.
- `mvn -B package` en la VPS con el cableado final: **2151/2151** pruebas verdes.
- JAR integrado: `sha256 8e43aba9f6a36e9dd430dcd0049602e7b046f89f73918d4474fa08791f829f6a` (Paper 1.8.8 y Spigot 1.7.10).
- Suite `chat` contra el JAR integrado: 4/4 PASS en 78,1 s (Paper 32,3 s: 15,4 s + 17,0 s; Spigot 45,8 s: 23,4 s + 22,4 s), sin diferencias frente a los dorados.
- Escenario `chat-global-format-colors-visibility-and-staff`: mensaje público usa el formato por defecto `§6[§c*§6] Player§7: ...`; `&auntranslated` sin permiso queda literal `&auntranslated` y tras `lazarus.chat.color` `&aColored &lchat` llega como `§aColored §lchat`; el mensaje de `Player` no llega a `Private` (`settings 11111011`) ni a `Ignorer` (ignora a `Player`) y sí a `Admin`/`Player`/`Staff`; tras `lazarus.staff` a `Player`, `Private` lo recibe e `Ignorer` sigue sin recibirlo; `Staff` sin permiso no llega a `Private` pero sí a `Ignorer`, y tras `lazarus.staff` a `Staff` llega también a `Private`.
- Escenario `chat-faction-format-and-lff-command`: `Player` (líder) y `Member` (captain) muestran `§aTeam` para miembros y `§cTeam` para `Admin`/`Staff`; `Member` sin `lazarus.lff` recibe `§eYou have no §r§cpermission §r§efor this command!`; `Player` con permiso y en facción recibe `§eYou are already in §r§cfaction§r§e!`; `rbh console lff` devuelve `§eThis command is for §cplayer §euse only!`; `Staff` con `lazarus.lff` difunde las tres líneas de `LFF_COMMAND` a todos los jugadores online y consola.

## Límites conocidos

- Los escenarios reales no provocan el mensaje de cooldown activo de `/lff` porque `<seconds>` depende del reloj y no está normalizado en `normalize.js` (se sigue el criterio de `chatcontrol`); el mensaje con `<seconds>`, la activación con clave `"LFF"` y el mensaje de expiración se cubren en `ChatServiceTest`.
- Tampoco se espera la expiración real de 300 s del cooldown LFF ni se prueba en servidor real el cast a `Player` de un emisor no consola/no jugador con permiso; ambos quedan cubiertos por pruebas unitarias y dobles.
- Los proveedores con APIs estáticas/finales no inyectables (`Chat_Atom`, `Chat_Chronium`, `Chat_Core`, `Chat_mCore`, `Chat_Mizu`, `Chat_PermissionsEx`, `Chat_Spark`, `Chat_UltraPermissions`, `Chat_Zoom`, `Chat_Zoot`) conservan su lógica copiada literalmente y se validan por estructura y por el mapeo ordenado de `LegacyChatRanks`; no se ejecutan sus métodos contra plugins externos reales porque no están instalados en los servidores de prueba. `AquaCore`, `Basic`, `HestiaCore`, `NCore`, `GroupManager`, `PowerfulPerms`, `zPermissions` y `LuckPerms` tienen además pruebas de comportamiento/fallbacks con dobles.
- El cableado ya está aplicado y verificado en servidor real; `HandlerManager` queda temporalmente como manager vacío hasta el corte de limpieza del bootstrap, y `integration/Chat_*.java` permanece como implementación de los proveedores de rangos.
