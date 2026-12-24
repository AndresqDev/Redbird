# ADR 0003: resultado del spike de MockBukkit

- Estado: aceptada
- Fecha: 2026-12-24
- Veredicto: **drop** (descartar MockBukkit para la arquitectura de pruebas)

## Contexto

El ADR 0002 acotó un spike de MockBukkit únicamente para Spigot 1.8.8 con el candidato `com.github.Tofpu:v1.8-mockbukkit:v1.8-spigot-SNAPSHOT`. El spike debía resolver el artefacto en Java 8, ejecutar un probe mínimo con `MockBukkit.mock/load/unload`, comando, evento y scheduler sin pruebas omitidas ni abortadas, y después intentar cargar el plugin legado real `me.qiooip.lazarus.Lazarus` con su `NmsUtils.init()` real.

## Entorno y resolución

- JDK: Temurin `1.8.0_512` en `/home/andresq/.local/toolchains/jdk8`.
- Maven: `3.9.9` en `/home/andresq/.local/maven/apache-maven-3.9.9`.
- Proyecto aislado: `verification/mockbukkit-spike`, solo dependencias `test`.
- Repositorios declarados: `central` (`repo.maven.apache.org/maven2`), `papermc` (`repo.papermc.io/repository/maven-public/`) y `jitpack.io` (`jitpack.io`).
- Candidato resuelto: `com.github.Tofpu:v1.8-mockbukkit:v1.8-spigot-SNAPSHOT` → `v1.8-spigot-ece793f882-1` (JitPack).
- API resuelta: `org.spigotmc:spigot-api:1.8.8-R0.1-SNAPSHOT` → `1.8.8-R0.1-20160221.082514-43` desde PaperMC; transitivas desde `central` y `papermc`.
- JAR legado: `/home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar`, SHA-256 `bd6e48c9722989191051fb248b6278748e9f72658a04e474da7fce782a090039`, añadido solo al classpath de Surefire sin modificar el JAR ni producción.
- No fue necesario probar el fallback `com.github.seeseemelk:MockBukkit:v1.8-spigot-SNAPSHOT` porque el candidato resolvió correctamente.

## Comandos ejecutados

```bash
export JAVA_HOME=/home/andresq/.local/toolchains/jdk8
export PATH=$JAVA_HOME/bin:$PATH
cd /home/andresq/IdeaProjects/Redbird/verification/mockbukkit-spike
/home/andresq/.local/maven/apache-maven-3.9.9/bin/mvn -B -Dtest=MockBukkitProbeTest test
/home/andresq/.local/maven/apache-maven-3.9.9/bin/mvn -B -Dtest=LazarusLoadSpikeTest test
/home/andresq/.local/maven/apache-maven-3.9.9/bin/mvn -B test
```

La resolución desde JitPack y PaperMC funcionó a la primera. Los informes XML quedan en `verification/mockbukkit-spike/target/surefire-reports/`.

## Resultados de pruebas

| Suite | Tests | Fallos | Errores | Omitidas (`skipped`) | Abortadas |
|---|---:|---:|---:|---:|---:|
| `MockBukkitProbeTest` | 1 | 0 | 0 | 0 | 0 |
| `LazarusLoadSpikeTest` | 1 | 1 | 0 | 0 | 0 |
| Total `mvn test` | 2 | 1 | 0 | 0 | 0 |

El XML de `MockBukkitProbeTest` confirma `tests="1" errors="0" skipped="0" failures="0"`. No hubo pruebas abortadas; la única prueba en rojo es la captura deliberada del bloqueo del plugin legado.

### Probe mínimo (`MockBukkitProbeTest`)

El fixture `ProbePlugin` declara un constructor explícito con `(JavaPluginLoader, PluginDescriptionFile, File, File)` porque el cargador de este fork exige encontrarlo en la propia clase del plugin. El primer intento, sin ese constructor explícito, falló con el mismo `NoSuchMethodException` descrito para el plugin legado; se añadió el constructor solo al fixture de prueba.

El probe en verde verificó:

- `MockBukkit.mock()`, `MockBukkit.load(ProbePlugin.class)` y `MockBukkit.unload()`.
- `onLoad`, `onEnable` y `onDisable` ejecutados en orden.
- Registro y ejecución del comando `probe` por consola: `CommandResult` exitoso con respuesta `probe:ok`.
- Un evento propio `ProbeEvent` despachado al listener registrado con el payload esperado.
- Un tick del scheduler con `performOneTick()`: tarea repetitiva ejecutada exactamente una vez y `currentTick == 1`.
- `MockBukkit.isMocked()` verdadero tras `load()` y falso tras `unload()`.

### Intento con el plugin legado (`LazarusLoadSpikeTest`)

Resultado: `loadCompleted=false`.

Lo que sí pasó:

- La clase `me.qiooip.lazarus.Lazarus` se cargó desde el JAR legado con el classloader de pruebas.
- Es subclase de `org.bukkit.plugin.java.JavaPlugin`.
- `MockBukkit.mock()` se inicializó sin errores.

Primer bloqueo, antes de instanciar el plugin, de ejecutar `onLoad`/`onEnable` o crear la carpeta temporal de datos:

```text
java.lang.RuntimeException: Failed to instantiate plugin
Caused by: java.lang.NoSuchMethodException: No compatible constructor for me.qiooip.lazarus.Lazarus with parameters [org.bukkit.plugin.java.JavaPluginLoader, org.bukkit.plugin.PluginDescriptionFile, java.io.File, java.io.File]
    at be.seeseemelk.mockbukkit.plugin.PluginManagerMock.getCompatibleConstructor(PluginManagerMock.java:233)
    at be.seeseemelk.mockbukkit.plugin.PluginManagerMock.loadPlugin(PluginManagerMock.java:282)
```

`Lazarus` solo declara el constructor público sin argumentos `public Lazarus()`, que es el patrón normal de un plugin Bukkit/Spigot. `PluginManagerMock.getCompatibleConstructor` inspecciona solo `getDeclaredConstructors()` de la clase del plugin y no acepta el constructor sin argumentos ni busca el constructor heredado de `JavaPlugin`. La carpeta de datos temporal ni siquiera llega a crearse porque el fallo ocurre antes de `createTemporaryDirectory`.

Barreras adicionales detectadas por inspección de bytecode (no ejecutadas, porque el primer bloqueo impide llegar a `onEnable` y no se añadieron seams ni reflexión para saltarlo):

- `Lazarus.onEnable()` llama primero a `NmsUtils.init()`. Ese método hace `Bukkit.getServer().getClass().getPackage().getName().split("\\.")[3]` y compara con `v1_7_R4`. Con `ServerMock` el paquete es `be.seeseemelk.mockbukkit`, por lo que obtiene `ServerMock` y elige `NmsUtils_1_8` en vez de una versión NMS real.
- El constructor de `NmsUtils_1_8` ejecuta `fetchBukkitExecutor()`, que referencia la clase `org.bukkit.craftbukkit.v1_8_R3.scheduler.CraftScheduler` y busca el campo `executor`. Con `spigot-api` esa clase no existe (`NoClassDefFoundError`); con el artefacto Paper local obtendría un `BukkitSchedulerMock` que no es instancia de `CraftScheduler`, por lo que la reflexión de campo tampoco es compatible.
- El JAR legado espera clases de API/eventos adicionales y registro dinámico de comandos por el `CommandMap` NMS; el fork no implementa el servidor CraftBukkit real. Además, el propio fork lanza `UnimplementedOperationException` en operaciones relevantes como `isPluginEnabled(String)`, `registerEvent(...)` o `sendPluginMessage`, lo que contraviene el criterio de cero pruebas omitidas/abortadas del ADR 0002.

## Consecuencias

- Se descarta MockBukkit para Redbird: no se añade dependencia en el `pom.xml` raíz, ni en `build-support`, ni en la puerta de release.
- No se modifica producción ni se añaden constructores o seams para acomodar el fork; adaptar `Lazarus` al cargador de MockBukkit violaría el alcance del refactor y el ADR 0002.
- La estrategia de pruebas se mantiene según el ADR 0002: JUnit 5 sobre lógica sin servidor y pruebas de integración de comandos, eventos, inventarios, persistencia y tareas en servidores Spigot reales 1.7.10 y 1.8.8 bajo Java 8 con plugin de arnés y RCON.
- El directorio `verification/mockbukkit-spike` queda como evidencia reproducible aislada del spike, fuera del build principal.
- Cualquier reevaluación futura de MockBukkit exigiría una versión compatible con Spigot 1.8.8 que cargue plugins con constructor sin argumentos, ejecute `NmsUtils.init()` real y no lance `UnimplementedOperationException` en las rutas usadas.
