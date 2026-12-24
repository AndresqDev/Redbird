# Reparaciones mínimas para que el legado compile

- Fecha: 2026-12-24
- Punto de partida: `legacy-base` (`d822939`)
- Resultado: etiqueta `legacy-runnable`

`master` de Lazarus no compila con ninguna combinación de sus dependencias declaradas. Antes de iniciar la refactorización se aplicaron solo los cambios necesarios para obtener un JAR ejecutable y fijar el oráculo de comportamiento.

## Cambios

1. `Lazarus.java`: se agregan tres imports omitidos (`SpawnTeleportHandler`, `LeaderboardHandler`, `PurgeHandler`). No cambia ninguna instrucción ejecutable.
2. `Lazarus.java`: se declara `hologramManager` y `hologramCommandExecutor`, y se llaman en `disableManagers` y `disableCommandManagers`.
   - Motivo: nueve comandos ya existentes llaman a `getHologramManager()`, pero el campo nunca fue declarado. El ejecutor de hologramas y su manager ya estaban implementados y no tenían forma de alcanzarse.
   - Efecto: se activa el cableado que el código existente presuponía. Es el único cambio que vuelve alcanzable código que antes no se registraba.
3. `EnderDragon_1_7.java`: se elimina la anotación `@Override` de `protected void b(int, int)`. La clase pública Paper 1.7.10 declara ese método como `private`; la firma del método no cambia.

## Compilación

Los JARs públicos no contienen todos los artefactos que el POM declara. La compilación usa:

- Paper 1.8.8 build 445 parcheado como `org.spigotmc:spigot-8:1.8.8`.
- Paper 1.7.10 oficial como `org.spigotmc:spigot:1.7-Custom`.
- VaultAPI 1.7, PermissionsEx 1.23.4 y LunarClient BukkitAPI 1.0.1.
- Stubs de compilación `provided` para APIs privadas no disponibles, generados desde `build-support/stubs`.
- `spigot-api:1.7-Custom` contiene además `EnderpearlLandEvent` y los campos estáticos que usa `CustomSpigotListener`.

## Ejecución

El arranque del legado se verificó en:

- Paper 1.8.8 con cinco clases de evento de API de Paper 1.7 añadidas al JAR del servidor de pruebas (`PotionEffectEvent`, `PotionEffectAddEvent`, `PotionEffectExpireEvent`, `PotionEffectRemoveEvent`, `EquipmentSetEvent`) y `EnderpearlLandEvent` del stub.
- PaperSpigot 1.7.10 local, que ya incluye esos eventos.

En 1.8.8 los eventos añadidos permiten cargar y registrar listeners, pero el servidor stock no los dispara por sí solo. Las pruebas de comportamiento que dependan de ellos deben dispararlos desde el arnés o ejecutarse en un servidor que los emita.

## Línea base verificada

- `Enabled 56 handlers.`
- `Enabled 123 commands.`
- `Enabled. Took` presente en el log.
- Apagado limpio con guardado de claims, facciones, jugadores y deathbans.
- Comando `lazarus` responde por RCON.
