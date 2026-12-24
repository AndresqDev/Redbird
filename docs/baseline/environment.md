# Línea base: entorno y artefactos

- Fecha: 2026-12-24
- Base: `legacy-base` = `d82293935ad7c6935b7cb73b8f4f73a00f73c051`

## Toolchain

- JDK: Temurin 1.8.0_512 en `/home/andresq/.local/toolchains/jdk8`
- Maven: 3.9.9 en `/home/andresq/.local/maven/apache-maven-3.9.9`
- Python: 3.14.10
- Node: 26.13.1

Maven debe ejecutarse con `JAVA_HOME` apuntando a JDK 8. Sin esa variable usa OpenJDK 21 y Lombok 1.18.22 falla.

## Servidores reales de prueba

Directorio externo al repositorio: `/home/andresq/IdeaProjects/redbird-test-servers`.

| Servidor | JAR | SHA-256 | Arranque |
|---|---|---|---|
| Spigot 1.8.8 | `spigot-1.8.8.jar` desde el repositorio Elmakers | `8ec33e30a7a2768010e873fcac0a7984b2538b8b7dc588ef9f25535e542f2691` | Correcto, RCON operativo |
| PaperSpigot 1.7.10 | `paperspigot.jar` local | `197af240f9b5fd129fdaa63db44a110a5fcdb581cd32a5916fc6898d5b67a9fd` | Correcto, RCON operativo |

Ambos usan `online-mode=false`, mundo plano, puerto `25570` y RCON en `25575`.

El servidor Paper 1.8.8 de prueba lleva incrustadas las clases de evento de API que el plugin espera y que Paper 1.8.8 stock no trae: `PotionEffectEvent`, `PotionEffectAddEvent`, `PotionEffectExpireEvent`, `PotionEffectRemoveEvent`, `EquipmentSetEvent` y `EnderpearlLandEvent`.

## JAR legado de referencia

- Ruta: `/home/andresq/IdeaProjects/redbird-legacy-artifacts/Lazarus-1.4.6-baseline.jar`
- SHA-256: `bd6e48c9722989191051fb248b6278748e9f72658a04e474da7fce782a090039`
- Etiqueta de origen: `legacy-runnable`
- Arranque verificado en Paper 1.8.8 y PaperSpigot 1.7.10.
- Reconstrucción: `scripts/build-baseline.sh`.
- Dependencia externa para reconstruir: `PEX_JAR` debe apuntar a PermissionsEx 1.23.4, o existir en la ruta local documentada.

## Artefactos Maven sustituidos

| Coordenada | Origen | SHA-256 |
|---|---|---|
| `org.spigotmc:spigot-8:1.8.8` | Paper 1.8.8 build 445 parcheado (`paper-1.8.8-445-patched.jar`) | `31d4623e880e2d8ee35f709b2f68ba417b7e58d41182f944e4f7f01372f989c2` |
| `org.spigotmc:spigot:1.7-Custom` | Paper 1.7.10 oficial parcheado o `paperspigot.jar` local | `eb9b87e987c03492ae32709ab3bad4a4bb1aeadd2c906f848473c793487b9ba3` (Paper) / `197af240f9b5fd129fdaa63db44a110a5fcdb581cd32a5916fc6898d5b67a9fd` (local) |
| `net.milkbowl:vault:1.7.2` | VaultAPI 1.7 de JitPack | `47f6a400a8ab22012e6a320f7bfc63621ce4a246e1c60502ff7fc91d532d2601` |
| `ru.tehkode:pex:1.0` | PermissionsEx 1.23.4 local | `9928015aed302324baa597dbf62e08714adaddbde1f332dfdd76dd942c6edb6e` |
| `com.lunarclient:bukkitapi:1.0-SNAPSHOT` | LunarClient BukkitAPI 1.0.1 de JitPack | `2026b9d02711342adab7ab330c13f3f95975092c76ece41cb7da9cedc0cada86` |

Los artefactos privados no disponibles se sustituyen por stubs de compilación con alcance `provided`. Nunca se empaquetan en el JAR.
