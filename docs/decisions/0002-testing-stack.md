# ADR 0002: stack de pruebas para Spigot 1.7.10 y 1.8.8

- Estado: aceptada
- Fecha: 2026-12-24

## Contexto

Redbird mantiene Java 8 y Spigot 1.7.10/1.8.8. MockBukkit oficial publica versiones para APIs modernas y exige la misma API en el classpath de pruebas. Las únicas alternativas encontradas para 1.8 son dos bifurcaciones antiguas en JitPack, de unas 45 clases, sin versión para 1.7.10.

## Decisión

1. Las pruebas unitarias y de contrato se escriben con JUnit 5 sobre lógica sin servidor.
2. La integración de comandos, eventos, inventarios, persistencia y tareas se ejecuta en servidores Spigot reales 1.7.10 y 1.8.8 bajo Java 8, con un plugin de arnés y RCON.
3. MockBukkit se evalúa en un spike acotado solo para 1.8.8 con `com.github.Tofpu:v1.8-mockbukkit:v1.8-spigot-SNAPSHOT`. No se usa para 1.7.10, no se sustituye por una versión moderna y no forma parte de la puerta de release.
4. El spike se descarta si exige modificar producción, si alguna prueba se omite o aborta por `UnimplementedOperationException`, o si no logra cargar el plugin legado con su `NmsUtils.init()` real.
5. Los pasos NMS, paquetes, scoreboard, tab, hologramas, dragón, combat logger y concurrencia se verifican siempre en servidor real.

## Consecuencias

- La suite principal no depende de JitPack ni de una bifurcación abandonada.
- Las pruebas de integración son más lentas, pero miden el servidor que se usa en producción.
- Un resultado verde de MockBukkit nunca se acepta si hubo pruebas saltadas o abortadas.
