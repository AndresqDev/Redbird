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

## Artefactos Maven sustituidos

| Coordenada | Origen | SHA-256 |
|---|---|---|
| `org.spigotmc:spigot-8:1.8.8` | `spigot-1.8.8-R0.1-SNAPSHOT.jar` de Elmakers | `8ec33e30a7a2768010e873fcac0a7984b2538b8b7dc588ef9f25535e542f2691` |
| `org.spigotmc:spigot:1.7-Custom` | `paperspigot.jar` local | `197af240f9b5fd129fdaa63db44a110a5fcdb581cd32a5916fc6898d5b67a9fd` |
| `net.milkbowl:vault:1.7.2` | VaultAPI 1.7 de JitPack | `47f6a400a8ab22012e6a320f7bfc63621ce4a246e1c60502ff7fc91d532d2601` |
| `ru.tehkode:pex:1.0` | PermissionsEx 1.23.4 local | `9928015aed302324baa597dbf62e08714adaddbde1f332dfdd76dd942c6edb6e` |
| `com.lunarclient:bukkitapi:1.0-SNAPSHOT` | LunarClient BukkitAPI 1.0.1 de JitPack | `2026b9d02711342adab7ab330c13f3f95975092c76ece41cb7da9cedc0cada86` |

Los artefactos privados no disponibles se sustituyen por stubs de compilación con alcance `provided`. Nunca se empaquetan en el JAR.
