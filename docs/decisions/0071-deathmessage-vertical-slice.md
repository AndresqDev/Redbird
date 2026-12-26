# ADR 0071: corte de DeathMessage

- Estado: aceptada, verificada en servidor real
- Fecha: 2026-12-25

## Contexto

`DeathMessageHandler` se añadía siempre en `HandlerManager` e implementaba `Listener`. En `onPlayerDeath(PlayerDeathEvent)` con prioridad `LOW` obtenía el mensaje con `getDeathMessage(player)`, lo fijaba en el evento y recorría los jugadores online enviando el mensaje si el online era la víctima, el killer (`player.getKiller() == online`) o si su `Userdata` tenía `settings.deathMessages` activo. En `cancelDeathMessage` con prioridad `MONITOR` ponía `event.setDeathMessage(null)`. `getDeathMessage` leía `player.getLastDamageCause()` (o `CUSTOM` si era nulo): si era `EntityDamageByEntityEvent` resolvía `ENTITY_ATTACK` (jugador con item en mano/no item, o entidad), `PROJECTILE` (shooter jugador con item/no item, o entidad), `ENTITY_EXPLOSION` (TNT -> `BLOCK_EXPLOSION`, resto -> `ENTITY_EXPLOSION`), `FALLING_BLOCK`, `LIGHTNING` y `FALL` directo; en caso contrario mapeaba `BLOCK_EXPLOSION`, `CONTACT`, `DROWNING`, `FIRE`, `FIRE_TICK`, `LAVA`, `MAGIC`, `MELTING`, `POISON`, `STARVATION`, `SUFFOCATION`, `SUICIDE`, `THORNS`, `WITHER`, `FALL`/`VOID` con `getFallDeathMessage`/`getVoidDeathMessage` (incluyen killer si existe y no es el propio jugador), y por defecto `CUSTOM`. `getPlayerName(OfflinePlayer)` usaba `DEATHMESSAGE_PLAYER_NAME_FORMAT` con `<player>` y `<kills>` del `Userdata`; `getKillerName(Player)` usaba `DEATHMESSAGE_KILLER_NAME_FORMAT` con `<killer>` y `<kills>` = `data.getKills() + 1` o `"?"` si no había `Userdata`. Las clases NMS de CombatLogger llamaban a `Lazarus.getDeathMessageHandler().getPlayerName(...)`.

## Decisión

- `modules/deathmessage` contiene `DeathMessageApi`, `DeathMessageType`, `DeathMessageMessages`, `DeathMessageProfiles` (`playerKills`, `killerKills`, `deathMessagesEnabled`, `onlinePlayers`), `DeathMessageItems` (`itemName`, `entityName`), `DeathMessageService` y `DeathMessageModule`.
- El servicio conserva las dos prioridades (`LOW` y `MONITOR`), el orden de las ramas de `getDeathMessage`, los nombres con kills incrementales del killer, `"?"` cuando no hay datos del killer, los formatos con placeholders y el envío a víctima/killer/settings.
- Adaptadores: `LegacyDeathMessageMessages` mapea los 30 tipos y formatos a `Language.DEATHMESSAGE_*` en vivo; `LegacyDeathMessageProfiles` usa `Lazarus.getUserdataManager()` para kills, settings de mensajes y copia de `Bukkit.getOnlinePlayers()`; `LegacyDeathMessageItems` usa `NmsUtils.getItemName` y `StringUtils.getEntityName`.
- `DeathMessageModule` implementa también `DeathMessageApi`; en `Lazarus` se declara `deathMessageModule` inmediatamente después de `handlerManager`, `deathMessageHandler` pasa a tipo `DeathMessageApi`, `disableManagers` ejecuta `core.stop("deathmessage")` después de `handlerManager.disable()`. Se elimina `DeathMessageHandler` de `HandlerManager` y se borra la clase; las cuatro clases NMS de CombatLogger pasan a usar `DeathMessageApi` en sus variables locales.

## Rarezas preservadas

- El mensaje se calcula y se envía antes de que `cancelDeathMessage` ponga `null` al final del evento (prioridad `MONITOR`), de modo que el mensaje de Bukkit queda suprimido pero los jugadores ya recibieron el mensaje formateado. Los operadores y el killer/víctima reciben siempre; los demás solo con `deathMessages` activo.
- En `EntityDamageByEntityEvent` las causas `FALLING_BLOCK`, `LIGHTNING` y `FALL` usan mensajes directos sin killer (a diferencia de `FALL` fuera de daño por entidad, que sí puede incluir killer). `ENTITY_EXPLOSION` con `TNTPrimed` usa `REASON_BLOCK_EXPLOSION`. `getEntityAttackDeathMessage` y `getProjectileDeathMessage` distinguen item en mano no nulo y distinto de `AIR`; el nombre del item usa `NmsUtils.getItemName`; las entidades usan `StringUtils.getEntityName(type.name())`. Un shooter de proyectil no jugador se castea a `Entity` (NPE si es nulo, igual que el legado).
- Los formatos de nombre usan los kills actuales del `Userdata` de la víctima y `kills + 1` del killer con `"?"` si el `Userdata` del killer es nulo. `playerKills` no tolera `Userdata` nulo (se propaga NPE como el legado).
- En el arnés real, `/toggledeathmessages` (módulo Settings) permite alternar el flag persistido; `rbh attack <killer> <target>` inflige `1000` de daño con `target.damage(1000, attacker)` y `rbh kill` produce la causa `CUSTOM`.

## Verificación

- `mvn test` en la VPS: **1979/1979** pruebas verdes (17 nuevas de DeathMessage sobre las 1962 previas).
- JAR de Redbird probado: `sha256 fe09821aba252cc365841a7c6b2e58632266e15300cbd2c9e3851e6dac8d4320`.
- Suite `deathmessage` (2 escenarios): dorados del legado 4/4 GOLDEN en 38,3 s (Paper 18,4 s, Spigot 19,9 s), con trazas idénticas entre servidores (`cross-server-diffs: []`).
- Control legado en la VPS: 4/4 PASS en 63,6 s (Paper 18,8 s, Spigot 44,8 s por arranque lento puntual).
- Redbird en la VPS: 4/4 PASS en 38,8 s (Paper 19,2 s, Spigot 19,6 s), sin diferencias frente a los dorados.

## Límites conocidos

- Los escenarios reales cubren ataque con espada (formato víctima/killer con kills e item), ataque con mano vacía, muerte propia (`CUSTOM`), toggle de `deathMessages` con supresión/restauración de mensajes a un espectador y recepción de víctima/killer. Las causas ambientales y de proyectil/explosión, TNT, caída/void con killer, entidades, `Userdata` nulo, formatos en vivo de los 30 mensajes y adaptadores se cubren en unitarias con dobles.
